package com.complisutra.groupcircular.rest;

import com.complisutra.groupcircular.app.service.IGroupCircularService;
import com.complisutra.groupcircular.app.service.model.GroupCircularDto;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class GroupCircularRest implements IGroupCircularRest {


    @Autowired
    private IGroupCircularService groupCircularService;

    /**
     * @param groupCircularDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> createGroupCircular(GroupCircularDto groupCircularDto) throws ComplisutraException {
        groupCircularService.createGroupCircular(groupCircularDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(groupCircularDto.getGroupCircularID()))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(groupCircularDto.getGroupCircularID()))
                        .message("Group Circular is " + (groupCircularDto.getGroupCircularID() == 0 ? "Created" : "Updated"))
                        .data(groupCircularDto)
                        .build());
    }

    /**
     * @param groupCircularDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> updateGroupCircular(GroupCircularDto groupCircularDto) throws ComplisutraException {
        groupCircularService.updateGroupCircular(groupCircularDto);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(groupCircularDto.getGroupCircularID()))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(groupCircularDto.getGroupCircularID()))
                        .message("Group Circular is " + (groupCircularDto.getGroupCircularID() == 0 ? "Created" : "Updated"))
                        .data(groupCircularDto)
                        .build());
    }

    /**
     * @param groupCircularID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchGroupCircularDetails(int groupCircularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(groupCircularService.findGroupCircularById(groupCircularID))
                        .build());
    }

    /**
     * @param groupCircularName
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchGroupCircular(Integer pageNo, Integer pageSize,String groupCircularName,Integer organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .data(groupCircularService.findAllGroupCircular(pageNo,pageSize,groupCircularName,organisationID))
                        .build());
    }

    /**
     * @param groupCircularID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveGroupCircular(int groupCircularID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .message("GroupCircular is In-Active")
                        .data(groupCircularService.inActiveGroupCircular(groupCircularID))
                        .build());
    }
}
