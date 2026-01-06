package com.complisutra.circular.app.service;

import com.complisutra.circular.app.domain.entity.Circular;
import com.complisutra.circular.app.domain.entity.Regulation;
import com.complisutra.circular.app.domain.repository.ICircularRepository;
import com.complisutra.circular.app.domain.repository.IRegulationRepository;
import com.complisutra.circular.app.service.model.*;
import com.complisutra.common.constants.CircularStatus;
import com.complisutra.common.fileUpload.service.FileUploadService;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.control.app.domain.entity.RiskControlMapping;
import com.complisutra.control.app.domain.repository.RiskControlMappingRepository;
import com.complisutra.control.app.service.model.ControlResponseDto;
import com.complisutra.process.app.domain.entity.Attachment;
import com.complisutra.process.app.domain.entity.Process;
import com.complisutra.process.app.domain.entity.ProcessProductMapping;
import com.complisutra.process.app.domain.entity.SubProcess;
import com.complisutra.process.app.domain.repository.AttachmentRepository;
import com.complisutra.process.app.domain.repository.ProcessProductRepository;
import com.complisutra.process.app.services.model.ReferenceType;
import com.complisutra.process.app.services.model.StatusType;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import com.complisutra.process.app.services.model.requestDto.ProcessDtoVersionAndStatus;
import com.complisutra.process.app.services.model.requestDto.ProcessVersionDto;
import com.complisutra.process.app.services.model.requestDto.SubProcessDto;
import com.complisutra.process.app.services.model.responseDto.*;
import com.complisutra.product.app.domain.entity.ProductMaster;
import com.complisutra.product.app.services.model.ProductDto;
import com.complisutra.product.app.services.model.ProductResponseDto;
import com.complisutra.regulation.app.service.IRegulationService;
import com.complisutra.risk.app.domain.entity.Risk;
import com.complisutra.risk.app.domain.entity.RiskMapping;
import com.complisutra.risk.app.domain.repository.RiskMappingRepository;
import com.complisutra.risk.app.service.model.RiskResponseDto;
import com.complisutra.user.app.domain.entity.UserProfile;
import com.complisutra.user.app.domain.repository.UserProfileRepository;
import jakarta.transaction.Transactional;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.EmailEvents.*;
import static com.complisutra.common.constants.TokenConstant.CIRCULAR;

@Service
public class CircularService extends AbstractApplicationService implements ICircularService {

    @Autowired
    private ICircularRepository circularRepository;

    @Autowired
    private RiskMappingRepository riskMappingRepository;

    @Autowired
    private RiskControlMappingRepository riskControlMappingRepository;

    @Autowired
    private IRegulationRepository regulationRepository;

    @Autowired
    AttachmentRepository attachmentRepository;

    @Autowired
    FileUploadService fileUploadService;

    @Autowired
    private TokenService tokenService;
    @Autowired
    private ProcessProductRepository processProductRepository;

    /**
     * @param circularDto - CircularDto Object
     * @return
     * @throws ComplisutraException
     */
//    @Caching(
//            put= { @CachePut(value= "circular", key= "#circularDto.circularID") },
//            evict= { @CacheEvict(value= {"circular"}, allEntries= true) }
//    )
    @Override
    @Transactional
    public CircularResponseDto createCircular(CircularDto circularDto) throws ComplisutraException {
        Optional<Circular> existingCircular = circularRepository.findByCircularNameAndIsActiveAndOrganisationID(circularDto.getCircularName(),true, circularDto.getOrganisationID());
        if (existingCircular.isPresent()) {
            throw new ComplisutraException("Circular already registered with given name: " + circularDto.getCircularName());
        }
        CircularResponseDto circularResponseDto =new CircularResponseDto();

        Circular circular = new Circular();
        ClazzAssembler.dtoToEntityMapping(circularDto, circular);
        String serialNo = tokenService.generateToken(CIRCULAR,circularDto.getOrganisationID()).getToken();
        circular.setCircularSerialNo(serialNo);
        circular.setActive(Boolean.TRUE);

        // save circular
        circularRepository.save(circular);

        // get circular id
        int id = circular.getCircularID();
        // save product circular mapping
        saveCircularProductMapping(circularDto,id);
        // save circular attachments
        saveCircularAttachment(circularDto.getAttachmentPath(), id, ReferenceType.Circular);
        // save regulation and attachments
        saveRegulationAndAttachment(circularDto, id);

        //retrieve and set regulation to response dto
        circularResponseDto.setRegulations(getRegulationDtoList(id));

        //retrieve and set circular attachment to response dto
        setCircularResponseDto(id, circularResponseDto);

        //retrieve set product
        setProductMappingToResponseDto(id, circularResponseDto);
        // converting object from
        ClazzAssembler.persistenceObjToDto(circular,circularResponseDto);

        if (StringUtils.equalsIgnoreCase(circular.getCircularStatus(),StatusType.SUBMITTED.toString())){
            String [] role ={"CIRCULAR_VALIDATOR"};
//            sendNotificationToUser(role, CIRCULAR_VALIDATOR);
        }
        return circularResponseDto;
    }


