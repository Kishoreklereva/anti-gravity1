package com.complisutra.breachreporting.app.service;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.model.PaginationResponse;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.common.token.service.TokenService;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.breachreporting.app.domain.entity.Action;
import com.complisutra.breachreporting.app.domain.entity.Breach;
import com.complisutra.breachreporting.app.domain.repository.ActionRepository;
import com.complisutra.breachreporting.app.domain.repository.BreachRepository;
import com.complisutra.breachreporting.app.service.model.*;
import com.complisutra.process.app.services.model.StatusType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.EmailEvents.*;
import static com.complisutra.common.constants.TokenConstant.BREACH;


@Service
public class BreachService extends AbstractApplicationService implements IBreachService {
    @Autowired
    private BreachRepository issueRepository;

    @Autowired
    private ActionRepository actionRepository;

    @Autowired
    private TokenService tokenService;

    private final String moduleName = "Breach";


    @Override
    @Transactional
    public BreachResponseDto createBreach(BreachRequestDto breachRequestDto) throws ComplisutraException {
        BreachResponseDto issueResponseDto = new BreachResponseDto();
        Breach issue = new Breach();
        String serialNo = tokenService.generateToken(BREACH,breachRequestDto.getOrganisationID()).getToken();
        issue.setBreachSerialNumber(serialNo);
        ClazzAssembler.dtoToEntityMapping(breachRequestDto, issue);
        issue.setActive(Boolean.TRUE);
        
        // Set createdAt and createdBy
        // issue.setCreatedAt(LocalDateTime.now());
        // issue.setCreatedBy(SecurityContextHolder.getContext().getAuthentication().getName());
        // issue.setUpdatedAt(issue.getCreatedAt());
        // issue.setUpdatedBy(issue.getCreatedBy());

        issueRepository.save(issue);
        ClazzAssembler.persistenceObjToDto(issue,issueResponseDto);
        if (StringUtils.equalsIgnoreCase(issue.getStatus(),StatusType.CREATED.toString())){
        	System.out.println("breach"+issue);
            String [] role ={"BREACH_ACCEPTOR"};
            sendNotificationToAssesser(role, BREACH_ACCEPTED,issue.getCreatedAt(),issue.getCreatedBy(),moduleName,issue.getOrganisationID());
//            sendNotificationToUser(role, BREACH_ACCEPTOR);
        }
        return issueResponseDto;
    }

    @Override
    @Transactional
    public BreachResponseDto updateBreach(BreachRequestDto breachRequestDto) throws ComplisutraException {
        //  System.out.println("Entering updateBrreach method with breachDto: " + breachRequestDto);
        BreachResponseDto issueResponseDto = new BreachResponseDto();
        Breach issue = null;
        if (breachRequestDto.getBreachID() > 0) {
            issue = issueRepository.findById(breachRequestDto.getBreachID()).orElseThrow(
                    () -> new ResourceNotFoundException("Breach", "Breach ID", breachRequestDto.getBreachID() + "")
            );
        }
        String previousStatus = issue.getStatus();
        // System.out.println("Previous status: " + previousStatus);

        ClazzAssembler.dtoToEntityMapping(breachRequestDto, issue);
        if (StringUtils.equals(breachRequestDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.CREATED.toString())
        ){
            issue.setStatus(StatusType.DRAFT.toString());
        } else if (StringUtils.equals(breachRequestDto.getStatus(), StatusType.REJECTED.toString())
                && StringUtils.equals(previousStatus, StatusType.ACCEPTED.toString())
        ) {
            issue.setStatus(StatusType.ACCEPTED.toString());
        }
        
//      // Set createdAt and createdBy
//   if (StringUtils.equalsIgnoreCase(issue.getStatus(),StatusType.CREATED.toString())){        	issue.setCreatedAt(LocalDateTime.now());
//      	    issue.setCreatedBy(SecurityContextHolder.getContext().getAuthentication().getName());
//             System.out.println("CREATED" + issue);

//         }
// 	    issue.setUpdatedAt(LocalDateTime.now());
// 	    issue.setUpdatedBy(SecurityContextHolder.getContext().getAuthentication().getName());
        
        issueRepository.save(issue);
        ClazzAssembler.persistenceObjToDto(issue,issueResponseDto);
        if (StringUtils.equalsIgnoreCase(issue.getStatus(),StatusType.CREATED.toString())){
            //notification to assesser
            String [] role ={"BREACH_ACCEPTOR"};
            sendNotificationToAssesser(role, BREACH_ACCEPTED,issue.getCreatedAt(),issue.getCreatedBy(),moduleName, issueResponseDto.getOrganisationID());
        } else if (StringUtils.equalsIgnoreCase(issue.getStatus(),StatusType.ACCEPTED.toString())) {
            String [] role ={"BREACH_APPROVER"};
            sendNotificationToApprover(role, BREACH_APPROVED,issue.getUpdatedAt(),issue.getUpdatedBy(),moduleName,issue.getOrganisationID());
//        } else if (StringUtils.equalsIgnoreCase(issue.getStatus(),StatusType.REJECTED.toString())) {
//            String[] role = {"BREACH_CREATOR"};
//            sendNotificationToApprover(role, BREACH_CREATED, issue.getCreatedAt(), issue.getUpdatedBy(), moduleName);
        }
        return issueResponseDto;
    }

