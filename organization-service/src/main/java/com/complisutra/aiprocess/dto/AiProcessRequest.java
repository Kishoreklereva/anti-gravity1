package com.complisutra.aiprocess.dto;

import lombok.*;
import java.util.List;

@Getter
@Setter
public class AiProcessRequest {

    private Integer processId;
    private Integer subProcessId;

    private List<Integer> riskIds;
    private List<Integer> controlIds;
    private List<Integer> productIds;

    // 🔥 NEW: AI generated raw data (important)
    private String aiPayloadJson;

    // 🔥 OPTIONAL: extracted text from PDF
    private String extractedText;

    // 🔥 OPTIONAL: AI confidence score
    private Double confidenceScore;
}