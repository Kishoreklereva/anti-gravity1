package com.complisutra;

import com.complisutra.assessment.compliancerisk.app.domain.entity.ComplianceRiskControlMatrix;
import com.complisutra.assessment.compliancerisk.app.domain.repository.IComplianceRiskControlRepository;
import com.complisutra.assessment.operationalrisk.app.domain.entity.RiskControlMatrix;
import com.complisutra.assessment.operationalrisk.app.domain.repository.RiskControlMatrixRepository;
import com.complisutra.assessment.selfcertification.app.domain.entity.SelfCertificationMatrix;
import com.complisutra.assessment.selfcertification.app.domain.repository.SelfCertificationMatrixRepository;
import com.complisutra.authentication.services.AuthenticationService;
import com.complisutra.breachreporting.app.domain.entity.Breach;
import com.complisutra.breachreporting.app.domain.repository.BreachRepository;
import com.complisutra.circularentity.app.services.CircularEntityService;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.incident.app.domain.entity.Incident;
import com.complisutra.incident.app.domain.repository.IncidentRepository;
import com.complisutra.krikci.app.domain.entity.Kri;
import com.complisutra.krikci.app.domain.repository.KriRepository;
import com.complisutra.krikci.app.service.KriService;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.process.app.services.model.StatusType;
import com.complisutra.user.app.domain.entity.UserProfile;
import com.complisutra.user.app.domain.repository.UserProfileRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

import static com.complisutra.common.constants.EmailEvents.*;

@Component
@EnableScheduling
public class Scheduler extends AbstractApplicationService {
    @Autowired
    private KriRepository kriRepository;
    @Autowired
    private BreachRepository breachRepository;
    @Autowired
    private KriService kriService;
    @Autowired
    private IncidentRepository incidentRepository;
    @Autowired
    IComplianceRiskControlRepository complianceRiskControlRepository;
    @Autowired
    private OrganisationRepository organizationUnitRepository;

    @Autowired
    private RiskControlMatrixRepository riskControlMatrixRepository;

    @Autowired
    SelfCertificationMatrixRepository selfCertificationRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;
    @Autowired
    private AuthenticationService authenticationService;

    @Autowired 
    private CircularEntityService circularEntityService;
    
    @Scheduled(cron = "${kri.reminder.alert.cron.value}")
    public void kriReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();

        List<Kri> approvedRecords = kriRepository.findByStatusAndIsActive(StatusType.APPROVED.toString(), true);

