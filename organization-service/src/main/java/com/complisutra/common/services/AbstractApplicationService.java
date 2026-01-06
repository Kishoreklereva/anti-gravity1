package com.complisutra.common.services;

import static com.complisutra.common.constants.ComplisutraConstants.*;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.notification.domain.entity.EventMaster;
import com.complisutra.common.notification.domain.repository.EventMasterRepository;
import com.complisutra.common.notification.services.NotificationService;
import com.complisutra.common.notification.services.dto.EmailMessage;
import com.complisutra.common.notification.services.dto.NotificationMessage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.user.app.domain.entity.UserProfile;
import com.complisutra.user.app.domain.repository.UserProfileRepository;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
@Component
public class AbstractApplicationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractApplicationService.class);

    @Autowired
    private EventMasterRepository eventMasterRepository;
    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private OrganisationRepository organizationUnitRepository;


    /**
     * This method will mask the data passed and it will replace the string characters with the 'X'
     * starting from the provided start index till the end index.
     *
     * @param data
     * @param start
     * @param end
     * @return
     */
    public String maskData(String data, int start, int end) {

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("data provided for masking is : %s, where start index is : %d and end index is: %d "
                    , data, start, end);
        }
        if (!org.springframework.util.StringUtils.hasText(data)) {
            LOGGER.error("Invalid data provided for data masking, data %s ", data);
            return data;
        } else if (start < 0 || end < start || end > data.length()) {
            LOGGER.error("Invalid index provided for data masking, start index : %d , end index : %d", start, end);
            return data;
        }

        char[] chars = data.toCharArray();
        for (int i = start; i <= chars.length; i++) {
            chars[i] = 'X';
            if (i == end)
                break;
        }
       /* if(threadAttribute.getAttribute(ThreadAttribute.USER_ID) != null){
            HashMap map = new HashMap();
            map.put(new String(chars), data);
            GlobalConstantClass.globalConstantMap.put(
                    (String) threadAttribute.getAttribute(ThreadAttribute.USER_ID), map
            );
        }*/

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("Masked data  : %s ", new String(chars));
        }

        return new String(chars);
    }

    public String unMaskData(String data) {
        /*String userId = String.valueOf(threadAttribute.getAttribute(ThreadAttribute.USER_ID));
        if(userId != null){
            return (String) GlobalConstantClass.globalConstantMap.get(userId).get(data);
        }*/
        return data;
    }

    public void sendSmsEmailNotification(String eventName, Map<String, String> params, Map<String, String> emailSubjectParams,
                                         String mobileNo, String emailId, boolean isOtp) throws ComplisutraException {
        List<EventMaster> eventMasters = eventMasterRepository.findByEventName(eventName);
        EventMaster eventMaster = eventMasters.size() > 0 ? eventMasters.get(0) : null;

        if (eventMaster == null) {
            LOGGER.error("Inside AbstractApplicationService sendNotification() Event not found with eventName:{}", eventName);
        }

        if (StringUtils.isBlank(mobileNo) && StringUtils.isBlank(emailId)) {
            LOGGER.error("Inside AbstractApplicationService sendNotification() Mobile Number and Email Id Found Null");
        }

        NotificationMessage notificationMessage = new NotificationMessage();

        if (eventMaster.getIsEmailRequired() && StringUtils.isNotBlank(emailId)) {
            notificationMessage.setIsEmail(YES);
            EmailMessage emailMessage = EmailMessage.builder()
                    .eventId(eventMaster.getEventMasterId())
                    .recepientEmail(emailId)
                    .subject(eventMaster.getEmailSubject())
                    .message("kri has created in draft")
                    .isHTML(YES)
                    .messageType(TEXT_HTML)
                    .emailParams(params)
                    .build();
            notificationMessage.setEmailMessage(emailMessage);

        }
        notificationService.processMessage(notificationMessage);
    }
    protected void sendNotificationToUser(String[] role, String eventName) throws ComplisutraException {
        List<Object[]> userRoleList = userProfileRepository.findUserRoleList(role, null);
        List<UserProfile> userProfiles = getUserProfilesRole(userRoleList);
        if (userProfiles != null) {
            for (UserProfile userProfile : userProfiles) {
                sendSmsEmailNotification(eventName, null, null, "", userProfile.getEmail(), false);
                sendNotification(eventName, null, null, null,userProfile.getEmail(),false);
            }
        } else {
            throw new ComplisutraException("User Not found with the given user name and email ");
        }
    }

    protected void sendNotifications(String eventName, Map<String, String> params, String mobileNo, String emailId, boolean isOtp) throws ComplisutraException {
        List<EventMaster> eventMasters = eventMasterRepository.findByEventName(eventName);
        EventMaster eventMaster = eventMasters.size() > 0 ? eventMasters.get(0) : null;

        if (eventMaster == null) {
            throw new ComplisutraException("EventMaster not found for event: " + eventName);
        }

        NotificationMessage notificationMessage = new NotificationMessage();

        if (eventMaster.getIsEmailRequired() && StringUtils.isNotBlank(emailId)) {
            notificationMessage.setIsEmail(YES);
            String messageTemplate = eventMaster.getMessageTemplate();
//            String emailSubjectTemplate = eventMaster.getEmailSubject();
            String message = replacePlaceholders(messageTemplate, params);
//            String subject = eventMaster.getEmailSubject();

            EmailMessage emailMessage = EmailMessage.builder()
                    .eventId(eventMaster.getEventMasterId())
                    .recepientEmail(emailId)
                    .subject(eventMaster.getEmailSubject())
                    .message(message)
                    .isHTML(YES)
                    .messageType(TEXT_HTML)
                    .emailParams(params)
                    .build();

            notificationMessage.setEmailMessage(emailMessage);
        }
        notificationService.processMessage(notificationMessage);
    }

    private String replacePlaceholders(String template, Map<String, String> params) {
        if (template == null || params == null) {
            return template;
        }
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String placeholder = "[" + entry.getKey() + "]";
            template = template.replace(placeholder, entry.getValue() != null ? entry.getValue() : "N/A");
        }
        return template;
    }

    protected List<UserProfile> getUserProfilesRole(List<Object[]> userRoleList) {
        List<UserProfile> userProfiles = new ArrayList<>();
        for (Object[] userRole : userRoleList) {
            UserProfile userProfile = new UserProfile();
            userProfile.setFirstName(ComplisutraUtil.optString.apply(userRole[2]));
            userProfile.setEmail(ComplisutraUtil.optString.apply(userRole[4]));
            userProfile.setOrganisationID(ComplisutraUtil.optInt.apply(userRole[5]));
            userProfiles.add(userProfile);
        }
        return userProfiles;
    }

    protected void sendNotification(String eventName, Map<String, String> params, Map<String, String> emailSubjectParams,
                                    String mobileNo, String emailId, boolean isOtp) throws ComplisutraException {
        List<EventMaster> eventMasters = eventMasterRepository.findByEventName(eventName);
        EventMaster eventMaster = eventMasters.size() > 0 ? eventMasters.get(0) : null;

        if (eventMaster == null) {
            LOGGER.error("Inside AbstractApplicationService sendNotification() Event not found with eventName:{}", eventName);
        }

        if (StringUtils.isBlank(emailId)) {
            LOGGER.error("Inside AbstractApplicationService sendNotification() Mobile Number and Email Id Found Null");
        }

        NotificationMessage notificationMessage = new NotificationMessage();

        if (eventMaster.getIsEmailRequired() && StringUtils.isNotBlank(emailId)) {
            notificationMessage.setIsEmail(YES);
            EmailMessage emailMessage = EmailMessage.builder()
                    .eventId(eventMaster.getEventMasterId())
                    .recepientEmail(emailId)
                    .subject("Password Reset")
                    .message("Your Password is " + params.get("password"))
                    .isHTML(YES)
                    .messageType(TEXT_HTML)
                    .emailParams(params)
                    .build();
            notificationMessage.setEmailMessage(emailMessage);
        }
        notificationService.processMessage(notificationMessage);

    }

    protected void sendNotificationToCreator(String[] role, String eventName, LocalDateTime createdAt, String creatorName,String moduleName) throws ComplisutraException {
        List<Object[]> userRoleList = userProfileRepository.findUserRoleList(role, null);
        Map<String, String> params = new HashMap<>();
        List<UserProfile> userProfiles = getUserProfilesRole(userRoleList);
        String creatorFirstName = getFNameFromUseriD(creatorName);
        if (userProfiles != null) {
            for (UserProfile userProfile : userProfiles) {
                params.put("L1 Creator Name", userProfile.getFirstName());
                params.put("Module Name", moduleName);
                params.put("Date", formatDate(createdAt));
                params.put("Your Name", creatorFirstName);
                sendNotifications(eventName, params, null, userProfile.getEmail(), false);
            }
        } else {
            throw new ComplisutraException("User Not found with the given user name and email ");
        }
    }

    protected void sendNotificationToAssesser(String[] role, String eventName, LocalDateTime createdAt, String creatorName, String moduleName,Integer orgID) throws ComplisutraException {
        List<Object[]> userRoleList = userProfileRepository.findUserRoleList(role, orgID);
        Map<String, String> params = new HashMap<>();
        List<UserProfile> userProfiles = getUserProfilesRole(userRoleList);
        String creatorFirstName = getFNameFromUseriD(creatorName);

        if (userProfiles != null) {
            for (UserProfile userProfile : userProfiles) {
                List<Organisation> org = organizationUnitRepository.findByOrganisationIDAndIsActive(userProfile.getOrganisationID(), true);

                params.put("L2 Assessor Name", userProfile.getFirstName());
                params.put("L1 Creator Name", creatorFirstName);
                params.put("Creation Date", formatDate(createdAt));
                params.put("Your Name", creatorFirstName);
                params.put("Module Name", moduleName);
                params.put("Your Compliance Team", String.valueOf(org.get(0).getOrganisationName()));
                sendNotifications(eventName, params, null, userProfile.getEmail(), false);
            }
        } else {
            throw new ComplisutraException("User Not found with the given user name and email ");
        }
    }

    protected void sendNotificationToApprover(String[] role, String eventName, LocalDateTime updatedAt, String assesserName, String moduleName,Integer orgID) throws ComplisutraException {
        List<Object[]> userRoleList = userProfileRepository.findUserRoleList(role, orgID);
        Map<String, String> params = new HashMap<>();
        List<UserProfile> userProfiles = getUserProfilesRole(userRoleList);
        String assesserFirstName = getFNameFromUseriD(assesserName);
        LocalDateTime approvalDeadline = updatedAt.plus(5, ChronoUnit.DAYS);
        if (userProfiles != null) {
            for (UserProfile userProfile : userProfiles) {
                List<Organisation> org = organizationUnitRepository.findByOrganisationIDAndIsActive(userProfile.getOrganisationID(), true);
                params.put("L3 Approver Name", userProfile.getFirstName());
                params.put("L2 Assessor Name", assesserFirstName);
                params.put("Assessment Date", formatDate(updatedAt));
                params.put("Date", formatDate(updatedAt));
                params.put("Your Compliance Team", String.valueOf(org.get(0).getOrganisationName()));
                params.put("Approval Deadline", formatDate(approvalDeadline));
                params.put("Module Name", moduleName);
                sendNotifications(eventName, params, null, userProfile.getEmail(), false);
            }
        } else {
            throw new ComplisutraException("User Not found with the given user name and email ");
        }
    }

    public static String formatDate(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        return dateTime.format(formatter);
    }

    private String getFNameFromUseriD(String creatorName) {
        Optional<UserProfile> optionalUserProfile = userProfileRepository.findByUserName(creatorName);
        String creatorFullName = optionalUserProfile
                .map(userProfile -> {
                    String firstName = userProfile.getFirstName();
//                    if (userProfile.getOrganisationID() == null) {
//                        userProfile.setOrganisationID(0);  // Default value for organisationID
//                    }
                    return firstName;
                })
                .orElse("N/A");
        return creatorFullName;
    }
}
