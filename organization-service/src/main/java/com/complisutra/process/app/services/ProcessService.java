package com.complisutra.process.app.services;

import static com.complisutra.common.constants.TokenConstant.*;

import com.complisutra.circular.app.domain.repository.ICircularRepository;
import com.complisutra.circular.app.service.model.CircularResponseDto;
import com.complisutra.common.fileUpload.service.FileUploadService;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.control.app.domain.entity.RiskControlMapping;
import com.complisutra.control.app.domain.repository.ControlRepository;
import com.complisutra.control.app.domain.repository.RiskControlMappingRepository;
import com.complisutra.risk.app.domain.entity.RiskMapping;
import com.complisutra.risk.app.domain.repository.RiskMappingRepository;
import com.complisutra.risk.app.domain.repository.RiskRepository;
import com.complisutra.risk.app.service.model.RiskResponseDto;
import com.complisutra.control.app.service.model.ControlResponseDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.process.app.domain.entity.*;
import com.complisutra.process.app.domain.entity.Process;
import com.complisutra.process.app.domain.repository.*;
import com.complisutra.process.app.services.model.ReferenceType;
import com.complisutra.process.app.services.model.StatusType;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import com.complisutra.process.app.services.model.requestDto.ProcessDtoVersionAndStatus;
import com.complisutra.process.app.services.model.requestDto.ProcessVersionDto;
import com.complisutra.process.app.services.model.requestDto.SubProcessDto;
import java.util.*;
import java.util.stream.Collectors;

