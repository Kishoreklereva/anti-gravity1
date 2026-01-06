package com.complisutra.authentication.model;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class JwtResponse {

    private final String jwt;

    private boolean isPasswordReset;

     private String userName;
     private int userID;

     private Integer organisationID;
     private Integer parentOrganisationID;

}
