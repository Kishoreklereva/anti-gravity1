package com.complisutra.common.notification.services.adapters;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.fileUpload.model.BaseDTO;
import com.complisutra.common.notification.domain.entity.EmailTemplateMaster;
import com.complisutra.common.notification.domain.entity.NotificationSetup;
import com.complisutra.common.notification.domain.repository.EmailTemplateMasterRepository;
import com.complisutra.common.notification.services.dto.NotificationMessage;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import com.sendgrid.helpers.mail.objects.Personalization;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.complisutra.common.constants.ComplisutraConstants.*;
@Service
public class EmailAdapter extends AbstractMessageAdapter{

    private static final Logger log = LoggerFactory.getLogger(EmailAdapter.class);

    @Autowired
    private EmailTemplateMasterRepository emailTemplateMasterRepository;

    @Autowired
    private JavaMailSender mailSender;

    /**
*
   * @param abstractEntityDTO
   * @param notificationSetup
   * @return
 * @throws ComplisutraException
*/
    @Override
    protected Object sendMessage(BaseDTO abstractEntityDTO, NotificationSetup notificationSetup) throws ComplisutraException {

        log.info("Inside Email Adapter !!!");
        NotificationMessage notificationMessage =  (NotificationMessage) abstractEntityDTO;//prepareMessage((NotificationMessage) abstractEntityDTO);

        /*SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(notificationMessage.getEmailMessage().getRecepientEmail());
*/
        // if you want to sent multiple recepient
        // message.setTo(new String[] {"recipient1@example.com", "recipient2@example.com", "recipient3@example.com"});
        /*message.setSubject(notificationMessage.getEmailMessage().getSubject());
        message.setText(notificationMessage.getEmailMessage().getMessage());
*/

        // for attachment
        /*MimeMessageHelper helper = new MimeMessageHelper(msg, true);

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(body);

        FileSystemResource file = new FileSystemResource(new File("attachment.jpg"));
        helper.addAttachment("attachment.jpg", file);*/

        // for HTML message
        /*MimeMessage message = mailSender.createMimeMessage();

        message.setFrom(new InternetAddress("sender@example.com"));
        message.setRecipients(MimeMessage.RecipientType.TO, "recipient@example.com");
        message.setSubject("Test email from my Springapplication");

        // Read the HTML template into a String variable
        String htmlTemplate = readFile("template.html");

        // Replace placeholders in the HTML template with dynamic values
        htmlTemplate = htmlTemplate.replace("${name}", "kuku panda");
        htmlTemplate = htmlTemplate.replace("${message}", "Hello, this is a test email.");

        // Set the email's content to be the HTML template
        message.setContent(htmlTemplate, "text/html; charset=utf-8");*/
        //mailSender.send(message);


        //assert notificationMessage != null;
        try {
            Email from = new Email("compliancesutras@gmail.com");
            Email to = new Email(notificationMessage.getEmailMessage().getRecepientEmail());
            String subject = notificationMessage.getEmailMessage().getSubject();
            Mail mail = new Mail();
            mail.setFrom(from);
            mail.setSubject(subject);
            Personalization personalization = new Personalization();
            personalization.addTo(to);


            String contentTypeHtml = "text/html";
            String contentTypeText = "text/plain";
            Content content = new Content(contentTypeText
                    , notificationMessage.getEmailMessage().getMessage());

            mail.addContent(content);


            mail.addPersonalization(personalization);
            Request request = new Request();

            request.setMethod(Method.POST);
            request.setEndpoint("mail/send");
            request.setBody(mail.build());
            SendGrid sg = new SendGrid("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");

            Response response = sg.api(request);

            log.info(String.valueOf(response.getStatusCode()));

        }catch (Exception ex){
            ex.printStackTrace();
        }

        return null;
    }



    private NotificationMessage prepareMessage(NotificationMessage notificationMessage) {
        List<EmailTemplateMaster> emailTemplateMasters = emailTemplateMasterRepository.findByEventMasterId(notificationMessage.getEmailMessage().getEventId());
        EmailTemplateMaster emailTemplateMaster = emailTemplateMasters.size() > 0 ? emailTemplateMasters.get(0) : null;
        if (emailTemplateMaster != null) {
            String emailSubject = emailTemplateMaster.getEmailSubject();
            if(notificationMessage.getEmailMessage() != null && notificationMessage.getEmailMessage().getSubjectParams() != null) {
                for (Map.Entry<String, String> entry : notificationMessage.getEmailMessage().getSubjectParams().entrySet()) {
                    emailSubject = emailSubject.replace(DOLLAR_CURLY_OPEN + entry.getKey() + CURLY_CLOSE, entry.getValue());
                }
            }
            notificationMessage.getEmailMessage().setSubject(emailSubject);
            String emailContent = "";
            try (InputStream inputStream = getClass().getResourceAsStream(RESOURCE_PATH + emailTemplateMaster.getEmailTemplate());
                 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                emailContent = reader.lines().collect(Collectors.joining(System.lineSeparator()));
                if(notificationMessage.getEmailMessage() != null && notificationMessage.getEmailMessage().getEmailParams() != null) {
                    for (Map.Entry<String, String> entry : notificationMessage.getEmailMessage().getEmailParams().entrySet()) {
                        emailContent = emailContent.replace(DOLLAR_CURLY_OPEN + entry.getKey() + CURLY_CLOSE, entry.getValue());
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            notificationMessage.getEmailMessage().setMessage(emailContent);
            return notificationMessage;
        }else {
            return null;
        }
    }
}
