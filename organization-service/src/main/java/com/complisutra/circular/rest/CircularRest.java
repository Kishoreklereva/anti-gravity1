package com.complisutra.circular.rest;

import com.complisutra.circular.app.service.CircularService;
import com.complisutra.circular.app.service.model.CircularDto;
import com.complisutra.circular.app.service.model.CircularResponseDto;
import com.complisutra.common.constants.CircularStatus;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.process.app.services.model.requestDto.ProcessDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
@EnableMethodSecurity
public class CircularRest implements ICircularRest {


    @Autowired
    private CircularService circularService;


    /**
     * @param circularDto
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> createCircular(CircularDto circularDto) throws ComplisutraException {
        CircularResponseDto savedCircularDto= circularService.createCircular(circularDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(0))
                        .message("Circular is Created!!")
                        .data(savedCircularDto)
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_CREATOR','CIRCULAR_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> updateCircular(CircularDto circularDto) throws ComplisutraException {
        CircularResponseDto updatedCircular = circularService.updateCircular(circularDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(1))
                        .message("Circular is Updated")
                        .data(updatedCircular)
                        .build());
    }

    /**
     * @param CircularID
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_VALIDATOR','CIRCULAR_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchCircularByID(Integer CircularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(circularService.findCircularById(CircularID))
                        .build());
    }

    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAllCircular(Integer pageNo, Integer pageSize, String status, String circularSerialNo, String circularName, String productName,String organisationName,Integer organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(circularService.fetchAllCircular(pageNo, pageSize, status.split(","),circularSerialNo,circularName,productName,organisationName,organisationID))
                        .build());
    }

    /**
     * @param pageNo
     * @param pageSize
     * @param status
     * @param circularSerialNo
     * @param circularName
     * @param productName
     * @param organisationName
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchAllValidatorCircular(Integer pageNo, Integer pageSize, String status, String circularSerialNo, String circularName, String productName,String organisationName,Integer organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(circularService.fetchValidatorCircular(pageNo, pageSize, status.split(","),circularSerialNo,circularName,productName,organisationName,organisationID))
                        .build());
    }

    /**
     * @param circularDto
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_VALIDATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> validateCircular(CircularDto circularDto) throws ComplisutraException {
        CircularResponseDto savedCircularDto= circularService.validateCircular(circularDto);
        String message;
        message = "Circular is " + (circularDto.getCircularStatus().equalsIgnoreCase("APPROVED") ? "approved" : "rejected");

        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(circularDto.getCircularID()))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(circularDto.getCircularID()))
                        .message(message)
                        .data(savedCircularDto)
                        .build());
    }

    /**
     * @param circularID
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_VALIDATOR','CIRCULAR_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveCircular(Integer circularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Circular  is In-Active")
                        .data(circularService.inActiveCircular(circularID))
                        .build());
    }

    /**
     * @param circularDto
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> modifyCircular(CircularDto circularDto) throws ComplisutraException {
            return ResponseEntity.status(HttpStatus.OK)
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .httpStatus(HttpStatus.OK)
                            .message("Process is  modified")
                            .data(circularService.modifyCircular(circularDto))
                            .build());
        }

    /**
     * @param circularID
     * @return
     * @throws ComplisutraException
     */
    @PreAuthorize("hasAnyAuthority('SUPER_ADMIN','ADMIN','CIRCULAR_VALIDATOR','CIRCULAR_CREATOR')")
    @Override
    public ResponseEntity<ComplisutraApiResponse> getCircularSummary(Integer circularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(circularService.getCircularSummary(circularID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchCircular(Integer groupCircularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(circularService.findAllCircular(groupCircularID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveRegulation(int regulationID) throws ComplisutraException {
   return ResponseEntity.status(HttpStatus.OK)
                    .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                            .message("Regulation is In-Active")
                            .httpStatus(HttpStatus.OK)
                            .data(circularService.inActiveRegulation(regulationID))
                            .build());
        }
}
