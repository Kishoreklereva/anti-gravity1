package com.complisutra.organisation.app.services;


import com.complisutra.assessment.operationalrisk.app.domain.entity.ResidualRiskRating;
import com.complisutra.assessment.operationalrisk.app.domain.repository.ResidualRiskRatingRepository;
import com.complisutra.common.constants.OrganisationType;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.organisation.app.services.model.EnterpriseRiskDto;
import com.complisutra.organisation.app.services.model.OrganisationDto;
import com.complisutra.organisation.app.services.model.OrganisationResponseDto;
import com.complisutra.parentorganisation.app.domain.entity.ParentOrganisation;
import com.complisutra.parentorganisation.app.domain.repository.ParentOrganisationRepository;
import com.complisutra.process.app.domain.entity.ConfigurableMaster;
import com.complisutra.process.app.domain.repository.ConfigurationRepository;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrganisationService implements IOrganisationService {

    private static Logger LOGGER = LoggerFactory.getLogger(OrganisationService.class);

    @Autowired
    private OrganisationRepository organizationUnitRepository;

    @Autowired
    private ParentOrganisationRepository parentOrganisationRepository;

    @Autowired
    private ResidualRiskRatingRepository residualRiskRatingRepository;

    @Autowired
    private ConfigurationRepository configurationRepository;

    /**
     * @param organisationDto - OrganizationUnitDto Object
     * @return
     * @throws ComplisutraException
     */
    //@CacheEvict(value = {"organisationsData", "fetchAllOrganisation"}, allEntries = true)
    @Transactional
    @Override
    public OrganisationDto createOrganizationUnit(OrganisationDto organisationDto) throws ComplisutraException {

        Organisation organizationUnit = null;

        if(!StringUtils.equals(organisationDto.getOrganisationType(), "Organisation") &&
                organisationDto.getParentID() == 0){
            throw new ComplisutraException(" parent id is not blank or zero for "+ (StringUtils.equals(organisationDto.getOrganisationType(), "Department") ? "Department " : "Branch "));
        }

        Optional<Organisation> optionalOrganizationUnit =
                                organizationUnitRepository.findByOrganisationNameAndParentIDAndIsActive(
                                organisationDto.getOrganisationName(), organisationDto.getParentID(), true);

        if (optionalOrganizationUnit.isPresent()) {
            throw new ComplisutraException("Organization already registered with given name "
                    + organisationDto.getOrganisationName());
        }
        organizationUnit = new Organisation();

        // Convert DTO to entity object
        ClazzAssembler.dtoToEntityMapping(organisationDto, organizationUnit);

        if(StringUtils.equalsIgnoreCase(organisationDto.getOrganisationType(), OrganisationType.ORGANISATION.toString())){
            organizationUnit.setParentID(0);
        }else {
//            ParentOrganisation parentOrganisation = parentOrganisationRepository.findAll().get(0);
            organizationUnit.setParentID(organisationDto.getParentID());
            organizationUnit.setParentOrganisationID(organisationDto.getParentOrganisationID());
        }

        // Save  organization master
        organizationUnit.setActive(Boolean.TRUE);
        Organisation savedOrganizationUnit = organizationUnitRepository.save(organizationUnit);
        ClazzAssembler.entityToDtoMapping(savedOrganizationUnit, organisationDto);

        if (StringUtils.equalsIgnoreCase(savedOrganizationUnit.getOrganisationType(),"Organisation")) {
            List<ConfigurableMaster> configurationsWithNullOrgId = configurationRepository.findWithNullOrganisationID();

            if (!configurationsWithNullOrgId.isEmpty()) {
                for (ConfigurableMaster configuration : configurationsWithNullOrgId) {
                    configuration.setOrganisationID(savedOrganizationUnit.getOrganisationID());
                    
                    configurationRepository.updateOrganisationIdForNullRecords(savedOrganizationUnit.getOrganisationID());
                }
                configurationRepository.saveAll(configurationsWithNullOrgId);
            } else {
                Integer lastOrganisationID = configurationRepository.findLastOrganisationID();

                if (lastOrganisationID != null) {
                    List<ConfigurableMaster> configurationsCloned = configurationRepository.findByOrganisationID(lastOrganisationID);
                    List<ConfigurableMaster> levelOneConfigs = new ArrayList<>();
                    List<ConfigurableMaster> levelTwoConfigs = new ArrayList<>();
                    for (ConfigurableMaster config : configurationsCloned) {
                        if (config.getParentConfigurableID() == 0) {
                            levelOneConfigs.add(config);
                        } else {
                            levelTwoConfigs.add(config);
                        }
                    }
                    Map<Integer, Integer> levelOneIdMapping = new HashMap<>();
                    for (ConfigurableMaster levelOneConfig : levelOneConfigs) {
                        try {
                            ConfigurableMaster clonedConfig = (ConfigurableMaster) levelOneConfig.clone();
                            clonedConfig.setConfigurableID(0);
                            clonedConfig.setOrganisationID(savedOrganizationUnit.getOrganisationID());
                            clonedConfig.setParentConfigurableID(0);
                            ConfigurableMaster savedConfig = configurationRepository.save(clonedConfig);
                            levelOneIdMapping.put(levelOneConfig.getConfigurableID(), savedConfig.getConfigurableID());
                        } catch (CloneNotSupportedException e) {
                            throw new RuntimeException("Failed to clone", e);
                        }
                    }
                    for (ConfigurableMaster levelTwoConfig : levelTwoConfigs) {
                        try {
                            ConfigurableMaster clonedConfig = (ConfigurableMaster) levelTwoConfig.clone();
                            clonedConfig.setConfigurableID(0);
                            clonedConfig.setOrganisationID(savedOrganizationUnit.getOrganisationID());
                            clonedConfig.setParentConfigurableID(
                                    levelOneIdMapping.getOrDefault(levelTwoConfig.getParentConfigurableID(), 0)
                            );
                            configurationRepository.save(clonedConfig);
                        } catch (CloneNotSupportedException e) {
                            throw new RuntimeException("Failed to clone", e);
                        }
                    }
                }
            }
        }
                    return organisationDto;
    }

    private String getAggregateRRInterPretation(List<ResidualRiskRating> residualRiskRatings, double aggregateResidualRisk) {
        String residualRiskInterPretation = "";
        for(ResidualRiskRating residualRiskRating : residualRiskRatings){
            Integer minScore = residualRiskRating.getEnterpriseRiskRatingMin();
            Integer maxScore = residualRiskRating.getEnterpriseRiskRatingMax();
            String minOperator = residualRiskRating.getAggregateResidualRiskScoreMinOperator();
            String maxOperator = residualRiskRating.getAggregateResidualRiskScoreMaxOperator();
            String expression = "";
            if(minScore == null){
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, maxScore, maxOperator);
            }else if(maxScore == null){
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, minScore, minOperator);
            }else{
                expression = ComplisutraUtil.buildExpression(aggregateResidualRisk, minScore, minOperator);
                expression += " && ";
                expression += ComplisutraUtil.buildExpression(aggregateResidualRisk, maxScore, maxOperator);
            }
            boolean result = ComplisutraUtil.evaluateExpression.apply(expression);
            if(result){
                residualRiskInterPretation = residualRiskRating.getEnterpriseRiskRatingInterpretation();
                break;
            }

        }
        return residualRiskInterPretation;
    }


    @Override
    public EnterpriseRiskDto calculateEnterPriseRisk(Integer revenue,Integer expenditure,Integer marketShare,Integer technology,Integer peopleAndProcess,Integer legalAndRegulatory,
                                                     Integer externalComplications,Integer marketAndReputation, int estimateOfChanceOnEnterpriseImpact) throws ComplisutraException {
        EnterpriseRiskDto  enterpriseRiskDto = new EnterpriseRiskDto();

        List<Integer> financialParameterRating = new ArrayList<>();
        List<Integer> nonFinancialParameterRating = new ArrayList<>();
        if (revenue != null) financialParameterRating.add(revenue);
        if (expenditure != null) financialParameterRating.add(expenditure);
        if (marketShare != null)financialParameterRating.add(marketShare);

        if (financialParameterRating.isEmpty()) {
            throw new ComplisutraException("All financial parameter are null");
        }
        if (technology != null) nonFinancialParameterRating.add(technology);
        if (peopleAndProcess != null)nonFinancialParameterRating.add(peopleAndProcess);
        if (legalAndRegulatory != null)nonFinancialParameterRating.add(legalAndRegulatory);
        if (externalComplications != null)nonFinancialParameterRating.add(externalComplications);
        if (marketAndReputation != null)nonFinancialParameterRating.add(marketAndReputation);

        if (nonFinancialParameterRating.isEmpty()) {
            throw new ComplisutraException("All non financial parameter are null");
        }
        Collections.sort(financialParameterRating,Collections.reverseOrder());
        Integer financialRating = financialParameterRating.get(0);
        Collections.sort(nonFinancialParameterRating,Collections.reverseOrder());
        Integer nonFinancialRating = nonFinancialParameterRating.get(0);


        Integer totalEnterpriseImpact  = financialRating * nonFinancialRating;
        Integer totalEnterpriseRisk  = totalEnterpriseImpact * estimateOfChanceOnEnterpriseImpact;
        List<ResidualRiskRating> residualRiskRatings =  residualRiskRatingRepository.findAll();
        String msg = getAggregateRRInterPretation(residualRiskRatings,totalEnterpriseRisk);

       enterpriseRiskDto.setInterpretation(msg);
       enterpriseRiskDto.setTotalEnterpriseRisk(totalEnterpriseRisk);
       enterpriseRiskDto.setRevenue(revenue);
       enterpriseRiskDto.setExpenditure(expenditure);
       enterpriseRiskDto.setMarketShare(marketShare);
       enterpriseRiskDto.setTechnology(technology);
       enterpriseRiskDto.setPeopleAndProcess(peopleAndProcess);
       enterpriseRiskDto.setLegalAndRegulatory(legalAndRegulatory);
       enterpriseRiskDto.setExternalComplications(externalComplications);
       enterpriseRiskDto.setMarketAndReputation(marketAndReputation);
       enterpriseRiskDto.setEstimateOfChanceOnEnterpriseImpact(estimateOfChanceOnEnterpriseImpact);
       enterpriseRiskDto.setTotalEnterpriseImpact(totalEnterpriseImpact);
       return enterpriseRiskDto;
    }

    /**
     * @param organisationDto
     * @return
     * @throws ComplisutraException
     */
    //@CacheEvict(value = {"organisationsData", "fetchAllOrganisation"}, allEntries = true)
    @Override
    public OrganisationResponseDto updateOrganizationUnit(OrganisationDto organisationDto) throws ComplisutraException {

        if(!StringUtils.equals(organisationDto.getOrganisationType(), "Organisation") &&
                organisationDto.getParentID() == 0){
            throw new ComplisutraException(" parent id is not blank or zero for "+ (StringUtils.equals(organisationDto.getOrganisationType(), "Department") ? "Department " : "Branch "));
        }

        Organisation  organizationUnit = organizationUnitRepository.findById(organisationDto.getOrganisationID())
                .orElseThrow(() -> new ResourceNotFoundException("Organization", "OrganizationID", organisationDto.getOrganisationID() + ""));

        if(!StringUtils.equals(organizationUnit.getOrganisationName(), organisationDto.getOrganisationName())){

            Optional<Organisation> optionalOrganizationUnit =
                    organizationUnitRepository.findByOrganisationNameAndParentIDAndIsActive(
                            organisationDto.getOrganisationName(), organisationDto.getParentID(), true);

            if (optionalOrganizationUnit.isPresent()) {
                throw new ComplisutraException("Organisation already registered with given name "
                        + organisationDto.getOrganisationName());
            }
        }

        ClazzAssembler.dtoToEntityMapping(organisationDto, organizationUnit);
        organizationUnit.setActive(Boolean.TRUE);

        if(StringUtils.equalsIgnoreCase(organisationDto.getOrganisationType(), OrganisationType.ORGANISATION.toString())){
            organizationUnit.setParentID(0);
        }else {
            ParentOrganisation parentOrganisation = parentOrganisationRepository.findAll().get(0);
            organizationUnit.setParentID(organisationDto.getParentID());
            organizationUnit.setParentOrganisationID(parentOrganisation.getParentOrganisationID());
        }
        organizationUnit.setActive(Boolean.TRUE);

        Organisation savedOrganizationUnit = organizationUnitRepository.save(organizationUnit);
        OrganisationResponseDto organisationResponseDto = new OrganisationResponseDto();
        ClazzAssembler.persistenceObjToDto(savedOrganizationUnit, organisationResponseDto);
        return organisationResponseDto;
    }


    /**
     * @param organizationType based on given parameters
     * @return
     * @throws ComplisutraException
     */
    //@Cacheable(value = "organisationsData",key= " (#organizationType!= null ? #organizationType : 'fetchOrganizationUnitType') +':' + #organisationName +':'+ #departmentName")
    @Override
    public List<OrganisationDto> fetchOrganizationUnitType(String organizationType, String organisationName, String departmentName,Integer userID,Integer parentOrganisationID) throws ComplisutraException {
        List<Organisation> organizationUnits = null;

        if(StringUtils.equalsIgnoreCase(organizationType, OrganisationType.ORGANISATION.toString())){
                if(userID!=null&& userID>0){
                List<Object[]> results = organizationUnitRepository.findOrganisationsByUserId(userID);

                Set<Integer> organisationIds = results.stream()
                        .map(result -> (Integer) result[1])
                        .collect(Collectors.toSet());
                Integer[] organisationIdsArray = organisationIds.toArray(new Integer[0]);
                organizationUnits = organizationUnitRepository.findByIdsAndNameFilter(organisationIdsArray, organisationName);
              }else if (userID==null) {
                    organizationUnits  = organizationUnitRepository.findAllByNameFilterAndParentOrganisationID(organisationName,parentOrganisationID);
                } else if(userID.equals(-1)) {
                organizationUnits  = organizationUnitRepository.findAllByNameFilterAndParentOrganisationID(organisationName,parentOrganisationID);
            }
        }else if(StringUtils.equalsIgnoreCase(organizationType, OrganisationType.DEPARTMENT.toString())){
            organizationUnits = organizationUnitRepository.findOrganisation(organizationType, organisationName,parentOrganisationID);
        }else if(StringUtils.equalsIgnoreCase(organizationType, OrganisationType.BRANCH.toString())){

            if(StringUtils.isNotBlank(organizationType) && StringUtils.isBlank(organisationName) && StringUtils.isBlank(departmentName)){
                organizationUnits = organizationUnitRepository.findByIsActiveAndOrganisationType(organizationType, null,parentOrganisationID);
            }else if(StringUtils.isNotBlank(organizationType) && StringUtils.isNotBlank(organisationName) &&  StringUtils.isBlank(departmentName)){
                organizationUnits = organizationUnitRepository.findOrganisation(organizationType, organisationName,parentOrganisationID);
            }else{
                organizationUnits = organizationUnitRepository.findOrganisation(organizationType, organisationName, departmentName);
            }
        }else{
            organizationUnits = organizationUnitRepository.findByIsActiveAndOrganisationType(null, null,parentOrganisationID);
        }


        if(organizationUnits == null || organizationUnits.isEmpty()){
            return new ArrayList<>();
        }
        return organizationUnits.stream().map(organisation1 -> ClazzAssembler.entityToDtoMapping(organisation1, new OrganisationDto())).collect(Collectors.toList());
    }


    /**
     * @return
     * @throws ComplisutraException
     */
    //@Cacheable(value="fetchAllOrganisation")
    @Override
    public List<OrganisationResponseDto> fetchAllOrganizationUnit() throws ComplisutraException {
        List<Organisation> allOrganizationUnits = organizationUnitRepository.findAll();
        List<OrganisationResponseDto> result = new ArrayList<>();
        for (Organisation unit : allOrganizationUnits) {
            if (unit.getParentID() == 0) {
                OrganisationResponseDto dto = mapEntityToDtoWithChilds(unit, allOrganizationUnits);
                result.add(dto);
            }
        }
        return result;
    }

    private OrganisationResponseDto mapEntityToDtoWithChilds(Organisation organizationUnit, List<Organisation> allOrganizationUnits) {
        OrganisationResponseDto dto = new OrganisationResponseDto();
        ClazzAssembler.entityToDtoMapping(organizationUnit, dto);

        List<OrganisationResponseDto> childDtos = allOrganizationUnits.stream()
                .filter(child -> child.getParentID() == organizationUnit.getOrganisationID())
                .map(child -> mapEntityToDtoWithChilds(child, allOrganizationUnits))
                .collect(Collectors.toList());

        dto.setChildren(childDtos);
        return dto;
    }

    @Override
    public List<OrganisationResponseDto> fetchCodeAndRegion(int organizationID) throws ComplisutraException {
        List<Organisation> organisations = organizationUnitRepository.findByOrganisationIDAndIsActive(organizationID,true);
        return organisations.stream().map(org -> ClazzAssembler.entityToDtoMapping(org, new OrganisationResponseDto())).collect(Collectors.toList());
    }

    /**
     * @param organisationID
     * @return
     * @throws ComplisutraException
     */
    //@CacheEvict(value = {"organisationsData", "fetchAllOrganisation"}, allEntries = true)
    @Override
    public Organisation inActiveOrganizationUnit(int organisationID) throws ComplisutraException {
        Organisation organisation = organizationUnitRepository.findById(organisationID).orElseThrow(
                () -> new ResourceNotFoundException("OrganizationUnit","organizationUnitID" ,organisationID+"")
        );

        List<Organisation> organisations = organizationUnitRepository.findByIsActiveAndParentID(Boolean.TRUE, organisationID);
        if(organisations != null && organisations.size() > 0){
            throw new ComplisutraException(organisation.getOrganisationType()+" can not in-active, inactive department or branch first");
        }
        organisation.setActive(Boolean.FALSE);
        organizationUnitRepository.save(organisation);
        return organisation;
    }
}
