package com.complisutra.incident.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.incident.app.domain.entity.Incident;
import com.complisutra.incident.app.domain.repository.IncidentRepository;
import com.complisutra.incident.app.service.model.IncidentDto;
import com.complisutra.incident.app.service.model.IncidentResponseDto;
import com.complisutra.incident.app.service.model.IncidentStatusResponse;
//import com.complisutra.krikci.app.service.model.KriResponseDto;
import com.complisutra.process.app.services.model.StatusType;
//import com.complisutra.user.app.domain.repository.UserProfileRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
//import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.EmailEvents.*;
import static com.complisutra.common.constants.TokenConstant.INCIDENT;


@Service
public class IncidentService extends AbstractApplicationService implements IIncidentService {
    @Autowired
    IncidentRepository incidentRepository;

    @Autowired
    private TokenService tokenService;

    private final String moduleName = "Incident";

    /**
     * @param incidentDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    public IncidentResponseDto createIncident(IncidentDto incidentDto) throws ComplisutraException {
        IncidentResponseDto incidentResponseDto = new IncidentResponseDto();
        Incident incident = new Incident();
        ClazzAssembler.dtoToEntityMapping(incidentDto, incident);
        String serialNo = tokenService.generateToken(INCIDENT,incidentDto.getOrganisationID()).getToken();
        incident.setIncidentSerialNo(serialNo);
        incident.setActive(Boolean.TRUE);

         // Set createdAt and createdBy
	    incident.setCreatedAt(LocalDateTime.now());
	    incident.setCreatedBy(SecurityContextHolder.getContext().getAuthentication().getName());
        incident.setUpdatedAt(incident.getCreatedAt());
        incident.setUpdatedBy(incident.getCreatedBy());


        incidentRepository.save(incident);
        ClazzAssembler.persistenceObjToDto(incident,incidentResponseDto);
        if (StringUtils.equalsIgnoreCase(incident.getStatus(),StatusType.CREATED.toString())){
            String [] role ={"INCIDENT_VALIDATOR"};
            System.out.println("status: " + incident);

            sendNotificationToAssesser(role,INCIDENT_VALIDATED,incident.getCreatedAt(),incident.getCreatedBy(),moduleName,incident.getOrganisationID());
//            sendNotificationToUser(role, INCIDENT_VALIDATOR);
        }
        return incidentResponseDto;
    }

    /**
     * @param incidentDto
     * @return
     * @throws ComplisutraException
     */
       @Override
    public IncidentResponseDto updateIncident(IncidentDto incidentDto) throws ComplisutraException {
        System.out.println("Entering updateIncident method with incidentDto: " + incidentDto);
        IncidentResponseDto incidentResponseDto = new IncidentResponseDto();
        Incident incident = null;

        if (incidentDto.getIncidentID() > 0) {
            System.out.println("Fetching incident with ID: " + incidentDto.getIncidentID());
            incident = incidentRepository.findById(incidentDto.getIncidentID()).orElseThrow(
                    () -> new ResourceNotFoundException("Incident", "Incident ID", incidentDto.getIncidentID() + "")
            );
        }
        
        String previousStatus = incidentDto.getStatus();
        System.out.println("Previous status: " + previousStatus);

        if (StringUtils.equals(incidentDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.VALIDATED.toString())
        ) {
            System.out.println("Changing status from REJECTED to CREATED");
            incidentDto.setStatus(StatusType.CREATED.toString());
        } else if (StringUtils.equals(incidentDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.APPROVED.toString())
        ) {
            System.out.println("Changing status from REJECTED to VALIDATED");
            incidentDto.setStatus(StatusType.VALIDATED.toString());
        } else {
            System.out.println("Setting incident status to: " + incidentDto.getStatus());
            incident.setStatus(incidentDto.getStatus());
        }

        System.out.println("Mapping DTO to entity and saving incident"+incident);
        ClazzAssembler.dtoToEntityMapping(incidentDto, incident);
        
     // Set createdAt and createdBy
        if (StringUtils.equalsIgnoreCase(incident.getStatus(),StatusType.CREATED.toString())){
        	 incident.setCreatedAt(LocalDateTime.now());
     	    incident.setCreatedBy(SecurityContextHolder.getContext().getAuthentication().getName());
            System.out.println("CREATED" + incident);

        }
	    incident.setUpdatedAt(LocalDateTime.now());
	    incident.setUpdatedBy(SecurityContextHolder.getContext().getAuthentication().getName());
        
        
        incidentRepository.save(incident);
        ClazzAssembler.persistenceObjToDto(incident, incidentResponseDto);

        if (StringUtils.equalsIgnoreCase(incident.getStatus(), StatusType.VALIDATED.toString())) {
            String[] role = {"INCIDENT_APPROVER"};
            System.out.println("Sending notification for APPROVED status" + incident);
            sendNotificationToCreator(role, INCIDENT_APPROVED, incident.getUpdatedAt(), incident.getUpdatedBy(), moduleName);
        } else if (StringUtils.equalsIgnoreCase(incident.getStatus(), StatusType.CREATED.toString())) {
            String[] role = {"INCIDENT_VALIDATOR"};
            System.out.println("Sending notification for VALIDATED status" + incident);
            sendNotificationToCreator(role, INCIDENT_VALIDATED, incident.getCreatedAt(), incident.getCreatedBy(), moduleName);
        }

        System.out.println("Exiting updateIncident method"+incident);
        return incidentResponseDto;
    }

