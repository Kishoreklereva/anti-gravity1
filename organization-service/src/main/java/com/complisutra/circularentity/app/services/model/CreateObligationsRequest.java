package com.complisutra.circularentity.app.services.model;

import java.util.List;

public class CreateObligationsRequest {
	private Integer circularId;
    private List<ObligationDto> obligationDtos;

    // Getters and Setters
    public Integer getCircularId() {
        return circularId;
    }

    public void setCircularId(Integer circularId) {
        this.circularId = circularId;
    }

    public List<ObligationDto> getObligationDtos() {
        return obligationDtos;
    }

    public void setObligationDtos(List<ObligationDto> obligationDtos) {
        this.obligationDtos = obligationDtos;
    }
}
