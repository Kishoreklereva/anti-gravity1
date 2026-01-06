package com.complisutra.common.notification.services.dto;


import java.util.Map;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.*;

@Getter
@Setter
@ToString
@Builder
public class EmailMessage extends BaseDTO {

    private String recepientEmail;
    private String subject;
    private String message;
    private String messageType;
    private String ccRecepient;
    private String isHTML;
    private boolean isOtp;
    private Integer eventId;
    private Map<String,String> emailParams;
    private Map<String,String> subjectParams;
}
