package com.complisutra.common.notification.services.dto;

import com.complisutra.common.fileUpload.model.BaseDTO;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@ToString
public class NotificationAttachments extends BaseDTO {

    private String attachment;
    private String attachmentName;
    private String contentType;
}