    private void setProductMappingToResponseDto(int id, CircularResponseDto circularResponseDto) {
        List<ProcessProductMapping> processProducts = processProductRepository.findByCircularID(id);
        List<Integer> productIds = processProducts.stream().map(ProcessProductMapping::getProductID).collect(Collectors.toList());
        circularResponseDto.setProducts(productIds);
    }

    private void saveCircularAttachment(List<String> circularDto, int id, ReferenceType circular) throws ComplisutraException {
        if (circularDto != null && circularDto.size() > 0) {
            for (String attachmentPath : circularDto) {
                fileUploadService.saveAttachment(id, circular.toString(), attachmentPath);
            }
        }
    }


    private void saveCircularProductMapping(CircularDto circularDto, int id) {
        if(circularDto.getProducts().size() > 0){
            for (int productId : circularDto.getProducts()) {
                if (productId > 0) {
                    ProcessProductMapping processProductMapping = new ProcessProductMapping();
                    processProductMapping.setProductID(productId);
                    processProductMapping.setCircularID(id);
                    processProductRepository.save(processProductMapping);
                }
            }
        }
    }

    @Override
    @Transactional
    public CircularResponseDto updateCircular(CircularDto circularDto) throws ComplisutraException {
        CircularResponseDto circularResponseDto = new CircularResponseDto();
        Circular circular= null;

        if (circularDto.getCircularID() > 0) {
            circular = circularRepository.findById(circularDto.getCircularID()).orElseThrow(
                    () -> new ResourceNotFoundException("Circular", "Circular ID", circularDto.getCircularID() + "")
            );
        }
        inactiveRegulations(circularDto,circular);
        processProductRepository.deleteProductByCircularID(circularDto.getCircularID());

        ClazzAssembler.dtoToEntityMapping(circularDto, circular);
        Circular updatedCircular= circularRepository.save(circular);

        if (circularDto.getAttachmentPath() != null && circularDto.getAttachmentPath().size()>0) {
            List<Attachment> attachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(circular.getCircularID(), ReferenceType.Circular.toString(),true);
            attachments =attachments.stream().map(attachment -> {
                attachment.setActive(Boolean.FALSE);
                return attachment;
            }).collect(Collectors.toList());
            attachmentRepository.saveAll(attachments);
            for (String attachmentPath :circularDto.getAttachmentPath()){
                fileUploadService.saveAttachment(updatedCircular.getCircularID(), ReferenceType.Circular.toString(),attachmentPath);
            }
        }

        if(circularDto.getProducts().size() > 0) {
            saveCircularProductMapping(circularDto, circularDto.getCircularID());
        }

        // save regulations and attachments
        if (!circularDto.getRegulations().isEmpty() && circularDto.getRegulations().size()>0) {
            for (RegulationDto regulationDto : circularDto.getRegulations()) {
                List<RiskMapping> riskList = riskMappingRepository.getRiskMappingByCircularIDAndRegulationID(circular.getCircularID(), regulationDto.getRegulationID());
                if (regulationDto.getRegulationID() > 0) {
                    cloneAndInActiveRisksAndControls(riskList, circularDto.getCircularID(), regulationDto.getRegulationID());
                }
            }
                saveRegulationAndAttachment(circularDto, updatedCircular.getCircularID());
        }

        ClazzAssembler.persistenceObjToDto(updatedCircular,circularResponseDto);

        circularResponseDto.setRegulations(getRegulationDtoList(circularDto.getCircularID()));
        //retrieve and set circular attachment to response dto
        setCircularResponseDto(circularDto.getCircularID(), circularResponseDto);
//        circularResponseDto.setAttachmentPath(getAttachments(circularDto.getCircularID(),ReferenceType.Circular.toString()));
        //set product
        setProductMappingToResponseDto(circularDto.getCircularID(), circularResponseDto);

//        if (StringUtils.equalsIgnoreCase(circular.getCircularStatus(),StatusType.SUBMITTED.toString())){
//            //notification to process_validator
//            String [] role ={"CIRCULAR_VALIDATOR"};
//            sendNotificationToUser(role, CIRCULAR_VALIDATOR);
//        } else if (StringUtils.equalsIgnoreCase(circular.getCircularStatus(),StatusType.REJECTED.toString())) {
//            String [] role ={"CIRCULAR_CREATOR"};
//            sendNotificationToUser(role, CIRCULAR_CREATOR);
//        }
        return circularResponseDto;
    }

    private void setCircularResponseDto(int circularDto, CircularResponseDto circularResponseDto) {
        List<Attachment> circularAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(circularDto, ReferenceType.Circular.toString(), true);
        List<String> circularAttachmentPaths = circularAttachments.stream()
                .map(Attachment::getAttachmentPath)
                .collect(Collectors.toList());
        circularResponseDto.setAttachmentPath(circularAttachmentPaths);
    }

