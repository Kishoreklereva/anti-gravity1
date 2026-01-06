package com.complisutra.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * @author payal bopche
 */

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class ComplisutraException extends Exception{

    public ComplisutraException(){
        super("Complisutra Exception Occur !!");
    }

    public ComplisutraException(String  message){
        super(message);
    }

}