    /**
     * @param incidentID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public IncidentResponseDto findIncidentById(int incidentID) throws ComplisutraException {
        List<Object[]> incidents = incidentRepository.findByIncidentId(incidentID);
        Object[] incident = incidents.get(0);
        IncidentResponseDto incidentResponseDto = new IncidentResponseDto();
        if (incidents.size()>0) {
            getIncidentDetails(incidentResponseDto, incident);
        }
        return incidentResponseDto;
    }

//    private void getIncidentList(IncidentResponseDto incidentResponseDto, Object[] incident) {
//        getIncidentDetails(incidentResponseDto, incident);
//        incidentResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(incident[37]));
//        incidentResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(incident[38]));
//        incidentResponseDto.setBranchName(ComplisutraUtil.optString.apply(incident[39]));
//        incidentResponseDto.setBranchID(ComplisutraUtil.optInt.apply(incident[40]));
//        incidentResponseDto.setProcessName(ComplisutraUtil.optString.apply(incident[41]));
//        incidentResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(incident[42]));
//        incidentResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(incident[43]));
//    }

    private static void getIncidentDetails(IncidentResponseDto incidentResponseDto, Object[] incident) {
        getIncident(incidentResponseDto, incident);
        incidentResponseDto.setLevel1_basel_business_line(ComplisutraUtil.optString.apply(incident[24]));
        incidentResponseDto.setLevel2_basel_business_line(ComplisutraUtil.optString.apply(incident[25]));
        incidentResponseDto.setLevel1EventCategory(ComplisutraUtil.optString.apply(incident[26]));
        incidentResponseDto.setLevel2EventCategory(ComplisutraUtil.optString.apply(incident[27]));
        incidentResponseDto.setDateOfReporting(ComplisutraUtil.optLocalDateTimeSec.apply(incident[28]));
        incidentResponseDto.setRootCauseOfEvent(ComplisutraUtil.optString.apply(incident[29]));
        incidentResponseDto.setActualLoss(ComplisutraUtil.optBigDec.apply(incident[30]));
        incidentResponseDto.setNearMissEvent(ComplisutraUtil.optBigDec.apply(incident[31]));
        incidentResponseDto.setEstimatedLossAmount(ComplisutraUtil.optBigDec.apply(incident[32]));
        incidentResponseDto.setNetActualLoss(ComplisutraUtil.optBigDec.apply(incident[33]));
        incidentResponseDto.setNetActualLossWithInsurance(ComplisutraUtil.optBigDec.apply(incident[34]));
        incidentResponseDto.setInsuranceOtherRecoveries(ComplisutraUtil.optString.apply(incident[35]));
        incidentResponseDto.setIdentifier(ComplisutraUtil.optString.apply(incident[36]));
        incidentResponseDto.setApprover(ComplisutraUtil.optString.apply(incident[37]));
        incidentResponseDto.setContributingFactorReason(ComplisutraUtil.optString.apply(incident[38]));
    }

    private static void getIncident(IncidentResponseDto incidentResponseDto, Object[] incident) {
//    	System.out.println("Incident Array: ");
//        for (int i = 0; i < incident.length; i++) {
//            System.out.println("incident[" + i + "] = " + incident[i]);
//        }

        incidentResponseDto.setIncidentID(ComplisutraUtil.optInt.apply(incident[0]));
        incidentResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(incident[1]));
        incidentResponseDto.setDepartmentID(ComplisutraUtil.optInt.apply(incident[2]));
        incidentResponseDto.setBranchID(ComplisutraUtil.optInt.apply(incident[3]));
        incidentResponseDto.setRiskID(ComplisutraUtil.optInt.apply(incident[4]));
        incidentResponseDto.setProcessID(ComplisutraUtil.optInt.apply(incident[5]));
        incidentResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(incident[6]));
        incidentResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(incident[7]));
        incidentResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(incident[8]));
        incidentResponseDto.setBranchName(ComplisutraUtil.optString.apply(incident[9]));
        incidentResponseDto.setProcessName(ComplisutraUtil.optString.apply(incident[10]));
        incidentResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(incident[11]));
        incidentResponseDto.setCategory(ComplisutraUtil.optString.apply(incident[12]));
        incidentResponseDto.setSubCategory(ComplisutraUtil.optString.apply(incident[13]));
        incidentResponseDto.setCreatorNotes(ComplisutraUtil.optString.apply(incident[14]));
        incidentResponseDto.setValidatorNotes(ComplisutraUtil.optString.apply(incident[15]));
        incidentResponseDto.setApproverNotes(ComplisutraUtil.optString.apply(incident[16]));
        incidentResponseDto.setStatus(ComplisutraUtil.optString.apply(incident[17]));
        incidentResponseDto.setIncidentSerialNo(ComplisutraUtil.optString.apply(incident[18]));
        incidentResponseDto.setDescriptionOfTheIncident(ComplisutraUtil.optString.apply(incident[19]));
        incidentResponseDto.setDateOfDetectionOfTheIncident(ComplisutraUtil.optLocalDateTimeSec.apply(incident[20]));
        incidentResponseDto.setInsuranceOtherRecoveries(ComplisutraUtil.optString.apply(incident[21]));
        incidentResponseDto.setActionTaken(ComplisutraUtil.optString.apply(incident[22]));
        incidentResponseDto.setLongTermAction(ComplisutraUtil.optString.apply(incident[23]));
        if (incident[incident.length-4] != null) {
            // Check if it's a Timestamp
            if (incident[incident.length-1] instanceof java.sql.Timestamp) {
                java.sql.Timestamp timestamp = (java.sql.Timestamp) incident[incident.length-4];
                LocalDateTime localDateTime = timestamp.toLocalDateTime();
                incidentResponseDto.setCreatedAt(localDateTime);
            } else {
                // Handle other possible cases or log an error if the type is unexpected
                System.out.println("Unexpected type for incident[24]: " + incident[incident.length-4].getClass().getName());
                // Optionally set a default value or skip setting it
                // incidentResponseDto.setCreatedAt(LocalDateTime.now());
            }
        }
        incidentResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(incident[incident.length-3]));
        incidentResponseDto.setUpdatedBy(ComplisutraUtil.optString.apply(incident[incident.length-2]));
        if (incident[incident.length-1] != null) {
            // Check if it's a Timestamp
            if (incident[incident.length-1] instanceof java.sql.Timestamp) {
                java.sql.Timestamp timestamp = (java.sql.Timestamp) incident[incident.length-1];
                LocalDateTime localDateTime = timestamp.toLocalDateTime();
                incidentResponseDto.setCreatedAt(localDateTime);
            } else {
                // Handle other possible cases or log an error if the type is unexpected
                System.out.println("Unexpected type for incident[24]: " + incident[incident.length-1].getClass().getName());
                // Optionally set a default value or skip setting it
                // incidentResponseDto.setCreatedAt(LocalDateTime.now());
            }
        }
    }

    /**
     * @param pageNo
     * @param pageSize
     * @param status
     * @return
     * @throws ComplisutraException
     */
    @Override
    public IncidentStatusResponse findAllIncident(Integer pageNo, Integer pageSize, String[] status,String incidentSerialNo,Integer organisationID,Integer departmentID,Integer branchID) throws ComplisutraException {
        IncidentStatusResponse incidentResponse = new IncidentStatusResponse();
        Pageable pageable = null;

        if(pageSize!= null && pageSize.intValue() > 0){
            pageable = PageRequest.of(pageNo, pageSize);
        }

        for (String s: status) {
            Page<Object[]> incidentList = incidentRepository.findByIncidentStatus(new String[]{s}, incidentSerialNo, organisationID, departmentID, branchID, pageable);
            List<IncidentResponseDto> incidentResponseDtos = getIncidentResponseDtos(incidentList);
            if(StringUtils.equalsIgnoreCase(s, StatusType.DRAFT.toString())){

                incidentResponse.setDraftIncident(getPaginationObject(incidentList,incidentResponseDtos));
            }else if(StringUtils.equalsIgnoreCase(s, StatusType.CREATED.toString())){
                incidentResponse.setCreatedIncident(getPaginationObject(incidentList, incidentResponseDtos));
            }else if(StringUtils.equals(s, StatusType.VALIDATED.toString())){
                incidentResponse.setValidatedIncident(getPaginationObject(incidentList, incidentResponseDtos));
            }else if(StringUtils.equals(s, StatusType.APPROVED.toString())){
                incidentResponse.setApprovedIncident(getPaginationObject(incidentList, incidentResponseDtos));
            } else if (StringUtils.equals(s,StatusType.REJECTED.toString())) {
                incidentResponse.setRejectedIncident(getPaginationObject(incidentList, incidentResponseDtos));
            }
        }
        return incidentResponse;
    }


