package com.complisutra.user.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.user.app.domain.entity.Roles;
import com.complisutra.user.app.services.model.*;

import java.util.List;

/**
 * @author payal bopche
 */

public interface IUserProfileService {

    int createNUpdateUserProfile(UserProfileDto userProfileDto) throws ComplisutraException;

    UserProfileDto fetchUserProfile(int userID) throws ComplisutraException;

    UserProfileDto fetchUserProfile(String userCode) throws ComplisutraException;

    List<UserProfileResponseDto> fetchAllUsers(int organisationID, String userName, int pageNumber, int pageSize, String sort,String departmentName,String userFullName) throws ComplisutraException;

    boolean inActiveUser(int userID) throws ComplisutraException;

    List<String>  fetchRoleGroups() throws ComplisutraException;

    List<RolesResponseDto> fetchRolesByRoleGroup(String roleGroup) throws ComplisutraException;

    void userRoleMapping(UserRoleMappingDto userRoleMappingDto) throws ComplisutraException;

    List<RolesResponseDto> fetchUserRoles(int userID) throws ComplisutraException;

    boolean removeUserRole(int userID, int roleID) throws ComplisutraException;

    List<UserProfileResponseDto> getListByRoles(String[] roles,Integer organisationID) throws ComplisutraException;

    List<RolesResponseDto>  fetchRoleNameAndGroups() throws ComplisutraException;

    boolean inActiveRole(Integer roleID) throws ComplisutraException;

}
