package com.complisutra.common.notification.services.dto;


import java.util.List;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class NotificationMessage extends BaseDTO {

    private String isEmail;
    private String loginID;
    private EmailMessage emailMessage;
    private List<NotificationAttachments> attachments;
}
