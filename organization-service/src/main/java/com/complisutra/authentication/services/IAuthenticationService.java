package com.complisutra.authentication.services;

import com.complisutra.authentication.model.JwtRequest;
import com.complisutra.authentication.model.JwtResponse;
import com.complisutra.authentication.model.UserConfirmPassword;
import com.complisutra.authentication.model.UserForgetPassword;
import com.complisutra.common.exception.ComplisutraException;

public interface IAuthenticationService {
    public JwtResponse authenticate(JwtRequest jwtRequest) throws ComplisutraException;

    public UserForgetPassword forgetPassWord(UserForgetPassword userForgetPassword) throws ComplisutraException;
    public UserConfirmPassword confirmPassword(UserConfirmPassword userConfirmPassword) throws ComplisutraException;


}