    private void cloneAndInActiveRisksAndControls(List<RiskMapping> riskMappings,Integer circularId,Integer regulationID) {
        if (riskMappings != null && !riskMappings.isEmpty()) {
            for (RiskMapping existingRisk : riskMappings) {
                RiskMapping riskMapping = setAndSaveRiskMapping(circularId,regulationID,existingRisk);

                List<RiskControlMapping> riskControlMappings = riskControlMappingRepository.findByRiskMappingIDAndIsActive(existingRisk.getRiskMappingID(),true);
                if (riskControlMappings != null && riskControlMappings.size() > 0) {
                    riskControlMappings.forEach(riskControls -> {
                        setAndSaveRiskControlMapping(riskMapping,riskControls);
                        riskControls.setActive(Boolean.FALSE);
                        riskControlMappingRepository.save(riskControls);
                    });
                }
                existingRisk.setActive(Boolean.FALSE);
                riskMappingRepository.save(existingRisk);
            }
        }
    }
    private void inactiveRegulations(CircularDto circularDto, Circular circular) {

        // load existing regulations
        List<Regulation> regulations = regulationRepository.findByCircularID(circular.getCircularID());

        if (circularDto.getRegulations() != null && !circularDto.getRegulations().isEmpty()) {
            for (Regulation regulation : regulations) {
                if (StringUtils.equalsIgnoreCase(circularDto.getCircularStatus(), StatusType.DRAFT.toString())) {
                    regulationRepository.delete(regulation);
                    List<Attachment> attachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(regulation.getRegulationID(), ReferenceType.Regulation.toString(), true);
                    for (Attachment attachmentPath : attachments) {
                        attachmentRepository.delete(attachmentPath);
                    }
                    circularDto.setCircularStatus(String.valueOf(StatusType.DRAFT));
                } else if(StringUtils.equalsIgnoreCase(circularDto.getCircularStatus(),StatusType.SUBMITTED.toString())) {
                    regulation.setActive(Boolean.FALSE);
                    List<Attachment> attachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(regulation.getRegulationID(), ReferenceType.Regulation.toString(), true);
                    for (Attachment attachmentPath : attachments) {
                        attachmentPath.setActive(false);
                        attachmentRepository.save(attachmentPath);
                    }
                    circularDto.setCircularStatus(String.valueOf(StatusType.SUBMITTED));
                    regulationRepository.save(regulation);
                }
            }
        }
    }

    /**
     * @param circularID
     * @return Circular details based on given circularID
     * @throws ComplisutraException
     */
//    @Cacheable(value = "Circular",key= " #circularID")
    @Override
    public CircularDtoVersionAndStatus findCircularById(int circularID) throws ComplisutraException {

        Circular circular = circularRepository.findById(circularID).orElseThrow(
                () -> new ResourceNotFoundException("Circular", "circularID", circularID + "")
        );

        List<CircularVersionDto> circularVersion = new ArrayList<>();

        //fetch Regulations for circular

        List<ProcessProductMapping> processProducts = processProductRepository.findByCircularID(circularID);
        List<Integer> productIds = processProducts.stream().map(ProcessProductMapping::getProductID).collect(Collectors.toList());

        List<RegulationDto> regulationDtoList = getRegulationDtoList(circularID);

        List<Attachment> circularAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(circularID,ReferenceType.Circular.toString(),true);
        List<String> circularAttachmentPaths = circularAttachments.stream()
                .map(Attachment::getAttachmentPath)
                .collect(Collectors.toList());

        CircularDtoVersionAndStatus circularDtoVersionAndStatus= new CircularDtoVersionAndStatus();
        circularDtoVersionAndStatus.setRegulations(regulationDtoList);
        circularDtoVersionAndStatus.setAttachmentPath(circularAttachmentPaths);
        circularDtoVersionAndStatus.setProducts(productIds);
        if (circular.getParentCircularID() > 0) {
            circularVersionRecursion(circular.getParentCircularID(),circularVersion);
        }
        circularDtoVersionAndStatus.setCircularVersionDtos(circularVersion);

        return ClazzAssembler.entityToDtoMapping(circular,circularDtoVersionAndStatus);
    }

    private List<RegulationDto> getRegulationDtoList(Integer id) {
        List<Regulation> regulationList = regulationRepository.findRegulationsByCircularID(id);
        List<RegulationDto> regulationDtoList = regulationList.stream().map(regulation -> {
            RegulationDto regulationDto= new RegulationDto();
            ClazzAssembler.entityToDtoMapping(regulation,regulationDto);
//            List<Attachment> regulationAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(regulation.getRegulationID(),ReferenceType.Regulation.toString(),true);
//            List<String> regulationAttachmentPath = regulationAttachments.stream()
//                    .map(Attachment::getAttachmentPath)
//                    .collect(Collectors.toList());
//            regulationDto.setAttachmentPath(regulationAttachmentPath);
            return regulationDto;
        }).collect(Collectors.toList());
        return regulationDtoList;
    }