        for (Kri kri : approvedRecords) {
            String frequency = kri.getFrequency().toLowerCase();
            LocalDateTime creationDate = kri.getCreatedAt();

            if (StringUtils.equalsIgnoreCase("weekly",frequency)) {
                if (creationDate.plusDays(7).isBefore(now)) {
                    kriService.cloneAndSaveKri(kri, now);
                }
            } else if (StringUtils.equalsIgnoreCase("monthly",frequency)) {
                if (creationDate.plusMonths(1).isBefore(now)) {
                    kriService.cloneAndSaveKri(kri, now);
                }
            } else if (StringUtils.equalsIgnoreCase("quaterly",frequency)) {
                if (creationDate.plusMonths(3).isBefore(now)) {
                    kriService.cloneAndSaveKri(kri, now);
                }
            }else if (StringUtils.equalsIgnoreCase("half yearly",frequency)) {
                if (creationDate.plusMonths(6).isBefore(now)) {
                    kriService.cloneAndSaveKri(kri, now);
                }
            } else if (StringUtils.equalsIgnoreCase("yearly",frequency)) {
                if (creationDate.plusYears(1).isBefore(now)) {
                    kriService.cloneAndSaveKri(kri, now);
                }
            }
        }
    }

    @Scheduled(cron = "${kri.escalation.reminder.alert.cron.value}")
    public void kriEscalationReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();
        List<Kri> draftRecords = kriRepository.findByStatusAndIsActive(StatusType.DRAFT.toString(), true);
        List<Kri> submittedRecords = kriRepository.findByStatusAndIsActive(StatusType.ACCEPTED.toString(), true);


        checkKriStatusAndSendMail(draftRecords, now, "KRI_ACCEPTOR", Kri::getCreatedAt,KRI_ESCALATION_REMINDER);
        checkKriStatusAndSendMail(submittedRecords, now, "KRI_APPROVER", Kri::getUpdatedAt,KRI_ESCALATION_REMINDER);
    }
    private void checkKriStatusAndSendMail(List<Kri> records, LocalDateTime now, String role, Function<Kri, LocalDateTime> creationUpdationDate,String eventName) throws ComplisutraException{
        String[] roles = {role};
        for (Kri kri : records) {
            LocalDateTime date = creationUpdationDate.apply(kri);
            if (date.plusDays(7).isBefore(now)) {
                sendMailRoleWise(roles,eventName,kri.getCreatedAt(),"KRI");
            }
        }
    }

    @Scheduled(cron = "${rcsa.escalation.reminder.alert.cron.value}")
    public void rcsaEscalationReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();
        List<RiskControlMatrix> draftRecords = riskControlMatrixRepository.findByStatusAndIsActive(StatusType.PUBLISHED.toString(), true);
        List<RiskControlMatrix> assessedRecords = riskControlMatrixRepository.findByStatusAndIsActive(StatusType.ASSESSED.toString(), true);
        checkRCSAStatusAndSendMail(draftRecords, now, "RCSA_ASSESSER", RiskControlMatrix::getCreatedAt,RCSA_ESCALATION_REMINDER);
        checkRCSAStatusAndSendMail(assessedRecords, now, "RCSA_APPROVER", RiskControlMatrix::getUpdatedAt,RCSA_ESCALATION_REMINDER);
    }

    private void checkRCSAStatusAndSendMail(List<RiskControlMatrix> records, LocalDateTime now, String role, Function<RiskControlMatrix, LocalDateTime> creationUpdationDate,String eventName) throws ComplisutraException{
        String[] roles = {role};
        for (RiskControlMatrix riskControlMatrix : records) {
            LocalDateTime date = creationUpdationDate.apply(riskControlMatrix);
            if (date.plusDays(7).isBefore(now)) {
                sendMailRoleWise(roles,eventName,riskControlMatrix.getCreatedAt(),"RCSA");
            }
        }
    }

    @Scheduled(cron = "${sca.escalation.reminder.alert.cron.value}")
    public void scaEscalationReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();
        List<SelfCertificationMatrix> draftRecords = selfCertificationRepository.findByStatusAndIsActive(StatusType.PUBLISHED.toString(), true);
        List<SelfCertificationMatrix> assessedRecords = selfCertificationRepository.findByStatusAndIsActive(StatusType.ASSESSED.toString(), true);

        checkSCAStatusAndSendMail(draftRecords, now, "SCA_ASSESSER", SelfCertificationMatrix::getCreatedAt,SCA_ESCALATION_REMINDER);
        checkSCAStatusAndSendMail(assessedRecords, now, "SCA_APPROVER", SelfCertificationMatrix::getUpdatedAt,SCA_ESCALATION_REMINDER);
    }

    private void  checkSCAStatusAndSendMail(List<SelfCertificationMatrix> records, LocalDateTime now, String role, Function<SelfCertificationMatrix, LocalDateTime> creationUpdationDate, String eventName) throws ComplisutraException{
        String[] roles = {role};
        for (SelfCertificationMatrix riskControlMatrix : records) {
            LocalDateTime date = creationUpdationDate.apply(riskControlMatrix);
            if (date.plusDays(7).isBefore(now)) {
                sendMailRoleWise(roles,eventName,riskControlMatrix.getCreatedAt(),"SCA");
            }
        }
    }

    @Scheduled(cron = "${cra.escalation.reminder.alert.cron.value}")
    public void craEscalationReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();
        List<ComplianceRiskControlMatrix> draftRecords = complianceRiskControlRepository.findByStatusAndIsActive(StatusType.PUBLISHED.toString(), true);
        List<ComplianceRiskControlMatrix> assessedRecords = complianceRiskControlRepository.findByStatusAndIsActive(StatusType.ASSESSED.toString(), true);

        checkCRAStatusAndSendMail(draftRecords, now, "CRA_ASSESSER", ComplianceRiskControlMatrix::getCreatedAt,CRA_ESCALATION_REMINDER);
        checkCRAStatusAndSendMail(assessedRecords, now, "CRA_APPROVER", ComplianceRiskControlMatrix::getUpdatedAt,CRA_ESCALATION_REMINDER);
    }

    private void checkCRAStatusAndSendMail(List<ComplianceRiskControlMatrix> records, LocalDateTime now, String role, Function<ComplianceRiskControlMatrix, LocalDateTime> creationUpdationDate,String eventName) throws ComplisutraException{
        String[] roles = {role};
        for (ComplianceRiskControlMatrix complianceRiskControlMatrix : records) {
            LocalDateTime date = creationUpdationDate.apply(complianceRiskControlMatrix);
            if (date.plusDays(7).isBefore(now)) {
                sendMailRoleWise(roles,eventName,complianceRiskControlMatrix.getCreatedAt(),"CRA");
            }
        }
    }

    @Scheduled(cron = "${breach.escalation.reminder.alert.cron.value}")
    public void breachEscalationReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();
        List<Breach> draftRecords = breachRepository.findByStatusAndIsActive(StatusType.CREATED.toString(), true);
        List<Breach> assessedRecords = breachRepository.findByStatusAndIsActive(StatusType.ACCEPTED.toString(), true);
        checkBreachStatusAndSendMail(draftRecords, now, "BREACH_ACCEPTOR", Breach::getCreatedAt,BREACH_ESCALATION_REMINDER);
        checkBreachStatusAndSendMail(assessedRecords, now, "BREACH_APPROVER", Breach::getUpdatedAt,BREACH_ESCALATION_REMINDER);
    }

    private void checkBreachStatusAndSendMail(List<Breach> records, LocalDateTime now, String role, Function<Breach, LocalDateTime> creationUpdationDate,String eventName) throws ComplisutraException{
        String[] roles = {role};
        for (Breach breach : records) {
            LocalDateTime date = creationUpdationDate.apply(breach);
            if (date.plusDays(7).isBefore(now)) {
                sendMailRoleWise(roles,eventName,breach.getCreatedAt(),"Breach");
            }
        }
    }

    @Scheduled(cron = "${incident.escalation.reminder.alert.cron.value}")
    public void incidentEscalationReminderAlert() throws ComplisutraException {
        LocalDateTime now = LocalDateTime.now();
        List<Incident> draftRecords = incidentRepository.findByStatusAndIsActive(StatusType.CREATED.toString(), true);
        List<Incident> assessedRecords = incidentRepository.findByStatusAndIsActive(StatusType.VALIDATED.toString(), true);
        checkIncidentStatusAndSendMail(draftRecords, now, "INCIDENT_ACCEPTOR", Incident::getCreatedAt,INCIDENT_ESCALATION_REMINDER);
        checkIncidentStatusAndSendMail(assessedRecords, now, "INCIDENT_APPROVER", Incident::getUpdatedAt,INCIDENT_ESCALATION_REMINDER);
    }

    private void checkIncidentStatusAndSendMail(List<Incident> records, LocalDateTime now, String role, Function<Incident, LocalDateTime> creationUpdationDate,String eventName) throws ComplisutraException{
        String[] roles = {role};
        for (Incident incident : records) {
            LocalDateTime date = creationUpdationDate.apply(incident);
            if (date.plusDays(7).isBefore(now)) {
                sendMailRoleWise(roles,eventName,incident.getCreatedAt(),"INCIDENT");
            }
        }
    }

    private void sendMailRoleWise(String[] roles,String eventName,LocalDateTime createdAt,String moduleName) throws ComplisutraException {
        List<Object[]> userRoleList = userProfileRepository.findUserRoleList(roles,null);
        Map<String, String> params = new HashMap<>();
        List<UserProfile> userProfiles = getUserProfilesRole(userRoleList);
        if (userProfiles != null) {
            for (UserProfile userProfile : userProfiles) {
                List<Organisation> org = organizationUnitRepository.findByOrganisationIDAndIsActive(userProfile.getOrganisationID(), true);
                params.put("Initial Date", formatDate(createdAt));
                params.put("Module Name", moduleName);
                params.put("Senior Management", userProfile.getFirstName());
                params.put("Your Compliance Team", String.valueOf(org.get(0).getOrganisationName()));
                sendNotifications(eventName,params, null, userProfile.getEmail(), false);
            }
        }else {
            throw new ComplisutraException("User Not found with the given user name and email ");
        }
    }

//    private void sendEscalationNotification(List<UserProfile> userProfiles,String eventName) throws ComplisutraException {
//        if (userProfiles != null) {
//            for (UserProfile userProfile : userProfiles) {
//                sendSmsEmailNotification(eventName, null, null, "", userProfile.getEmail(), false);
//            }
//        }else {
//            throw new ComplisutraException("User Not found with the given user name and email ");
//        }


 @Scheduled(cron = "${NPCI.Scraping.alert.cron.value}")
   public void NPCIScraping() throws ComplisutraException {
	  circularEntityService.processCirculars();

   }
}
