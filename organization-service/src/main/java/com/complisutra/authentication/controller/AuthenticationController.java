package com.complisutra.authentication.controller;

import com.complisutra.authentication.model.JwtRequest;
import com.complisutra.authentication.model.JwtResponse;
import com.complisutra.authentication.model.UserConfirmPassword;
import com.complisutra.authentication.model.UserForgetPassword;
import com.complisutra.authentication.services.AuthenticationService;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;



@RestController
@CrossOrigin
//@SecurityRequirement(name = "complisutraapi")
public class AuthenticationController implements IAuthenticationController {

    private static Logger LOGGER = LoggerFactory.getLogger(AuthenticationController.class);

    @Autowired
    private AuthenticationService authenticationService;

    /**
     * @param jwtRequest
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> authentication(JwtRequest jwtRequest) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(authenticationService.authenticate(jwtRequest))
                        .build());
    }

    /**
     * @param userForgetPassword
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> forgetPassword(UserForgetPassword userForgetPassword) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(authenticationService.forgetPassWord(userForgetPassword))
                        .build());
    }

    /**
     * @param userConfirmPassword
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> confirmPassword(UserConfirmPassword userConfirmPassword) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(authenticationService.confirmPassword(userConfirmPassword))
                        .build());
    }
}