    private void circularVersionRecursion(int circularID, List<CircularVersionDto> circularVersionDtos) {
        Circular parentCircular = circularRepository.findById(circularID)
                .orElseThrow(() -> new ResourceNotFoundException("Circular", "circularID", circularID+""));

        // Converting the  process to ProcessDto
        CircularVersionDto parentCircularDto = new CircularVersionDto();
        ClazzAssembler.entityToDtoMapping(parentCircular, parentCircularDto);
        parentCircularDto.setCircularVersion(parentCircular.getCircularSerialNo());
        // Adding process version
        circularVersionDtos.add(parentCircularDto);

        //calling the method with the parent circular's parentID
        if (parentCircular.getParentCircularID() > 0) {
            circularVersionRecursion(parentCircular.getParentCircularID(), circularVersionDtos);
        }
    }

    @Override
    public CircularStatusResponse fetchAllCircular(Integer pageNo, Integer pageSize, String[] status, String circularSerialNo, String circularName, String productName,String organisationName,Integer organisationID) throws ComplisutraException {

        // create pagination object
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }

        // create response object
        CircularStatusResponse circularStatusResponse = new CircularStatusResponse();
//
        // fetch data by status wise
        for(String s : status){

            Page<Object[]> circularList = circularRepository.findByCircularNameAndCircularStatus(new String[]{s}, circularSerialNo, circularName,productName, organisationName,organisationID,pageable);
            // construct object
            List<CircularResponseDto> circularResponseDtos = getCircularResponseDtos(circularList);

            // set object based on status
            if(StringUtils.equalsIgnoreCase(s, StatusType.DRAFT.toString())){
                circularStatusResponse.setDraftCirculars(getPaginationObject(circularList, circularResponseDtos));
            }else if(StringUtils.equals(s, StatusType.SUBMITTED.toString())){
                circularStatusResponse.setSubmittedCirculars(getPaginationObject(circularList, circularResponseDtos));
            }else if(StringUtils.equals(s, StatusType.APPROVED.toString())){
                circularStatusResponse.setApprovedCirculars(getPaginationObject(circularList, circularResponseDtos));
            }
        }
        return circularStatusResponse;
    }

    private PaginationResponse getPaginationObject(Page<Object[]> circularList, List<CircularResponseDto> circularResponseDtos) {
        PaginationResponse<List<CircularResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(circularList.getNumber());
        paginationResponse.setPageSize(circularList.getSize());
        paginationResponse.setTotalPages(circularList.getTotalPages());
        paginationResponse.setTotalRecords(circularList.getTotalElements());
        paginationResponse.setData(circularResponseDtos);
        return paginationResponse;
    }
    private List<CircularResponseDto> getCircularResponseDtos(Page<Object[]> circularList) {
        List<CircularResponseDto> circularResponseDtos =  circularList.stream().map(circularArr -> {
            CircularResponseDto circularDto = new CircularResponseDto();
            circularDto.setCircularID(ComplisutraUtil.optInt.apply(circularArr[0]));
            circularDto.setCircularNo(ComplisutraUtil.optString.apply(circularArr[1]));
            circularDto.setCircularName(ComplisutraUtil.optString.apply(circularArr[2]));
            circularDto.setGroupCircularID(ComplisutraUtil.optInt.apply(circularArr[3]));
            circularDto.setExternalRegulations(ComplisutraUtil.optString.apply(circularArr[4]));
            circularDto.setBriefAboutIt(ComplisutraUtil.optString.apply(circularArr[5]));
            circularDto.setInternalPolicy(ComplisutraUtil.optString.apply(circularArr[6]));
            circularDto.setIssuingAuthority(ComplisutraUtil.optString.apply(circularArr[7]));
            circularDto.setCircularStatus(ComplisutraUtil.optString.apply(circularArr[8]));
            circularDto.setCreatorNotes(ComplisutraUtil.optString.apply(circularArr[9]));
            circularDto.setValidatorNotes(ComplisutraUtil.optString.apply(circularArr[10]));
            circularDto.setCircularSerialNo(ComplisutraUtil.optString.apply(circularArr[11]));
            circularDto.setDepartmentID(ComplisutraUtil.optInt.apply(circularArr[12]));
            circularDto.setOrganisationName(ComplisutraUtil.optString.apply(circularArr[13]));
            circularDto.setProductName(ComplisutraUtil.optString.apply(circularArr[14]));
            circularDto.setOrganisationID(ComplisutraUtil.optInt.apply(circularArr[15]));
            circularDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(circularArr[16]));
            circularDto.setCreatedBy(ComplisutraUtil.optString.apply(circularArr[17]));
            circularDto.setUpdatedBy(ComplisutraUtil.optString.apply(circularArr[18]));
            circularDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(circularArr[19]));
            return circularDto;
        }).collect(Collectors.toList());
        return circularResponseDtos;
    }

    @Override
    public CircularStatusResponse fetchValidatorCircular(Integer pageNo, Integer pageSize, String[] statusArr, String processSerialNo,String processName,String productName,String organisationName,Integer organisationID) throws ComplisutraException {
        String[] newArr = new String[statusArr.length];
        int i = 0;
        for(String status : statusArr){
            if(StringUtils.equals(status, StatusType.DRAFT.toString())){
                status = StatusType.SUBMITTED.toString();
            }
            newArr[i++] = status;
        }
        return fetchAllCircular(pageNo, pageSize, newArr, processSerialNo, processName, productName, organisationName,organisationID);

    }

    public CircularResponseDto validateCircular(CircularDto circularDto) throws ComplisutraException {
        CircularResponseDto circularResponseDto = new CircularResponseDto();
        Circular circular = circularRepository.findById(circularDto.getCircularID()).orElseThrow(
                () -> new ResourceNotFoundException("Circular", "circularID", circularDto.getCircularID() + "")
        );

        ClazzAssembler.dtoToEntityMapping(circularDto,circular);
        circular.setValidatorNotes(circularDto.getValidatorNotes());
        circularRepository.save(circular);

        if (StringUtils.equalsIgnoreCase(circularDto.getCircularStatus(),StatusType.REJECTED.toString())) {
            circularDto.setCircularStatus(StatusType.DRAFT.toString());
            ClazzAssembler.dtoToEntityMapping(circularDto,circular);
            circularRepository.save(circular);
        }
        if (circular.getParentCircularID() > 0 && StringUtils.equalsIgnoreCase(circular.getCircularStatus(),StatusType.APPROVED.toString())) {
            Optional<Circular> optionalCircular = circularRepository.findById(circular.getParentCircularID());
            optionalCircular.ifPresent(circular1 -> {
                circular1.setCircularStatus(StatusType.RETIRE.toString());
                circularRepository.save(circular1);
            });
        }
        ClazzAssembler.entityToDtoMapping(circular,circularResponseDto);

        if (StringUtils.equalsIgnoreCase(circular.getCircularStatus(),StatusType.DRAFT.toString())){
            //notification to process_validator
            String [] role ={"CIRCULAR_CREATOR"};
//            sendNotificationToUser(role, CIRCULAR_CREATOR);
        }
        return circularResponseDto;
    }

    /**
     * @param circularName - Input CircularName for filter
     * @return Circular Details based on  given parameter
     * @throws ComplisutraException
     */
