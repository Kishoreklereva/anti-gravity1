package com.complisutra.aiprocess.dto;

import lombok.*;

@Getter
@Setter
public class AiProcessResponse {

    private Long id;
    private String status;
    private Integer processId;
    private Integer subProcessId;
}
