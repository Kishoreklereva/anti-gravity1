package com.complisutra.parentorganisation.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.parentorganisation.app.domain.entity.ParentOrganisation;
import com.complisutra.parentorganisation.app.domain.repository.ParentOrganisationRepository;
import com.complisutra.parentorganisation.app.services.model.ParentOrganisationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ParentOrganisationService implements IParentOrganisationService {

    private static Logger LOGGER = LoggerFactory.getLogger(ParentOrganisationService.class);

    @Autowired
    private ParentOrganisationRepository parentOrganisationRepository;

    @Autowired
    private OrganisationRepository organisationRepository;

    /**
     * @param parentOrganisationDto
     * @return
     * @throws ComplisutraException
     */

    //@CacheEvict(value = {"parentOrganisation","findAllOrganization"}, allEntries = true)
    @Override
    public ParentOrganisationDto createParentOrganization(ParentOrganisationDto parentOrganisationDto) throws ComplisutraException {

        ParentOrganisation parentOrganisation = null;

        //check organization exist with organization name
        Optional<ParentOrganisation> optionalOrganizationMaster = parentOrganisationRepository.findByOrganisationNameAndIsActive(parentOrganisationDto.getOrganisationName(), true);

        if (optionalOrganizationMaster.isPresent()) {
            throw new ComplisutraException("Parent organisation already registered with given name "
                    + parentOrganisationDto.getOrganisationName());
        }
        parentOrganisation = new ParentOrganisation();

        // convert DTO to entity object
        ClazzAssembler.dtoToEntityMapping(parentOrganisationDto, parentOrganisation);

        // save N update organization master
        parentOrganisation.setActive(Boolean.TRUE);
        parentOrganisationRepository.save(parentOrganisation);
        ClazzAssembler.persistenceObjToDto(parentOrganisation,parentOrganisationDto);
        return parentOrganisationDto;
    }


    /**
     * @param parentOrganisationDto
     * @return
     * @throws ComplisutraException
     */
    //@CacheEvict(value = {"parentOrganisation","findAllOrganization"}, allEntries = true)
    @Override
    public ParentOrganisationDto updateParentOrganization(ParentOrganisationDto parentOrganisationDto) throws ComplisutraException {

        ParentOrganisation  parentOrganisation = parentOrganisationRepository.findById(parentOrganisationDto.getOrganisationID()).orElseThrow(
                () -> new ResourceNotFoundException("Parent Organisation", "parent Organisation ID", parentOrganisationDto.getOrganisationID() + ""));
        ClazzAssembler.dtoToEntityMapping(parentOrganisationDto, parentOrganisation);
        // update organization master
        parentOrganisation.setActive(Boolean.TRUE);
        parentOrganisationRepository.save(parentOrganisation);
        return parentOrganisationDto;
    }


    /**
     * @param organizationName
     * @return
     * @throws ComplisutraException
     */
    @Override
    //@Cacheable(key= " #organizationName!= null ? #organizationName : 'findAllOrganization'", value = "parentOrganisation")
    public List<ParentOrganisationDto> findAllOrganization(Integer pageNo, Integer pageSize,String organizationName) throws ComplisutraException {
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }
        List<ParentOrganisation> parentOrganisations = parentOrganisationRepository.findByIsActiveAndOrganisationName(Boolean.TRUE, organizationName,pageable).orElseThrow(
                () -> new ComplisutraException("Organization not found !!")
        );

        return parentOrganisations.stream().map(parentOrganisation -> ClazzAssembler.entityToDtoMapping(parentOrganisation, new ParentOrganisationDto())).collect(Collectors.toList());
    }

    /**
     * @param organizationID
     * @return
     * @throws ComplisutraException
     */
    @Override
    //@Cacheable(key = "#organizationID", value = "parentOrganisation")
    public ParentOrganisationDto findOrganizationById(int organizationID) throws ComplisutraException {
        ParentOrganisation parentOrganisation = parentOrganisationRepository.findById(organizationID).orElseThrow(
                () -> new ResourceNotFoundException("Parent Organisation", "ParentOrganisationID", organizationID+"")
        );
        return ClazzAssembler.entityToDtoMapping(parentOrganisation, new ParentOrganisationDto());
    }

    /**
     * @param parentOrganisationID
     * @throws ComplisutraException
     */
    //@CacheEvict(value = {"parentOrganisation","findAllOrganization"}, allEntries = true)
    @Override
    public boolean inActiveOrganization(int parentOrganisationID) throws ComplisutraException {
        // fetch organization by organizationID, if not found then throw error
        ParentOrganisation parentOrganisation = parentOrganisationRepository.findById(parentOrganisationID).orElseThrow(
                () -> new ResourceNotFoundException("Parent Organisation", "ParentOrganisationID", parentOrganisationID + "")
        );
        List<Organisation> organisations =organisationRepository.findByParentOrganisationIDAndIsActive(parentOrganisationID,true);
        if (organisations!=null && organisations.size()>0){
            throw new ComplisutraException("First deactivate organisation for "+parentOrganisation.getOrganisationName()
            );
        }
        parentOrganisation.setActive(Boolean.FALSE);
        parentOrganisationRepository.save(parentOrganisation);
        return true;
    }
}