//    @Cacheable(value = "findAllCircular",key= " #circularName!= null ? #circularName : 'AllCircular'")
//    @Override


    /**
     * @param circularID - Input CircularID
     * @throws ComplisutraException
     */
//    @CacheEvict(value = {"circularID"}, allEntries = true)
    @Override
    @Transactional
    public boolean inActiveCircular(int circularID) throws ComplisutraException {
        Circular circular = circularRepository.findById(circularID).orElseThrow(
                () -> new ResourceNotFoundException("circular", "circularID", circularID + "")
        );
        List<Regulation> regulations = regulationRepository.findByCircularID(circularID);
        List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByCircularIDAndRegulationID(circularID,0);

        if (riskMappings!=null && riskMappings.size()>0){
            throw new ComplisutraException("First deactivate risk for "+circular.getCircularName()
            );
        }
        if (regulations != null && !regulations.isEmpty()) {
            for (Regulation regulation : regulations) {
                regulation.setActive(Boolean.FALSE);
                regulationRepository.save(regulation);
            }
        }
        circular.setActive(Boolean.FALSE);
        circularRepository.save(circular);
        return true;
    }

    /**
     * @param circularDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    @Transactional
    public CircularResponseDto modifyCircular(CircularDto circularDto) throws ComplisutraException {
        Circular existingCircular = circularRepository.findById(circularDto.getCircularID()).orElseThrow(
                () -> new ResourceNotFoundException("Process ", "ProcessID", circularDto.getCircularID() + "")
        );
        Circular clonedCircular = null;
        try {
            clonedCircular = (Circular) existingCircular.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }

        String serialNos = tokenService.processSerialNo(clonedCircular.getCircularSerialNo());
        clonedCircular.setCircularStatus(StatusType.DRAFT.toString());
        clonedCircular.setCircularID(0);
        clonedCircular.setParentCircularID(existingCircular.getCircularID());
        clonedCircular.setCreatorNotes(circularDto.getValidatorNotes());
        clonedCircular.setValidatorNotes(null);
        clonedCircular.setCircularSerialNo(serialNos);
        CircularResponseDto circularResponseDto1 = new CircularResponseDto();
        circularRepository.save(clonedCircular);
        Integer clonedCircularID = clonedCircular.getCircularID();
        saveCircularAttachment(circularDto.getAttachmentPath(), clonedCircularID, ReferenceType.Circular);

        if (circularDto.getProducts().size() > 0) {
            saveCircularProductMapping(circularDto, clonedCircularID);
        }

        //cloned regulation and risk mapping for
        if (circularDto.getRegulations() != null && !circularDto.getRegulations().isEmpty()) {
            for (RegulationDto regulationDto : circularDto.getRegulations()) {
                Regulation regulation = new Regulation();
                regulation.setRegulationDescription(regulationDto.getRegulationDescription());
                regulation.setCircularID(clonedCircularID);
                regulation.setActive(Boolean.TRUE);
                regulationRepository.save(regulation);
                regulation = regulationRepository.findById(regulation.getRegulationID()).orElse(null);

//                saveCircularAttachment(regulationDto.getAttachmentPath(), regulation.getRegulationID(), ReferenceType.Regulation);
                List<RiskMapping> riskList = riskMappingRepository.getRiskMappingByCircularIDAndRegulationID(existingCircular.getCircularID(), regulationDto.getRegulationID());
                saveRiskMappings(riskList, clonedCircularID, regulation);
            }
        }

        //cloned risk mapping for circular
        List<RiskMapping> riskList = riskMappingRepository.getRiskMappingByCircularIDAndRegulationID(existingCircular.getCircularID(),0);
        if(riskList != null && riskList.size()>0) {
            for (RiskMapping existingRisk : riskList) {
                RiskMapping riskMapping = setAndSaveRiskMapping(clonedCircularID,0,existingRisk);
                saveRiskControlMapping(existingRisk, riskMapping);
            }
        }

        //retrieve and set regulation
        List<RegulationDto> regulationDtoList = getRegulationDtoList(clonedCircularID);
        circularResponseDto1.setRegulations(regulationDtoList);
        //set product to response dto
        setProductMappingToResponseDto(clonedCircularID, circularResponseDto1);

        //set circular Attachment
        setCircularResponseDto(clonedCircularID, circularResponseDto1);

        ClazzAssembler.entityToDtoMapping(clonedCircular, circularResponseDto1);
        return circularResponseDto1;
    }


    private void saveRiskMappings(List<RiskMapping> riskList, Integer circularID, Regulation regulation) {
        for (RiskMapping existingRisk : riskList) {
            Integer regulationID=regulation.getRegulationID();
            RiskMapping riskMapping = setAndSaveRiskMapping(circularID, regulationID, existingRisk);
            saveRiskControlMapping(existingRisk, riskMapping);
        }
    }

    private RiskMapping setAndSaveRiskMapping(Integer circularID, Integer regulationID, RiskMapping existingRisk) {
        RiskMapping riskMapping = new RiskMapping();
        riskMapping.setRiskID(existingRisk.getRiskID());
        riskMapping.setCircularID(circularID);
        riskMapping.setRegulationID(regulationID);
        riskMapping.setActive(Boolean.TRUE);
        riskMappingRepository.save(riskMapping);
        return riskMapping;
    }

    private void saveRiskControlMapping(RiskMapping existingRisk, RiskMapping riskMapping) {
        List<RiskControlMapping> riskMappings = riskControlMappingRepository.findByRiskMappingIDAndIsActive(existingRisk.getRiskMappingID(),true);
        if(riskMappings!=null && riskMappings.size()>0) {
            for (RiskControlMapping riskControlMappingMapping : riskMappings) {
                setAndSaveRiskControlMapping(riskMapping, riskControlMappingMapping);
            }
        }
    }

    private void setAndSaveRiskControlMapping(RiskMapping riskMapping, RiskControlMapping riskControlMappingMapping) {
        RiskControlMapping newRiskMapping = new RiskControlMapping();
        newRiskMapping.setRiskMappingID(riskMapping.getRiskMappingID());
        newRiskMapping.setControlID(riskControlMappingMapping.getControlID());
        newRiskMapping.setActive(Boolean.TRUE);
        riskControlMappingRepository.save(newRiskMapping);
    }


    @Override
    public List<CircularDto> findAllCircular(Integer groupCircularID) throws ComplisutraException {
        List<Circular> circularList = circularRepository.findByIsActiveAndGroupCircular(true,groupCircularID);
        return circularList.stream().map(circular -> ClazzAssembler.entityToDtoMapping(circular,new CircularDto())).collect(Collectors.toList());
    }

    @Override
    public boolean inActiveRegulation(int regID) throws ComplisutraException {
        Regulation regulation = regulationRepository.findById(regID).orElseThrow(
                () -> new ResourceNotFoundException("regulation ", "regulationID", regID + "")
        );
        List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByCircularIDAndRegulationID(regulation.getCircularID(), regID);
        if (riskMappings != null && riskMappings.size() > 0) {
            throw new ComplisutraException("First deactivate risk for " + regulation.getRegulationDescription()
            );
        }
        return true;
    }

    @Override
    public CircularSummaryResponseDto getCircularSummary(Integer circularID) throws ComplisutraException {

        List<Object[]> circularDetails = circularRepository.getCircularSummary(circularID);

        // populate circular details in response object
        CircularSummaryResponseDto circularSummaryResponseDto = getCircularSummaryResponse(circularDetails);

        List<Object[]> riskDetail  = circularRepository.getCircularRiskDetails(circularID,0);

        List<RegulationResponse> regulationResponseList = populateRegulationList(circularDetails);
        if(regulationResponseList.get(0).getRegulationID()>0) {
            circularSummaryResponseDto.setRegulations(regulationResponseList);
            circularSummaryResponseDto.setRisks(getRiskDetails(riskDetail));
        }else {
            circularSummaryResponseDto.setRisks(getRiskDetails(riskDetail));
        }
        return circularSummaryResponseDto;
    }


    private CircularSummaryResponseDto getCircularSummaryResponse(List<Object[]> circularDetails) {
        CircularSummaryResponseDto circularSummaryResponseDto = new CircularSummaryResponseDto();
        Object[] circularSummary = circularDetails.get(0);
        circularSummaryResponseDto.setCircularID(ComplisutraUtil.optInt.apply(circularSummary[0]));
        circularSummaryResponseDto.setCircularSerialNo(ComplisutraUtil.optString.apply(circularSummary[1]));
        circularSummaryResponseDto.setCircularName(ComplisutraUtil.optString.apply(circularSummary[2]));
        circularSummaryResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(circularSummary[3]));
        circularSummaryResponseDto.setCircularStatus(ComplisutraUtil.optString.apply(circularSummary[4]));
        circularSummaryResponseDto.setCreatorNotes(ComplisutraUtil.optString.apply(circularSummary[5]));
        circularSummaryResponseDto.setValidatorNotes(ComplisutraUtil.optString.apply(circularSummary[6]));
        circularSummaryResponseDto.setGroupCircularID(ComplisutraUtil.optInt.apply(circularSummary[7]));
        circularSummaryResponseDto.setNewCircularDate(ComplisutraUtil.optString.apply(circularSummary[8]));
        circularSummaryResponseDto.setParentCircularID(ComplisutraUtil.optInt.apply(circularSummary[9]));
        circularSummaryResponseDto.setExternalRegulations(ComplisutraUtil.optString.apply(circularSummary[10]));
        circularSummaryResponseDto.setBriefAboutIt(ComplisutraUtil.optString.apply(circularSummary[11]));
        circularSummaryResponseDto.setIssuingAuthority(ComplisutraUtil.optString.apply(circularSummary[12]));
        circularSummaryResponseDto.setInternalPolicy(ComplisutraUtil.optString.apply(circularSummary[13]));
        circularSummaryResponseDto.setCircularNo(ComplisutraUtil.optString.apply(circularSummary[14]));
        circularSummaryResponseDto.setGroupCircularName(ComplisutraUtil.optString.apply(circularSummary[15]));
        circularSummaryResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(circularSummary[18]));
//        circularSummaryResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(circularSummary[19]));
        circularSummaryResponseDto.setProductName(ComplisutraUtil.optString.apply(circularSummary[19]));
        circularSummaryResponseDto.setThemeID(ComplisutraUtil.optInt.apply(circularSummary[21]));
        circularSummaryResponseDto.setThemeName(ComplisutraUtil.optString.apply(circularSummary[22]));
        circularSummaryResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(circularSummary[23]));
        circularSummaryResponseDto.setCircularAttachments(getAttachments(ComplisutraUtil.optInt.apply(circularSummary[0]), ReferenceType.Circular.toString()));

        for (int i = circularDetails.size()>1?1:0 ; i < circularDetails.size(); i++) {
            Object[] productDetails = circularDetails.get(i);
            String productId = (String) productDetails[20];
            if (productId != null) {
                String[] productIds = productId.split(",");
                for (String product : productIds) {
                    circularSummaryResponseDto.getProducts().add(Integer.parseInt(product.trim()));
                }
            }
        }
        return circularSummaryResponseDto;
    }

    private List<RegulationResponse> populateRegulationList(List<Object[]> circularDetails) {

        return circularDetails.stream().map(regulation -> {
            RegulationResponse regulationResponse = new RegulationResponse();
            regulationResponse.setRegulationID(ComplisutraUtil.optInt.apply(regulation[16]));
            regulationResponse.setRegulationDescription(ComplisutraUtil.optString.apply(regulation[17]));
//            regulationResponse.setAttachmentPath(getAttachments(regulationResponse.getRegulationID(), ReferenceType.Regulation.toString()));
            List<Object[]> riskDetails  = circularRepository.getCircularRiskDetails(ComplisutraUtil.optInt.apply(regulation[0]),ComplisutraUtil.optInt.apply(regulation[16]));

            regulationResponse.setRisks(getRiskDetails(riskDetails));
            return regulationResponse;
        }).collect(Collectors.toList());
    }

    private List<RiskResponseDto> getRiskDetails(List<Object[]> riskControlDetails) {
        List<RiskResponseDto> riskResponseDtos =  riskControlDetails.stream()
                .map(risks -> {
                    RiskResponseDto riskResponseDto = new RiskResponseDto();
                    riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(risks[0]));
                    riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(risks[1]));
                    riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(risks[2]));
                    riskResponseDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(risks[3]));
                    riskResponseDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(risks[4]));
                    riskResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(risks[5]));
                    riskResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(risks[6]));
                    riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(risks[7]));
                    riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(risks[8]));
                    riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(risks[9]));
                    riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(risks[10]));
                    riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(risks[11]));
//                    riskResponseDto.setRiskWeightage(ComplisutraUtil.optString.apply(risks[20]));
//                    riskResponseDto.setInternalActivityMapping(ComplisutraUtil.optString.apply(risks[12]));
                    riskResponseDto.setRiskProbability(ComplisutraUtil.optString.apply(risks[12]));
                    riskResponseDto.setRiskSeverity(ComplisutraUtil.optString.apply(risks[13]));
//                    riskResponseDto.setInherentRiskRating(ComplisutraUtil.optString.apply(risks[15]));
//                    riskResponseDto.setResidualRiskRating(ComplisutraUtil.optString.apply(risks[16]));
//                    riskResponseDto.setResidualRiskCategory(ComplisutraUtil.optString.apply(risks[17]));
//                    riskResponseDto.setFinancialReportingAssertions(ComplisutraUtil.optString.apply(risks[18]));
                    riskResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(risks[14]));

                    List<Object[]> controlDetails = circularRepository.getCircularControlDetails(ComplisutraUtil.optInt.apply(risks[14]));
                    riskResponseDto.setControls(getControlDetails(controlDetails));

                    return riskResponseDto;
                }).collect(Collectors.toList());

        List<RiskResponseDto> response = new ArrayList<>();
        Map<Integer, List<RiskResponseDto>> map =  riskResponseDtos.stream().collect(Collectors.groupingBy(RiskResponseDto::getRiskID));
        map.forEach((k, v) ->{
            response.add(v.get(0));
        });
        return response;
    }

    private List<ControlResponseDto> getControlDetails(List<Object[]> riskControlDetails) {
        List<ControlResponseDto> controlResponseDtos =  riskControlDetails.stream()
                .map(controls -> {
                    ControlResponseDto controlResponseDto = new ControlResponseDto();
                    controlResponseDto.setControlID(ComplisutraUtil.optInt.apply(controls[0]));
                    controlResponseDto.setControlDescription(ComplisutraUtil.optString.apply(controls[1]));
                    controlResponseDto.setControlOwner(ComplisutraUtil.optString.apply(controls[2]));
                    controlResponseDto.setControlFrequency(ComplisutraUtil.optString.apply(controls[3]));
                    controlResponseDto.setLevelOfReview(ComplisutraUtil.optString.apply(controls[4]));
                    controlResponseDto.setLevelOfAutomation(ComplisutraUtil.optString.apply(controls[5]));
                    controlResponseDto.setLevelOfDetection(ComplisutraUtil.optString.apply(controls[6]));
                    controlResponseDto.setCosoComponent(ComplisutraUtil.optString.apply(controls[7]));
                    controlResponseDto.setControlNumber(ComplisutraUtil.optString.apply(controls[8]));
                    controlResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(controls[9]));
                    return controlResponseDto;
                }).collect(Collectors.toList());

        Map<Integer, List<ControlResponseDto>> map =  controlResponseDtos.stream().collect(Collectors.groupingBy(ControlResponseDto::getControlID));
        List<ControlResponseDto> response = new ArrayList<>();

        map.forEach(
                (k, v) -> {
                    ControlResponseDto controlResponseDto = v.get(0);
                    if (controlResponseDto.getControlID() > 0) {
                        response.add(controlResponseDto);
                    }
                });
        return response;
    }

    private List<AttachmentResponse> getAttachments(int id, String referenceType) {
        List<Attachment> subProcessAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(id, referenceType, true);
        List<AttachmentResponse> attachmentResponses = subProcessAttachments.stream()
                .map(attachment -> {
                    AttachmentResponse response = new AttachmentResponse();
//                    response.setAttachmentName(attachment.getAttachmentName());
                    response.setAttachmentPath(attachment.getAttachmentPath());
                    return response;
                })
                .collect(Collectors.toList());
        return attachmentResponses;
    }

    private void saveRegulationAndAttachment(CircularDto circularDto, int circularID) throws ComplisutraException {
        for (RegulationDto regulationDto : circularDto.getRegulations()) {
            Regulation regulation = new Regulation();
            regulation.setRegulationDescription(regulationDto.getRegulationDescription());
            regulation.setCircularID(circularID);
            regulation.setActive(Boolean.TRUE);
            regulationRepository.save(regulation);
//            saveCircularAttachment(regulationDto.getAttachmentPath(), regulation.getRegulationID(), ReferenceType.Regulation);
            if(regulationDto.getRegulationID()>0) {
                List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByCircularIDAndRegulationID(circularID, regulationDto.getRegulationID());
                if (riskMappings != null && riskMappings.size() > 0) {
                    riskMappings.forEach(existingRisk -> {
                        existingRisk.setRegulationID(regulation.getRegulationID());
                        riskMappingRepository.save(existingRisk);
                    });
                }
            }
        }
    }

}