import com.complisutra.process.app.services.model.responseDto.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProcessService extends AbstractApplicationService implements IProcessService {
    @Autowired
    ProcessRepository processRepository;

    @Autowired
    ControlRepository controlRepository;

    @Autowired
    private RiskMappingRepository riskMappingRepository;
    @Autowired
    private RiskControlMappingRepository riskControlMappingRepository;
    @Autowired
    private RiskRepository riskRepository;

    @Autowired
    private ICircularRepository circularRepository;
    @Autowired
    AttachmentRepository attachmentRepository;

    @Autowired
    FileUploadService fileUploadService;

    @Autowired
    private ConfigurationRepository configurationRepository;

    @Autowired
    private ProcessProductRepository processProductRepository;
    @Autowired
    private SubProcessRepository subProcessRepository;

    @Autowired
    private TokenService tokenService;

    @CacheEvict(value = {"process", "findAllProcess"}, allEntries = true)
    @Override
    public ProcessDto createProcess(ProcessDto processDto) throws ComplisutraException {
        Optional<Process> existingProcess = processRepository.findByProcessNameAndIsActiveAndOrganisationID(processDto.getProcessName(),true, processDto.getOrganisationID());
        if (existingProcess.isPresent()) {
            throw new ComplisutraException("Process already registered with given name: " + processDto.getProcessName());
        }
        Process process = new Process();

        // convert DTO to entity object
        ClazzAssembler.dtoToEntityMapping(processDto, process);
        String serialNo = tokenService.generateToken(PROCESS,processDto.getOrganisationID()).getToken();
        process.setProcessSerialNo(serialNo);
        process.setActive(Boolean.TRUE);

        // save process
        processRepository.save(process);

        // get process id
        int id = process.getProcessID();

        if(processDto.getCircularID()>0){
            processDto.setCircularID(process.getCircularID());
        }

        // save product process mapping
        saveProcessProductMapping(processDto, id);

        // save process attachments
        saveAttachment(processDto.getAttachmentPath(), id, ReferenceType.Process);

        // save sub process and attachments
        if(!processDto.getSubProcessList().isEmpty() && processDto.getSubProcessList().size() > 0) {
            saveSubProcessAndAttachmentAndRisks(processDto, id);
        }
        // converting object from
        ClazzAssembler.persistenceObjToDto(process,processDto);
//        if (StringUtils.equalsIgnoreCase(process.getStatus(),StatusType.SUBMITTED.toString())){
//            //notification to process_validator
//            String [] role ={"PROCESS_VALIDATOR"};
//            sendNotificationToUser(role, PROCESS_VALIDATOR);
//        }
        return processDto;
    }

    private void saveProcessProductMapping(ProcessDto processDto, int id) {
        if(processDto.getProducts().size() > 0){
            for (int productId : processDto.getProducts()) {
                if (productId > 0) {
                    ProcessProductMapping processProductMapping = new ProcessProductMapping();
                    processProductMapping.setProductID(productId);
                    processProductMapping.setProcessID(id);
                    processProductRepository.save(processProductMapping);
                }
            }
        }
    }

    @CacheEvict(value = {"process", "findAllProcess"}, allEntries = true)
    @Override
    public ProcessDto updateProcess(ProcessDto processDto) throws ComplisutraException {

        Process process = null;

        if (processDto.getProcessID() > 0) {
            process = processRepository.findById(processDto.getProcessID()).orElseThrow(
                    () -> new ResourceNotFoundException("Process", "process ID", processDto.getProcessID() + "")
            );
        }
        inactiveSubProcess(processDto, process);

        processProductRepository.deleteProductByProcessID(processDto.getProcessID());

        ClazzAssembler.dtoToEntityMapping(processDto, process);

        // update process
        Process updatedProcess= processRepository.save(process);

        // remove old attachment and insert new attachments
        if (processDto.getAttachmentPath() != null && processDto.getAttachmentPath().size()>0) {
                List<Attachment> attachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(process.getProcessID(), ReferenceType.Process.toString(),true);
                attachments =attachments.stream().map(attachment -> {
                    attachment.setActive(Boolean.FALSE);
                    return attachment;
                }).collect(Collectors.toList());
            attachmentRepository.saveAll(attachments);
            for (String attachmentPath :processDto.getAttachmentPath()){
                fileUploadService.saveAttachment(updatedProcess.getProcessID(), ReferenceType.Process.toString(),attachmentPath);
            }
        }

        if(processDto.getProducts().size() > 0) {
            saveProcessProductMapping(processDto, processDto.getProcessID());
        }

        if(!processDto.getSubProcessList().isEmpty() && processDto.getSubProcessList().size()>0){
            for (SubProcessDto subprocessDTO : processDto.getSubProcessList()) {
                List<RiskMapping> riskList = riskMappingRepository.getRiskMappingByProcessIDAndSubProcessID(process.getProcessID(), subprocessDTO.getSubProcessID());
                if (subprocessDTO.getSubProcessID() > 0) {
                    cloneAndInActiveRisksAndControls(riskList, processDto.getProcessID(), subprocessDTO.getSubProcessID());
                }
            }
            saveSubProcessAndAttachmentAndRisks(processDto, updatedProcess.getProcessID());
        }
        // save sub process and attachments

        ClazzAssembler.persistenceObjToDto(updatedProcess,processDto);

//        if (StringUtils.equalsIgnoreCase(process.getStatus(),StatusType.SUBMITTED.toString())){
//            String [] role ={"PROCESS_VALIDATOR"};
//            sendNotificationToUser(role, PROCESS_VALIDATOR);
//        }
        return processDto;
    }


    private void cloneAndInActiveRisksAndControls(List<RiskMapping> riskMappings,Integer processId,Integer subProcessID) {
            if (riskMappings != null && !riskMappings.isEmpty()) {
                for (RiskMapping existingRisk : riskMappings) {
                    RiskMapping riskMapping = setAndSaveRiskMapping(processId,subProcessID,existingRisk);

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

    private void inactiveSubProcess(ProcessDto processDto, Process process) {

        // load existing sub process
        List<SubProcess> subprocesses = subProcessRepository.findByProcessID(process.getProcessID());

        // inactive attachment when process is submitted and attachment is deleted when process in draft
        if (processDto.getSubProcessList() != null && !processDto.getSubProcessList().isEmpty()) {
            for (SubProcess subProcess : subprocesses) {
                if (StringUtils.equals(processDto.getStatus(),StatusType.DRAFT.toString())) {
                    subProcessRepository.delete(subProcess);
                    List<Attachment> attachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(subProcess.getSubProcessID(), ReferenceType.SubProcess.toString(), true);
                    for (Attachment attachmentPath : attachments) {
                        attachmentRepository.delete(attachmentPath);
                    }
                    processDto.setStatus(String.valueOf(StatusType.DRAFT));
                } else if(StringUtils.equals(processDto.getStatus(),StatusType.SUBMITTED.toString())) {
                    subProcess.setActive(Boolean.FALSE);
                    List<Attachment> attachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(subProcess.getSubProcessID(), ReferenceType.SubProcess.toString(), true);
                    for (Attachment attachmentPath : attachments) {
                        attachmentPath.setActive(false);
                        attachmentRepository.save(attachmentPath);
                    }

                    processDto.setStatus(String.valueOf(StatusType.SUBMITTED));
                    subProcessRepository.save(subProcess);
                }
            }
        }
    }

//    @Cacheable(value="process", key = "#processID")
    @Override
    public ProcessDtoVersionAndStatus findProcessByID(int processID) throws ComplisutraException {

        // TODO : optimise this method, it should get from join call

        // fetch existing process
        Process process = processRepository.findById(processID).orElseThrow(
                () -> new ResourceNotFoundException("Process", "processID", processID+"")
        );

        List<ProcessVersionDto> processVersions = new ArrayList<>();

        // fetch sub process of process
        List<SubProcess> subprocessList = subProcessRepository.findByProcessIDAndIsActive(processID,true);

        List<ProcessProductMapping> processProducts = processProductRepository.findByProcessID(processID);

        List<Integer> productIds = processProducts.stream().map(ProcessProductMapping::getProductID).collect(Collectors.toList());

        List<SubProcessDto> subprocessDTOList = subprocessList.stream().map(subProcess -> {
            SubProcessDto subProcessDto= new SubProcessDto();
            ClazzAssembler.entityToDtoMapping(subProcess,subProcessDto);
            List<Attachment> subProcessAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(subProcess.getSubProcessID(),ReferenceType.SubProcess.toString(),true);
            List<String> subProcessAttachmentPaths = subProcessAttachments.stream()
                    .map(Attachment::getAttachmentPath)
                    .collect(Collectors.toList());
            subProcessDto.setAttachmentPath(subProcessAttachmentPaths);
                    return subProcessDto;
                }).collect(Collectors.toList());

        List<Attachment> processAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(processID,ReferenceType.Process.toString(),true);
        List<String> processAttachmentPaths = processAttachments.stream()
                .map(Attachment::getAttachmentPath)
                .collect(Collectors.toList());

        ProcessDtoVersionAndStatus processDto= new ProcessDtoVersionAndStatus();
        processDto.setSubProcessList(subprocessDTOList);
        processDto.setAttachmentPath(processAttachmentPaths);
        processDto.setProducts(productIds);

        if (process.getParentProcessID() > 0) {
            processVersionRecursion(process.getParentProcessID(), processVersions);
        }
        processDto.setProcessVersionList(processVersions);

        return ClazzAssembler.entityToDtoMapping(process, processDto);
    }


    private void processVersionRecursion(int processID, List<ProcessVersionDto> processVersions) {
        Process parentProcess = processRepository.findById(processID)
                .orElseThrow(() -> new ResourceNotFoundException("Process", "processID", processID+""));

        // Converting the  process to ProcessDto
        ProcessVersionDto parentProcessDto = new ProcessVersionDto();
        ClazzAssembler.entityToDtoMapping(parentProcess, parentProcessDto);
        parentProcessDto.setProcessVersion(parentProcess.getProcessSerialNo());
        // Adding process version
        processVersions.add(parentProcessDto);

        //calling the method with the parent process's parentID
        if (parentProcess.getParentProcessID() > 0) {
            processVersionRecursion(parentProcess.getParentProcessID(), processVersions);
        }
    }



    public ProcessStatusResponse findAllProcess(Integer pageNo, Integer pageSize, String[] status,String processSerialNo,String processName,String productName,String organisationName,Integer organisationID) throws ComplisutraException {

        // create pagination object
        Pageable pageable = null;
        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }

        // create response object
        ProcessStatusResponse processStatusResponse = new ProcessStatusResponse();

        // fetch data by status wise
        for(String s : status){

            Page<Object[]> processList = processRepository.findByProcessNameAndStatusAndProductName(new String[]{s}, processSerialNo, processName,productName,organisationName, organisationID,pageable);

            // construct object
            List<ProcessResponseDto> processResponseDtos = getProcessResponseDtos(processList);

            // set object based on status
            if(StringUtils.equals(s, StatusType.DRAFT.toString())){
                processStatusResponse.setDraftProcesses(getPaginationObject(processList, processResponseDtos));
            }else if(StringUtils.equals(s, StatusType.SUBMITTED.toString())){
                processStatusResponse.setSubmittedProcesses(getPaginationObject(processList, processResponseDtos));
            }else if(StringUtils.equals(s, StatusType.APPROVED.toString())){
                processStatusResponse.setApprovedProcesses(getPaginationObject(processList, processResponseDtos));
            }
        }

        return processStatusResponse;
    }

    private PaginationResponse getPaginationObject(Page<Object[]> processList, List<ProcessResponseDto> processResponseDtos) {
        PaginationResponse<List<ProcessResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(processList.getNumber());
        paginationResponse.setPageSize(processList.getSize());
        paginationResponse.setTotalPages(processList.getTotalPages());
        paginationResponse.setTotalRecords(processList.getTotalElements());
        paginationResponse.setData(processResponseDtos);
        return paginationResponse;
    }

    private List<ProcessResponseDto> getProcessResponseDtos(Page<Object[]> processList) {
        List<ProcessResponseDto> processResponseDtos =  processList.stream().map(processArr -> {
            ProcessResponseDto processDto = new ProcessResponseDto();
            processDto.setProcessID(ComplisutraUtil.optInt.apply(processArr[0]));
            processDto.setProcessSerialNo(ComplisutraUtil.optString.apply(processArr[1]));
            processDto.setParentProcessID(ComplisutraUtil.optInt.apply(processArr[2]));
            processDto.setProcessName(ComplisutraUtil.optString.apply(processArr[3]));
            processDto.setDepartmentID(ComplisutraUtil.optInt.apply(processArr[4]));
            processDto.setLevel1_basel_business_line(ComplisutraUtil.optString.apply(processArr[6]));
            processDto.setLevel2_basel_business_line(ComplisutraUtil.optString.apply(processArr[7]));
            processDto.setProcess_owner(ComplisutraUtil.optString.apply(processArr[8]));
            processDto.setStatus(ComplisutraUtil.optString.apply(processArr[9]));
            processDto.setDeltaNotes(ComplisutraUtil.optString.apply(processArr[10]));
            processDto.setApproverNotes(ComplisutraUtil.optString.apply(processArr[11]));
            processDto.setCreatedAt(ComplisutraUtil.convertDate.apply(processArr[12]));
            processDto.setCreatedBy(ComplisutraUtil.optString.apply(processArr[13]));
            processDto.setUpdatedBy(ComplisutraUtil.optString.apply(processArr[14]));
            processDto.setUpdatedAt(ComplisutraUtil.convertDate.apply(processArr[15]));
            processDto.setProductName(ComplisutraUtil.optString.apply(processArr[16]));
            processDto.setOrganisationName(ComplisutraUtil.optString.apply(processArr[17]));
            processDto.setCircularName(ComplisutraUtil.optString.apply(processArr[18]));
            processDto.setOrganisationID(ComplisutraUtil.optInt.apply(processArr[19]));
            processDto.setDepartmentName(ComplisutraUtil.optString.apply(processArr[20]));
            return processDto;
        }).collect(Collectors.toList());
        return processResponseDtos;
    }

    @Override
    public ProcessStatusResponse findValidatorProcess(Integer pageNo, Integer pageSize, String[] statusArr, String processSerialNo,String processName,String productName,String organisationName,Integer organisationID) throws ComplisutraException {
        String[] newArr = new String[statusArr.length];
        int i = 0;
        for(String status : statusArr){
            if(StringUtils.equals(status, StatusType.DRAFT.toString())){
                status = StatusType.SUBMITTED.toString();
            }
            newArr[i++] = status;
        }
        return findAllProcess(pageNo, pageSize, newArr, processSerialNo, processName, productName, organisationName,organisationID);

    }


   // @CacheEvict(value = {"process","findAllProcess"}, allEntries = true)
    @Override
    public boolean inActiveProcess(int processID) throws ComplisutraException {
        Process process = processRepository.findById(processID).orElseThrow(
                () -> new ResourceNotFoundException("Process ", "ProcessID", processID + "")
        );

        List<SubProcess> subprocesses = subProcessRepository.findByProcessID(processID);
        List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByProcessIDAndSubProcessID(processID,null);
        if (riskMappings!=null && riskMappings.size()>0){
            throw new ComplisutraException("First deactivate risk for "+process.getProcessName()
            );
        }
        if (subprocesses != null && !subprocesses.isEmpty()) {
            for (SubProcess subprocess : subprocesses) {
                subprocess.setActive(Boolean.FALSE);
                subProcessRepository.save(subprocess);
            }
        }
        process.setActive(Boolean.FALSE);
        processRepository.save(process);

        return true;
    }




    @Override
    public ProcessDto validateProcess(ProcessDto processDto) throws ComplisutraException {

        Process process = processRepository.findById(processDto.getProcessID()).orElseThrow(
                () -> new ResourceNotFoundException("Process ", "ProcessID", processDto.getProcessID() + "")
        );

        ClazzAssembler.dtoToEntityMapping(processDto,process);
        process.setApproverNotes(processDto.getApproverNotes());
        processRepository.save(process);

        if (StringUtils.equalsIgnoreCase(processDto.getStatus(),StatusType.REJECTED.toString())) {
            processDto.setStatus(StatusType.DRAFT.toString());
            ClazzAssembler.dtoToEntityMapping(processDto,process);
            processRepository.save(process);
        }
        if (process.getParentProcessID() > 0 && StringUtils.equalsIgnoreCase(process.getStatus(),StatusType.APPROVED.toString())) {
            Optional<Process> optionalProcess1 = processRepository.findById(process.getParentProcessID());
            optionalProcess1.ifPresent(processes -> {
                processes.setStatus(StatusType.RETIRE.toString());
                processRepository.save(processes);
            });
        }
        ClazzAssembler.entityToDtoMapping(process,processDto);
//        if (StringUtils.equalsIgnoreCase(process.getStatus(),StatusType.DRAFT.toString())){
//            //notification to process_validator
//            String [] role ={"PROCESS_CREATOR"};
//            sendNotificationToUser(role, PROCESS_CREATOR);
//        }
        return processDto;
    }

    @Override
    public ProcessDto modifyProcess(ProcessDto processDto) throws ComplisutraException {
        Process existingProcess = processRepository.findById(processDto.getProcessID()).orElseThrow(
                () -> new ResourceNotFoundException("Process ", "ProcessID", processDto.getProcessID() + "")
        );
        Process clonedProcess =null;
        try {
             clonedProcess = (Process) existingProcess.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }

        String serialNos= tokenService.processSerialNo(clonedProcess.getProcessSerialNo());
        clonedProcess.setStatus(StatusType.DRAFT.toString());
        clonedProcess.setProcessID(0);
        clonedProcess.setParentProcessID(existingProcess.getProcessID());
        clonedProcess.setDeltaNotes(processDto.getApproverNotes());
        clonedProcess.setApproverNotes(null);
        clonedProcess.setProcessSerialNo(serialNos);
        ProcessDto processDto1= new ProcessDto();
        processRepository.save(clonedProcess);
        Integer clonedProcessID= clonedProcess.getProcessID();
        saveAttachment(processDto.getAttachmentPath(),clonedProcessID , ReferenceType.Process);

        if(processDto.getProducts().size() > 0) {
            saveProcessProductMapping(processDto, clonedProcessID);
        }

        //cloned subprocess
        if (processDto.getSubProcessList() != null && !processDto.getSubProcessList().isEmpty()) {
            for (SubProcessDto subprocessDTO : processDto.getSubProcessList()) {
                SubProcess subprocess = new SubProcess();
                subprocess.setSubProcessName(subprocessDTO.getSubProcessName());
                subprocess.setProcessID(clonedProcessID);
                subprocess.setSubProcessOwner(subprocessDTO.getSubProcessOwner());
                subprocess.setActive(Boolean.TRUE);
                subProcessRepository.save(subprocess);

                saveAttachment(subprocessDTO.getAttachmentPath(), subprocess.getSubProcessID(), ReferenceType.SubProcess);

                //cloned risk mapping for particular subprocess
                List<RiskMapping> riskList = riskMappingRepository.getRiskMappingByProcessIDAndSubProcessID(existingProcess.getProcessID(), subprocessDTO.getSubProcessID());
                saveRiskMappings(riskList, clonedProcessID, subprocess);
            }
        }
        //cloned risk mapping for process
        List<RiskMapping> riskList = riskMappingRepository.getRiskMappingByProcessIDAndSubProcessID(existingProcess.getProcessID(),0);
        if(riskList != null && riskList.size()>0) {
            for (RiskMapping existingRisk : riskList) {
                RiskMapping riskMapping = setAndSaveRiskMapping(clonedProcessID,0,existingRisk);
                saveRiskControlMapping(existingRisk, riskMapping);
            }
        }
        //setting subprocess list to
        List<SubProcess> subprocessList1 = subProcessRepository.findByProcessIDAndIsActive(clonedProcess.getProcessID(),true);
        List<SubProcessDto> subprocessDtoList1 = subprocessList1.stream()
                .map(subProcess -> ClazzAssembler.entityToDtoMapping(subProcess, new SubProcessDto()))
                .collect(Collectors.toList());

        ClazzAssembler.entityToDtoMapping(clonedProcess, processDto1);
        processDto1.setSubProcessList(subprocessDtoList1);
        return processDto1;
    }

    private void saveRiskMappings(List<RiskMapping> riskList, Integer clonedProcessID, SubProcess subprocess){
        for (RiskMapping existingRisk : riskList) {
            Integer subProcessID=subprocess.getSubProcessID();
            RiskMapping riskMapping = setAndSaveRiskMapping(clonedProcessID, subProcessID, existingRisk);
            saveRiskControlMapping(existingRisk, riskMapping);
        }
    }

    private RiskMapping setAndSaveRiskMapping(Integer clonedProcessID, Integer subProcessID, RiskMapping existingRisk){
        RiskMapping riskMapping = new RiskMapping();
        riskMapping.setRiskID(existingRisk.getRiskID());
        riskMapping.setProcessID(clonedProcessID);
        riskMapping.setSubProcessID(subProcessID);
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

    private void saveAttachment(List<String> attachments, int clonedProcess, ReferenceType process) throws ComplisutraException {
        if (attachments != null && attachments.size() > 0) {
            for (String attachmentPath : attachments) {
                fileUploadService.saveAttachment(clonedProcess, process.toString(), attachmentPath);
            }
        }
    }


    @Override
    public List<ConfigurationResponseDto> getConfigurableMaster(int parentID, String key,int organisationID) {
        if (parentID > 0) {
            List<ConfigurableMaster> childLevels = configurationRepository.findByParentConfigurableID(parentID);
            return childLevels.stream().map(configuration -> ClazzAssembler.entityToDtoMapping(configuration, new ConfigurationResponseDto())).collect(Collectors.toList());
        }else if (StringUtils.isNotBlank(key)){
            List<ConfigurableMaster> configurationKey = configurationRepository.findByConfigurableKeyAndOrganisationID(key,organisationID);
            return configurationKey.stream().map(configuration -> ClazzAssembler.entityToDtoMapping(configuration, new ConfigurationResponseDto())).collect(Collectors.toList());
        }
        return null;
    }

    @Override
    public List<ProcessStatusCountResponseDto> getStatusCount() throws ComplisutraException {
        List<Object[]> userStautusList = processRepository.getProcessStatusCount();
        List<ProcessStatusCountResponseDto> userStatusList = new ArrayList<>();

        Map<StatusType, Long> statusMap = new EnumMap<>(StatusType.class);
        for (Object[] process : userStautusList) {
            String status = (String) process[0];
            Long count = (Long) process[1];
            StatusType statusType = StatusType.valueOf(status);
            statusMap.put(statusType, count);
        }
        for (StatusType status : StatusType.values()) {
            Long count = statusMap.getOrDefault(status, 0L);
            ProcessStatusCountResponseDto processStatusCountResponseDto = new ProcessStatusCountResponseDto();
            processStatusCountResponseDto.setStatus(status.toString());
            processStatusCountResponseDto.setCount(count);
            userStatusList.add(processStatusCountResponseDto);
        }
        return userStatusList;
    }

    @Override
    public List<SubProcessDto> getSubProcess(Integer processID) throws ComplisutraException {
        List<SubProcess> subProcessList = subProcessRepository.findByProcessIDAndIsActive(processID,Boolean.TRUE);
        return subProcessList.stream().map(subProcess -> ClazzAssembler.entityToDtoMapping(subProcess,new SubProcessDto())).collect(Collectors.toList());
    }

    @Override
    public ProcessNamesResponseDto getProcess(Integer processID) throws ComplisutraException {
        List<Object[]> processes = processRepository.getProcess(processID);

        ProcessNamesResponseDto processResponseDto = new ProcessNamesResponseDto();
        List<SubProcessDto> subProcessList = new ArrayList<>();

        for (Object[] processArr : processes) {
            processResponseDto.setProcessID(ComplisutraUtil.optInt.apply(processArr[0]));
            processResponseDto.setProcessName(ComplisutraUtil.optString.apply(processArr[1]));
            SubProcessDto subProcessDto = new SubProcessDto();
            subProcessDto.setSubProcessID(ComplisutraUtil.optInt.apply(processArr[2]));
            subProcessDto.setSubProcessName(ComplisutraUtil.optString.apply(processArr[3]));
            subProcessList.add(subProcessDto);
        }
        processResponseDto.setSubProcessList(subProcessList);

        return processResponseDto;
    }

    @Override
    public List<CircularResponseDto> fetchCircular(Integer departmentID) throws ComplisutraException {
            List<Object[]> circulars = circularRepository.findByDepartmentID(departmentID);
//            return circulars.stream().map(circular -> ClazzAssembler.entityToDtoMapping(circular,new CircularDto())).collect(Collectors.toList());
            return circulars.stream().map(circular->
            {
                CircularResponseDto circularResponseDto = new CircularResponseDto();
                circularResponseDto.setCircularID(ComplisutraUtil.optInt.apply(circular[0]));
                circularResponseDto.setCircularNo(ComplisutraUtil.optString.apply(circular[1]));
                circularResponseDto.setCircularName(ComplisutraUtil.optString.apply(circular[2]));
                circularResponseDto.setGroupCircularID(ComplisutraUtil.optInt.apply(circular[3]));
                return circularResponseDto;
            }).collect(Collectors.toList());
    }

    @Override
    public ProcessSummaryResponseDto getProcessSummary(Integer processID) throws ComplisutraException {

        // get process sub process details
        List<Object[]> processDetails = processRepository.getProcessSummary(processID);

        // populate process details in response object
        ProcessSummaryResponseDto processSummaryResponse = getProcessSummaryResponse(processDetails);

        List<Object[]> riskDetail  = processRepository.getRiskDetails(processID,0);

        List<SubProcessResponse> subProcessResponseList = populateSubProcessList(processDetails);
        if(subProcessResponseList.get(0).getSubProcessID()>0) {
            processSummaryResponse.setSubProcessList(subProcessResponseList);
            processSummaryResponse.setRisks(getRiskDetails(riskDetail));
        }else {
            processSummaryResponse.setRisks(getRiskDetails(riskDetail));
        }
        return processSummaryResponse;
    }

    private List<RiskResponseDto> getRiskDetails(List<Object[]> riskControlDetails) {
        List<RiskResponseDto> riskResponseDtos =  riskControlDetails.stream()
                .map(risks -> {
                    RiskResponseDto riskResponseDto = new RiskResponseDto();
                    riskResponseDto.setRiskID(ComplisutraUtil.optInt.apply(risks[0]));
                    riskResponseDto.setProcessID(ComplisutraUtil.optInt.apply(risks[1]));
                    riskResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(risks[2]));
                    riskResponseDto.setLevel1BaselBusinessLine(ComplisutraUtil.optString.apply(risks[3]));
                    riskResponseDto.setLevel2BaselBusinessLine(ComplisutraUtil.optString.apply(risks[4]));
                    riskResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(risks[5]));
                    riskResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(risks[6]));
                    riskResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(risks[7]));
                    riskResponseDto.setRiskCategory(ComplisutraUtil.optString.apply(risks[8]));
                    riskResponseDto.setRiskOwner(ComplisutraUtil.optString.apply(risks[9]));
                    riskResponseDto.setFrequency(ComplisutraUtil.optString.apply(risks[10]));
                    riskResponseDto.setRiskNumber(ComplisutraUtil.optString.apply(risks[11]));
//                    riskResponseDto.setInternalActivityMapping(ComplisutraUtil.optString.apply(risks[12]));
                    riskResponseDto.setRiskProbability(ComplisutraUtil.optString.apply(risks[12]));
                    riskResponseDto.setRiskSeverity(ComplisutraUtil.optString.apply(risks[13]));
                    riskResponseDto.setCircularID(ComplisutraUtil.optInt.apply(risks[14]));
                    riskResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(risks[15]));
                    List<Object[]> controlDetails = processRepository.getControlDetails(ComplisutraUtil.optInt.apply(risks[16]));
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


    private List<SubProcessResponse> populateSubProcessList(List<Object[]> processDetails) {

        return processDetails.stream().map(subProcess -> {
            SubProcessResponse subProcessResponse = new SubProcessResponse();
            subProcessResponse.setSubProcessID(ComplisutraUtil.optInt.apply(subProcess[16]));
            subProcessResponse.setSubProcessName(ComplisutraUtil.optString.apply(subProcess[17]));
            subProcessResponse.setSubProcessOwner(ComplisutraUtil.optString.apply(subProcess[18]));
            subProcessResponse.setAttachmentPath(getAttachments(subProcessResponse.getSubProcessID(), ReferenceType.SubProcess.toString()));
            List<Object[]> riskDetails  = processRepository.getRiskDetails(ComplisutraUtil.optInt.apply(subProcess[0]),ComplisutraUtil.optInt.apply(subProcess[16]));

            subProcessResponse.setRisks(getRiskDetails(riskDetails));
            return subProcessResponse;
        }).collect(Collectors.toList());
    }

    private List<AttachmentResponse> getAttachments(int id, String referenceType) {
        List<Attachment> subProcessAttachments = attachmentRepository.findByReferenceIDAndReferenceTypeAndIsActive(id, referenceType, true);
        List<AttachmentResponse> subProcessAttachmentPaths = subProcessAttachments.stream()
                .map(attachment -> {
                    AttachmentResponse response = new AttachmentResponse();
//                    response.setAttachmentName(attachment.getAttachmentName());
                    response.setAttachmentPath(attachment.getAttachmentPath());
                    return response;
                })
                .collect(Collectors.toList());
        return subProcessAttachmentPaths;
    }

    private ProcessSummaryResponseDto getProcessSummaryResponse(List<Object[]> processDetails) {
        ProcessSummaryResponseDto processSummaryResponseDto = new ProcessSummaryResponseDto();
        Object[] processSummary = processDetails.get(0);
        processSummaryResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(processSummary[19]));
        processSummaryResponseDto.setDepartmentID(ComplisutraUtil.optInt.apply(processSummary[4]));
        processSummaryResponseDto.setProcessID(ComplisutraUtil.optInt.apply(processSummary[0]));
        processSummaryResponseDto.setCircularID(ComplisutraUtil.optInt.apply(processSummary[5]));
        processSummaryResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(processSummary[20]));
        processSummaryResponseDto.setParentProcessID(ComplisutraUtil.optString.apply(processSummary[2]));
        processSummaryResponseDto.setProductName(ComplisutraUtil.optString.apply(processSummary[21]));
        processSummaryResponseDto.setProcessSerialNo(ComplisutraUtil.optString.apply(processSummary[1]));
        processSummaryResponseDto.setProcessName(ComplisutraUtil.optString.apply(processSummary[3]));
        processSummaryResponseDto.setProcess_owner(ComplisutraUtil.optString.apply(processSummary[7]));
        processSummaryResponseDto.setStatus(ComplisutraUtil.optString.apply(processSummary[6]));
        processSummaryResponseDto.setDeltaNotes(ComplisutraUtil.optString.apply(processSummary[8]));
        processSummaryResponseDto.setApproverNotes(ComplisutraUtil.optString.apply(processSummary[9]));
        processSummaryResponseDto.setCircularName(ComplisutraUtil.optString.apply(processSummary[22]));
        processSummaryResponseDto.setLevel1_basel_business_line(ComplisutraUtil.optString.apply(processSummary[10]));
        processSummaryResponseDto.setLevel2_basel_business_line(ComplisutraUtil.optString.apply(processSummary[11]));
        processSummaryResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(processSummary[24]));
        processSummaryResponseDto.setProcessAttachments(getAttachments(ComplisutraUtil.optInt.apply(processSummary[0]), ReferenceType.Process.toString()));

        for (int i = processDetails.size()>1?1:0 ; i < processDetails.size(); i++) {
            Object[] productDetails = processDetails.get(i);
            String productId = (String) productDetails[23];
            if (productId != null) {
                String[] productIds = productId.split(",");

                for (String product : productIds) {
                    processSummaryResponseDto.getProducts().add(Integer.parseInt(product.trim()));
                }
            }
        }
        return processSummaryResponseDto;
    }
    private void saveSubProcessAndAttachmentAndRisks(ProcessDto processDto, int processId) throws ComplisutraException {

//        Optional<SubProcess> existingsubProcess = subProcessRepository.findBySubProcessNameAndIsActive(processDto.getProcessName(),true);
//        if (existingsubProcess.isPresent()) {
//            throw new ComplisutraException("Sub Process already registered with given name: " + processDto.getProcessName());
//        }
        for (SubProcessDto subprocessDTO : processDto.getSubProcessList()) {
            SubProcess subprocess = new SubProcess();
            subprocess.setSubProcessName(subprocessDTO.getSubProcessName());
            subprocess.setProcessID(processId);
            subprocess.setSubProcessOwner(subprocessDTO.getSubProcessOwner());
            subprocess.setActive(Boolean.TRUE);
            subProcessRepository.save(subprocess);
            saveAttachment(subprocessDTO.getAttachmentPath(), subprocess.getSubProcessID(), ReferenceType.SubProcess);

            if(subprocessDTO.getSubProcessID()>0) {
                List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByProcessIDAndSubProcessID(processId, subprocessDTO.getSubProcessID());
                if (riskMappings != null && riskMappings.size() > 0) {
                    riskMappings.forEach(existingRisk -> {
                        existingRisk.setSubProcessID(subprocess.getSubProcessID());
                        riskMappingRepository.save(existingRisk);
                    });
                }
            }
        }
    }


    @Override
    public boolean inActiveSubProcess(int subProcessID) throws ComplisutraException {
        SubProcess subProcess = subProcessRepository.findById(subProcessID).orElseThrow(
                () -> new ResourceNotFoundException("subProcess ", "subProcessID", subProcessID + "")
        );
        List<RiskMapping> riskMappings = riskMappingRepository.getRiskMappingByProcessIDAndSubProcessID(subProcess.getProcessID(),subProcessID);
        if (riskMappings!=null && riskMappings.size()>0){
            throw new ComplisutraException("First deactivate risk for "+subProcess.getSubProcessName()
            );
        }
//        subProcess.setActive(Boolean.FALSE);
//        subProcessRepository.save(subProcess);
        return true;
    }
}