    @Override
    public BreachResponseDto findBreachById(int breachID) throws ComplisutraException {

        List<Object[]> issue = issueRepository.findByBreachID(breachID);
        Object[] issues =null;
        if (issue.size()>0) {
            issues = issue.get(0);
        }else {
            throw new ComplisutraException("breach ID not exists");
        }
        BreachResponseDto issueResponseDto = new BreachResponseDto();
        if (issue.size()>0) {
            getIssue(issueResponseDto, issues);
            issueResponseDto.setDetailedDescription(ComplisutraUtil.optString.apply(issues[9]));
            issueResponseDto.setRegulationPolicy(ComplisutraUtil.optString.apply(issues[10]));
            issueResponseDto.setCategory(ComplisutraUtil.optString.apply(issues[11]));
            issueResponseDto.setSeverity(ComplisutraUtil.optString.apply(issues[12]));
            issueResponseDto.setActualLoss(ComplisutraUtil.optString.apply(issues[13]));
            issueResponseDto.setEstimatedLoss(ComplisutraUtil.optString.apply(issues[14]));
            issueResponseDto.setNonFinancialImpact(ComplisutraUtil.optString.apply(issues[15]));
            issueResponseDto.setRootCause(ComplisutraUtil.optString.apply(issues[16]));
            issueResponseDto.setContributingFactor(ComplisutraUtil.optString.apply(issues[17]));
            issueResponseDto.setCreatorComment(ComplisutraUtil.optString.apply(issues[18]));
            issueResponseDto.setAcceptorComment(ComplisutraUtil.optString.apply(issues[19]));
            issueResponseDto.setRemediatorComment(ComplisutraUtil.optString.apply(issues[20]));
            issueResponseDto.setApproverComment(ComplisutraUtil.optString.apply(issues[21]));
            issueResponseDto.setRejectorComment(ComplisutraUtil.optString.apply(issues[22]));
            issueResponseDto.setBreachAttachmentPath(ComplisutraUtil.optString.apply(issues[23]));
            issueResponseDto.setStatus(ComplisutraUtil.optString.apply(issues[24]));
            issueResponseDto.setBreachSerialNumber(ComplisutraUtil.optString.apply(issues[25]));
            issueResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(issues[26]));
            issueResponseDto.setRiskID(ComplisutraUtil.optInt.apply(issues[27]));
            issueResponseDto.setRiskDescription(ComplisutraUtil.optString.apply(issues[28]));
            issueResponseDto.setRiskMappingID(ComplisutraUtil.optInt.apply(issues[29]));
            issueResponseDto.setSubProcessID(ComplisutraUtil.optInt.apply(issues[30]));
            issueResponseDto.setRegulationID(ComplisutraUtil.optInt.apply(issues[31]));
            issueResponseDto.setSubProcessName(ComplisutraUtil.optString.apply(issues[32]));
            issueResponseDto.setRegulationName(ComplisutraUtil.optString.apply(issues[33]));
            issueResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(issues[34]));
            issueResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(issues[35]));
            issueResponseDto.setBranchName(ComplisutraUtil.optString.apply(issues[36]));
            issueResponseDto.setOrganisationType(ComplisutraUtil.optString.apply(issues[37]));
            issueResponseDto.setRiskType(ComplisutraUtil.optString.apply(issues[38]));
            issueResponseDto.setBranchParentID(ComplisutraUtil.optInt.apply(issues[39]));
            issueResponseDto.setDeptParentID(ComplisutraUtil.optInt.apply(issues[40])); ;
        }
        return issueResponseDto;
    }

    private static void getIssue(BreachResponseDto issueResponseDto, Object[] issues) {
        issueResponseDto.setBreachID(ComplisutraUtil.optInt.apply(issues[0]));
        issueResponseDto.setBreachOwner(ComplisutraUtil.optString.apply(issues[1]));
        issueResponseDto.setInternalBusinessLine(ComplisutraUtil.optString.apply(issues[2]));
        issueResponseDto.setDateOfBreach(ComplisutraUtil.optLocalDateTimeSec.apply(issues[3]));
//        issueResponseDto.setTimeOfBreach(ComplisutraUtil.optLocalDateTimeSec.apply(issues[4]));
        issueResponseDto.setReportedDate(ComplisutraUtil.optLocalDateTimeSec.apply(issues[4]));
        issueResponseDto.setSourceOfBreach(ComplisutraUtil.optString.apply(issues[5]));
        issueResponseDto.setLevel1RiskCategory(ComplisutraUtil.optString.apply(issues[6]));
        issueResponseDto.setLevel2RiskCategory(ComplisutraUtil.optString.apply(issues[7]));
        issueResponseDto.setBriefDescription(ComplisutraUtil.optString.apply(issues[8]));
    }


    private List<BreachResponseDto> getBreachResponseDtos(Page<Object[]> issueList) {
        List<BreachResponseDto> issueResponseDtos =  issueList.stream().map(incidentArr -> {
            BreachResponseDto issueResponseDto = new BreachResponseDto();
            getIssue(issueResponseDto,incidentArr);
            issueResponseDto.setCreatorComment(ComplisutraUtil.optString.apply(incidentArr[9]));
            issueResponseDto.setAcceptorComment(ComplisutraUtil.optString.apply(incidentArr[10]));
            issueResponseDto.setRemediatorComment(ComplisutraUtil.optString.apply(incidentArr[11]));
            issueResponseDto.setApproverComment(ComplisutraUtil.optString.apply(incidentArr[12]));
            issueResponseDto.setRejectorComment(ComplisutraUtil.optString.apply(incidentArr[13]));
            issueResponseDto.setStatus(ComplisutraUtil.optString.apply(incidentArr[14]));
            issueResponseDto.setBreachSerialNumber(ComplisutraUtil.optString.apply(incidentArr[15]));
            issueResponseDto.setBreachAttachmentPath(ComplisutraUtil.optString.apply(incidentArr[16]));
            issueResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(incidentArr[17]));
            issueResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(incidentArr[18]));
            issueResponseDto.setDepartmentName(ComplisutraUtil.optString.apply(incidentArr[19]));
            issueResponseDto.setBranchName(ComplisutraUtil.optString.apply(incidentArr[20]));
            issueResponseDto.setOrganisationType(ComplisutraUtil.optString.apply(incidentArr[21]));
            issueResponseDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(incidentArr[22]));
            issueResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(incidentArr[23]));
            issueResponseDto.setUpdatedBy(ComplisutraUtil.optString.apply(incidentArr[24]));
            issueResponseDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(incidentArr[25]));
            issueResponseDto.setDeptParentID(ComplisutraUtil.optInt.apply(incidentArr[26]));
            issueResponseDto.setBranchParentID(ComplisutraUtil.optInt.apply(incidentArr[27]));  
            return issueResponseDto;
        }).collect(Collectors.toList());
        return issueResponseDtos;
    }

    public BreachStatusResponse findAllBreach(Integer pageNo, Integer pageSize, String[] status, String breachNumber,Integer organisationID, String orgType) throws ComplisutraException {
        BreachStatusResponse issueStatusResponse = new BreachStatusResponse();
        Pageable pageable = null;
//        boolean acceptedAndRemediatedOnly = Arrays.asList(status).contains(StatusType.ACCEPTED.toString()) && Arrays.asList(status).contains(StatusType.REMEDIATED.toString())  ;
//        boolean approverRejectedAndCreatedOnly = Arrays.asList(status).contains(StatusType.CREATED.toString()) && Arrays.asList(status).contains(StatusType.REJECTED.toString())  ;

        if (pageSize != null && pageSize.intValue() > 0) {
            pageable = PageRequest.of(pageNo, pageSize);
        }
        for (String s : status) {
            Page<Object[]> issueList = issueRepository.findAllIssue(new String[]{s}, organisationID, breachNumber,orgType, pageable);
            List<BreachResponseDto> issueResponseDtos = getBreachResponseDtos(issueList);

            if (StringUtils.equalsIgnoreCase(s, StatusType.DRAFT.toString())) {
                issueStatusResponse.setDraftedBreach(getPaginationObject(issueList, issueResponseDtos));
            }else if (StringUtils.equals(s, StatusType.CREATED.toString())) {
                issueStatusResponse.setCreatedBreach(getPaginationObject(issueList, issueResponseDtos));
            }else if (StringUtils.equals(s, StatusType.ACCEPTED.toString())) {
                issueStatusResponse.setAcceptedBreach(getPaginationObject(issueList, issueResponseDtos));
            } else if (StringUtils.equals(s, StatusType.APPROVED.toString())) {
                issueStatusResponse.setApprovedBreach(getPaginationObject(issueList, issueResponseDtos));
            } else if (StringUtils.equals(s, StatusType.REJECTED.toString())) {
                issueStatusResponse.setRejectedBreach(getPaginationObject(issueList, issueResponseDtos));
            }
//
//            if (approverRejectedAndCreatedOnly) {
//                issueList = issueRepository.findAllIssue(new String[]{StatusType.CREATED.toString(),StatusType.APPROVERREJECTED.toString()}, organisationID, orgType, pageable);
//                issueResponseDtos = getBreachResponseDtos(issueList);
//                issueStatusResponse.setSumOfCreatedAndApprovedRejected(getPaginationObject(issueList, issueResponseDtos));
//            }
        }
        return issueStatusResponse;
    }

    private PaginationResponse getPaginationObject(Page<Object[]> incidentList, List<BreachResponseDto> issueResponseDtos) {
        PaginationResponse<List<BreachResponseDto>> paginationResponse = new PaginationResponse<>();
        paginationResponse.setPageNo(incidentList.getNumber());
        paginationResponse.setPageSize(incidentList.getSize());
        paginationResponse.setTotalPages(incidentList.getTotalPages());
        paginationResponse.setTotalRecords(incidentList.getTotalElements());
        paginationResponse.setData(issueResponseDtos);
        return paginationResponse;
    }


    @Override
    public boolean inActiveBreach(int breachID) throws ComplisutraException {
        Breach issue = issueRepository.findById(breachID).orElseThrow(
                () -> new ResourceNotFoundException("Issue", "breachID", breachID + "")
        );
        List<Action> actionList = actionRepository.findByBreachIDAndIsActive(breachID,true);
        if (actionList != null && !actionList.isEmpty()) {
            for (Action action : actionList) {
                action.setActive(Boolean.FALSE);
                actionRepository.save(action);
            }
        }
        issue.setActive(Boolean.FALSE);
        issueRepository.save(issue);
        return true;
    }

    @Override
    public ActionDto createAction(ActionDto actionDto) throws ComplisutraException {

        Action action = new Action();
        ClazzAssembler.dtoToEntityMapping(actionDto, action);
        action.setActive(Boolean.TRUE);
        actionRepository.save(action);
        ClazzAssembler.persistenceObjToDto(action,actionDto);
        return actionDto;
    }

    @Override
    public ActionDto updateAction(ActionDto actionDto) throws ComplisutraException {
        Action action = null;
        if (actionDto.getActionID() > 0) {
            action = actionRepository.findById(actionDto.getActionID()).orElseThrow(
                    () -> new ResourceNotFoundException("Action", "Action ID", actionDto.getActionID() + "")
            );
        }
        ClazzAssembler.dtoToEntityMapping(actionDto, action);
        actionRepository.save(action);
        ClazzAssembler.persistenceObjToDto(action,actionDto);
        return actionDto;
    }

    @Override
    public List<ActionDto> findActionByBreachId(int breachID) throws ComplisutraException {
        List<Action> actionList = actionRepository.findByBreachIDAndIsActive(breachID,true);
        return  actionList.stream().map(action -> ClazzAssembler.entityToDtoMapping(action,new ActionDto())).collect(Collectors.toList());
    }

    @Override
    public boolean inActiveAction(int actionID) throws ComplisutraException {
        Action action = actionRepository.findById(actionID).orElseThrow(
                () -> new ResourceNotFoundException("Action", "actionID", actionID + "")
        );
        action.setActive(Boolean.FALSE);
        actionRepository.save(action);
        return true;
    }
}