    @Override
    public boolean inActiveIncident(int incidentID) throws ComplisutraException {
        Incident incident = incidentRepository.findById(incidentID).orElseThrow(
                () -> new ResourceNotFoundException("Incident","incidentID" ,incidentID+"")
        );
        incident.setActive(Boolean.FALSE);
        incidentRepository.save(incident);
        return true;
    }

    private PaginationResponse getPaginationObject(Page<Object[]> incidentList, List<IncidentResponseDto> incidentResponseDtos) {
        PaginationResponse<List<IncidentResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(incidentList.getNumber());
        paginationResponse.setPageSize(incidentList.getSize());
        paginationResponse.setTotalPages(incidentList.getTotalPages());
        paginationResponse.setTotalRecords(incidentList.getTotalElements());
        paginationResponse.setData(incidentResponseDtos);
        return paginationResponse;
    }

    private List<IncidentResponseDto> getIncidentResponseDtos(Page<Object[]> incidentList) {
        List<IncidentResponseDto> incidentResponseDtos =  incidentList.stream().map(incidentArr -> {
            IncidentResponseDto incidentResponseDto = new IncidentResponseDto();
            getIncident(incidentResponseDto,incidentArr);
            return incidentResponseDto;
        }).collect(Collectors.toList());
        return incidentResponseDtos;
    }
}
