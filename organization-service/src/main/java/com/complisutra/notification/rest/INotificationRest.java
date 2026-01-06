package com.complisutra.notification.rest;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;

import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(
        name="notification",
        description = "CRUD REST APIs in Complisutra to CREATE, UPDATE, FETCH AND DELETE Scenario details"
)
@RequestMapping(path="${complisutra.api.url}/v1/noti", produces = {MediaType.APPLICATION_JSON_VALUE})
@Validated
public interface INotificationRest {

    @GetMapping("/fetchNotification")
    ResponseEntity<ComplisutraApiResponse> fetchNotification(@RequestParam Long orgId) throws ComplisutraException;
    
    @DeleteMapping("/deleteNotification")
    ResponseEntity<ComplisutraApiResponse> deleteNotification(@RequestParam Long notificationId,@RequestParam Long orgId ) throws ComplisutraException;

}
