package com.complisutra.user.rest;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.model.ComplisutraApiResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.user.app.services.UserProfileService;
import com.complisutra.user.app.services.model.RoleRequestDto;
import com.complisutra.user.app.services.model.UserProfileDto;
import com.complisutra.user.app.services.model.UserRoleMappingDto;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * @author payal bopche
 */

@RestController
@CrossOrigin
@SecurityRequirement(name = "complisutraapi")
public class UserRest implements IUserRest {

    @Autowired
    private UserProfileService userProfileService;


    /**
     * @param userProfileDto
     * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> createNUpdateUserProfile(UserProfileDto userProfileDto) throws ComplisutraException {
        int userID = userProfileService.createNUpdateUserProfile(userProfileDto);
        Map<String, Integer> data = new HashMap<>();
        data.put("userID", userID);
        return ResponseEntity.status(ComplisutraUtil.createNUpdateHttpStatus.apply(userProfileDto.getUserID()))
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(ComplisutraUtil.createNUpdateHttpStatus.apply(userProfileDto.getUserID()))
                        .message("UserProfile is "+(userProfileDto.getUserID() == 0 ? "Created" : "Updated"))
                        .data(data)
                        .build());

    }

    /**
     * @param userID
     * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchUserProfileDetails(int userID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchUserProfile(userID))
                        .build());
    }

    /**
     * @param userCode
     * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchUserProfileByUserCode(String userCode) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchUserProfile(userCode))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchUserProfiles(int organisationID, String userName, int pageNumber, int pageSize, String sort, String departmentName, String userFirstName) throws ComplisutraException {
    return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchAllUsers(organisationID,userName, pageNumber, pageSize, sort,departmentName,userFirstName))
                        .build());
    }

    /**
     * @param userID
     * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
     */
    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveUserProfile(int userID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("User is  In-Active")
                        .data(userProfileService.inActiveUser(userID))
                        .build());
    }

    /**
    *
       * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
    */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchRoleGroups() throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchRoleGroups())
                        .build());
    }

    /**
    *
       * @param roleGroup
       * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
    */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchRolesByRoleGroup(String roleGroup) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchRolesByRoleGroup(roleGroup))
                        .build());
    }

    /**
    *
       * @param userRoleMappingDto
       * @return ResponseEntity<ComplisutraApiResponse>
     * @throws ComplisutraException
    */
    @Override
    public ResponseEntity<ComplisutraApiResponse> userRoleMapping(UserRoleMappingDto userRoleMappingDto) throws ComplisutraException {
        userProfileService.userRoleMapping(userRoleMappingDto);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Role mapped to user successfully!!!")
                        .data(userRoleMappingDto)
                        .build());
    }

    /**
    *
       * @param userID
       * @return
     * @throws ComplisutraException
    */
    @Override
    public ResponseEntity<ComplisutraApiResponse> fetchUserRoles(int userID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchUserRoles(userID))
                        .build());
    }

    /**
    *
       * @param userID
       * @param roleID
       * @return
     * @throws ComplisutraException
    */
    @Override
    public ResponseEntity<ComplisutraApiResponse> removeUserRole(int userID, int roleID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Role Removed")
                        .data(userProfileService.removeUserRole(userID, roleID))
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> getListByRole(String[] roles, Integer organisationID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.getListByRoles(roles,organisationID))
                        .build());
    }


        @Override
    public ResponseEntity<ComplisutraApiResponse> getRoleNameAndGroup() throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .data(userProfileService.fetchRoleNameAndGroups())
                        .build());
    }

    @Override
    public ResponseEntity<ComplisutraApiResponse> inActiveRole(Integer roleID) throws ComplisutraException {
        return ResponseEntity.status(HttpStatus.OK)
                .body(ComplisutraApiResponse.builder().success(Boolean.TRUE)
                        .httpStatus(HttpStatus.OK)
                        .message("Role is In-Active")
                        .data(userProfileService.inActiveRole(roleID))
                        .build());
    }
}
