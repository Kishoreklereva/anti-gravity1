package com.complisutra.user.app.services;

import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.mapper.ClazzAssembler;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.process.app.domain.entity.ProcessProductMapping;
import com.complisutra.user.app.domain.entity.*;
import com.complisutra.user.app.domain.repository.*;
import com.complisutra.user.app.services.model.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class UserProfileService implements IUserProfileService {

    private static Logger LOGGER = LoggerFactory.getLogger(UserProfileService.class);

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRoleMappingRepository userRoleMappingRepository;

    @Autowired
    private UserDepartmentMappingRepository userDepartmentMappingRepository;
    @Autowired
    private UserOrganisationRepository userOrganisationRepository;
    @Autowired
    private BCryptPasswordEncoder encoder;
    private java.lang.String String;

    /**
     * @param userProfileDto
     * @return
     * @throws ComplisutraException
     */
    @Override
    public int createNUpdateUserProfile(UserProfileDto userProfileDto) throws ComplisutraException {

        UserProfile userProfile = null;
        boolean isNewCall=false;
        if(userProfileDto.getUserID()  > 0){
            userProfile = getUserProfile(userProfileDto.getUserID());
            userProfileRepository.deleteUserDepartmentMappings(userProfile.getUserID());
            userProfileRepository.deleteUserOrganisationMappings(userProfile.getUserID());
        }else{
            userProfile = new UserProfile();
            isNewCall = true;
        }
        ClazzAssembler.dtoToEntityMapping(userProfileDto, userProfile);

        if(isNewCall){
            userProfile.setUserName(generateUserCode.apply(userProfileDto));
            userProfile.setActive(Boolean.TRUE);
        }

        userProfile = userProfileRepository.save(userProfile);

        if(isNewCall) {
            userRepository.save(createUser(userProfile));
            assignDefaultRole(userProfile);
        }

        saveUserDepartmentMapping(userProfileDto, userProfile);
        saveUserOrganisationMapping(userProfileDto, userProfile);

        // todo : send user credentials in user email
        return userProfile.getUserID();
    }

    private void saveUserDepartmentMapping(UserProfileDto userProfileDto, UserProfile userProfile) {
        if(userProfileDto.getDepartmentIDs().size() > 0){
            for (int departmentID : userProfileDto.getDepartmentIDs()) {
                if (departmentID > 0) {
                    UserDepartmentMapping userDepartmentMapping = new UserDepartmentMapping();
                    userDepartmentMapping.setDepartmentID(departmentID);
                    userDepartmentMapping.setUserID(userProfile.getUserID());
                    userDepartmentMapping.setActive(true);
                    userDepartmentMappingRepository.save(userDepartmentMapping);
                }
            }
        }
    }

    private void saveUserOrganisationMapping(UserProfileDto userProfileDto, UserProfile userProfile) {
        if(userProfileDto.getOrganisationIDs().size() > 0){
            for (int organisationID : userProfileDto.getOrganisationIDs()) {
                if (organisationID > 0) {
                    UserOrganisationMapping userOrganisationMapping = new UserOrganisationMapping();
                    userOrganisationMapping.setOrganisationID(organisationID);
                    userOrganisationMapping.setUserID(userProfile.getUserID());
                    userOrganisationMapping.setActive(true);
                    userOrganisationRepository.save(userOrganisationMapping);
                }
            }
        }
    }

    private void assignDefaultRole(UserProfile userProfile) {
        Optional<Roles> defaultRole = roleRepository.findByRoleName(UserRole.DEFAULT_USER.toString());
        UserRoleMapping userRoleMapping = new UserRoleMapping();
        userRoleMapping.setRoleID(defaultRole.get().getRoleID());
        userRoleMapping.setUserID(userProfile.getUserID());
        userRoleMapping.setActive(Boolean.TRUE);
        userRoleMappingRepository.save(userRoleMapping);
    }

    private Function<UserProfileDto, String> generateUserCode = userProfileDto -> {
        StringBuilder builder=null;
        if (userProfileDto.getLastName().isBlank()){
            builder = new StringBuilder(userProfileDto.getFirstName().length() > 2 ? userProfileDto.getFirstName().substring(0, 2) : userProfileDto.getFirstName());
        }else if (!userProfileDto.getLastName().isBlank()){
            builder = new StringBuilder(userProfileDto.getFirstName().length() > 2 ? userProfileDto.getFirstName().substring(0, 2) : userProfileDto.getFirstName());
//            builder = new StringBuilder(userProfileDto.getFirstName().substring(0, 2));
            builder.append(userProfileDto.getLastName().length()>2?userProfileDto.getLastName().substring(0, 2):userProfileDto.getLastName());
        }
        Random randomNumber = new Random();
        int random = randomNumber.nextInt(9999);
        builder.append(String.format("%04d", random));
        return builder.toString();
    };

    private User createUser(UserProfile userProfile) {
        return User.builder()
                .userID(userProfile.getUserID())
                .successCount(0)
                .password(encoder.encode("test123"))
                .isPasswordReset(Boolean.TRUE)
                .build();
    }

    /**
     * @param userID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public UserProfileDto fetchUserProfile(int userID) throws ComplisutraException {
        List<Object[]> dataList =  userProfileRepository
                .fetchUserDetails(userID);

        Set<Integer> departmentIdsSet = new HashSet<>();
        Set<Integer> organisationIdsSet = new HashSet<>();

        UserProfileDto userProfileDto = new UserProfileDto();
        if(dataList != null && dataList.size() > 0){

            Object[] userProfile = dataList.get(0);

            userProfileDto.setUserID(ComplisutraUtil.optInt.apply(userProfile[0]));
            userProfileDto.setUserName(ComplisutraUtil.optString.apply(userProfile[1]));
            userProfileDto.setPrefix(ComplisutraUtil.optString.apply(userProfile[2]));
            userProfileDto.setFirstName(ComplisutraUtil.optString.apply(userProfile[3]));
            userProfileDto.setMiddleName(ComplisutraUtil.optString.apply(userProfile[4]));
            userProfileDto.setLastName(ComplisutraUtil.optString.apply(userProfile[5]));
            userProfileDto.setDob(ComplisutraUtil.optString.apply(userProfile[6]));
            userProfileDto.setCountry(ComplisutraUtil.optString.apply(userProfile[7]));
            userProfileDto.setState(ComplisutraUtil.optString.apply(userProfile[8]));
            userProfileDto.setCity(ComplisutraUtil.optString.apply(userProfile[9]));
            userProfileDto.setAddress(ComplisutraUtil.optString.apply(userProfile[10]));
            userProfileDto.setEmail(ComplisutraUtil.optString.apply(userProfile[11]));
            userProfileDto.setMobileNo(ComplisutraUtil.optString.apply(userProfile[12]));
            userProfileDto.setWhatsappMobileNo(ComplisutraUtil.optString.apply(userProfile[13]));
            userProfileDto.setOrganisationID(ComplisutraUtil.optInt.apply(userProfile[14]));

            Set<Integer> departmentIds = new HashSet<>();
            Set<Integer> organisationIds = new HashSet<>();

            for (Object[] row : dataList) {
                departmentIds.addAll(parseCommaSeparatedIds(parseString(row[15])));
                organisationIds.addAll(parseCommaSeparatedIds(parseString(row[16])));
            }
            userProfileDto.setDepartmentIDs(new ArrayList<>(departmentIds));
            userProfileDto.setOrganisationIDs(new ArrayList<>(organisationIds));
    }
        return userProfileDto;
    }

    //  convert object to string
    private Integer parseInteger(Object value) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            System.err.println("Invalid number format: " + value);
            return null;
        }
    }

    //  parse string into list of integers
    private List<Integer> parseCommaSeparatedIds(String idsStr) {
        List<Integer> ids = new ArrayList<>();
        if (idsStr != null && !idsStr.isEmpty()) {
            String[] splitIds = idsStr.split(",");
            for (String idStr : splitIds) {
                try {
                    ids.add(Integer.parseInt(idStr.trim()));
                } catch (NumberFormatException e) {
                    System.err.println("Invalid number format: " + idStr);
                }
            }
        }
        return ids;
    }

    //convert object to string
    private String parseString(Object value) {
        return value != null ? value.toString().trim() : "";
    }

    /**
     * @param userCode
     * @return
     * @throws ComplisutraException
     */
    @Override
    public UserProfileDto fetchUserProfile(String userCode) throws ComplisutraException {
        UserProfile userProfile = userProfileRepository.findByUserName(userCode).orElseThrow(
                () -> new ResourceNotFoundException("User Profile", "userID", userCode)
        );
        return ClazzAssembler.entityToDtoMapping(userProfile, new UserProfileDto());
    }

    /**
     * @return
     * @throws ComplisutraException
     */
    @Override
    public List<UserProfileResponseDto> fetchAllUsers(int organisationID, String userName, int pageNumber, int pageSize, String sort,String departmentName,String userFirstName) throws ComplisutraException {
        Pageable pageable = null;
        if (StringUtils.equals(sort, "ASC")) {
            // with sorting
            pageable = PageRequest.of(pageNumber, pageSize, Sort.Direction.ASC, "firstName");
        } else {
            // without sorting
            pageable = PageRequest.of(pageNumber, pageSize);
        }

        return userProfileRepository
                .findByOrganisationID(organisationID, userName,departmentName,userFirstName, pageable)
                .stream()
                .map(userProfile -> { UserProfileResponseDto userProfileResponseDto = new UserProfileResponseDto();
                userProfileResponseDto.setUserID(ComplisutraUtil.optInt.apply(userProfile[0]));
                userProfileResponseDto.setUserName(ComplisutraUtil.optString.apply(userProfile[1]));
                userProfileResponseDto.setFirstName(ComplisutraUtil.optString.apply(userProfile[2]));
                userProfileResponseDto.setLastName(ComplisutraUtil.optString.apply(userProfile[3]));
                userProfileResponseDto.setEmail(ComplisutraUtil.optString.apply(userProfile[4]));
                userProfileResponseDto.setCountry(ComplisutraUtil.optString.apply(userProfile[5]));
                userProfileResponseDto.setState(ComplisutraUtil.optString.apply(userProfile[6]));
                userProfileResponseDto.setCity(ComplisutraUtil.optString.apply(userProfile[6]));
                userProfileResponseDto.setAddress(ComplisutraUtil.optString.apply(userProfile[8]));
                userProfileResponseDto.setMobileNo(ComplisutraUtil.optString.apply(userProfile[9]));
                userProfileResponseDto.setDob(ComplisutraUtil.optString.apply(userProfile[10]));
                userProfileResponseDto.setWhatsappMobileNo(ComplisutraUtil.optString.apply(userProfile[11]));
                userProfileResponseDto.setMiddleName(ComplisutraUtil.optString.apply(userProfile[12]));
                userProfileResponseDto.setOrganisationName(ComplisutraUtil.optString.apply(userProfile[13]));
                userProfileResponseDto.setPrefix(ComplisutraUtil.optString.apply(userProfile[14]));
                userProfileResponseDto.setDepartment(ComplisutraUtil.optString.apply(userProfile[15]));
                userProfileResponseDto.setOrganisationID(ComplisutraUtil.optInt.apply(userProfile[16]));
                userProfileResponseDto.setCreatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(userProfile[17]));
                userProfileResponseDto.setCreatedBy(ComplisutraUtil.optString.apply(userProfile[18]));
                userProfileResponseDto.setUpdatedAt(ComplisutraUtil.optLocalDateTimeSec.apply(userProfile[19]));
                userProfileResponseDto.setUpdatedBy(ComplisutraUtil.optString.apply(userProfile[20]));
                return userProfileResponseDto;
                })
                .collect(Collectors.toList());
    }

    /**
     * @param userID
     * @return
     * @throws ComplisutraException
     */
    @Override
    public boolean inActiveUser(int userID) throws ComplisutraException {
        UserProfile userProfile = getUserProfile(userID);
        userProfile.setActive(Boolean.FALSE);
        userProfileRepository.save(userProfile);
        return true;
    }

    private UserProfile getUserProfile(int userID) throws ComplisutraException{
        return userProfileRepository.findById(userID).orElseThrow(
                () -> new ResourceNotFoundException("User Profile", "userID", userID +"")
        );
    }


    /**
    *
       * @return List<String>
     * @throws ComplisutraException
    */
    @Override
    public List<String> fetchRoleGroups() throws ComplisutraException {
        return roleRepository.findAllRoleGroups().stream().distinct().toList();
    }

    /**
    *
       * @param roleGroup
       * @return List<RolesResponseDto>
     * @throws ComplisutraException
    */
    @Override
    public List<RolesResponseDto> fetchRolesByRoleGroup(String roleGroup) throws ComplisutraException {
        return roleRepository.findByRoleGroupAndIsActive(roleGroup,true).stream().map(roles -> ClazzAssembler.entityToDtoMapping(roles, new RolesResponseDto())).collect(Collectors.toList());
    }


    /**
    *
       * @param userRoleMappingDto
       * @throws ComplisutraException
    */
    @Override
    public void userRoleMapping(UserRoleMappingDto userRoleMappingDto) throws ComplisutraException {

        // in-active existing roles
        userRoleMappingRepository.inactiveUserAssignedRoles(userRoleMappingDto.getUserID());

        // assign new roles
        if(userRoleMappingDto.getRoles().length > 0){
            for(int roleID : userRoleMappingDto.getRoles()){
                UserRoleMapping userRoleMapping =  new UserRoleMapping();
                userRoleMapping.setUserID(userRoleMappingDto.getUserID());
                userRoleMapping.setRoleID(roleID);
                userRoleMapping.setActive(Boolean.TRUE);
                userRoleMappingRepository.save(userRoleMapping);
            }

        }
    }

    /**
    *
       * @param userID
       * @return List<RolesResponseDto>
     * @throws ComplisutraException
    */
    @Override
    public List<RolesResponseDto> fetchUserRoles(int userID) throws ComplisutraException {
        return userRoleMappingRepository.fetchUserRoles(userID).stream().map(
                roles -> ClazzAssembler.entityToDtoMapping(roles, new RolesResponseDto())
        ).collect(Collectors.toList());
    }

/**
*
   * @param userID
   * @param roleID
   * @throws ComplisutraException
*/
    @Override
    public boolean removeUserRole(int userID, int roleID) throws ComplisutraException {
        UserRoleMapping userRoleMapping = userRoleMappingRepository.findUserRoleMappingByUserIDAndRoleIDAndIsActive(userID, roleID, Boolean.TRUE).orElseThrow(
                () -> new ResourceNotFoundException("User Role Mapping", "userID", userID+"")
        );

        userRoleMapping.setActive(Boolean.FALSE);
        userRoleMappingRepository.save(userRoleMapping);

        return true;
    }


    @Override
    public List<UserProfileResponseDto> getListByRoles(String[] roles, Integer organisationID) throws ComplisutraException {
        List<Object[]> userRoleList = userProfileRepository.findUserRoleList(roles,organisationID);
        return userRoleList.stream().map(processArr -> {
            UserProfileResponseDto userProfileDto = new UserProfileResponseDto();
            userProfileDto.setUserID(ComplisutraUtil.optInt.apply(processArr[0]));
            userProfileDto.setUserName(ComplisutraUtil.optString.apply(processArr[1]));
            userProfileDto.setFirstName(ComplisutraUtil.optString.apply(processArr[2])+" "+ComplisutraUtil.optString.apply(processArr[3]));
            return userProfileDto;
        }).distinct().collect(Collectors.toList());

    }


    @Override
    public List<RolesResponseDto> fetchRoleNameAndGroups() throws ComplisutraException {
        List<Roles> roles = roleRepository.findRoles();
        return roles.stream().map(roles1 -> ClazzAssembler.entityToDtoMapping(roles1, new RolesResponseDto())).collect(Collectors.toList());
    }

    @Override
    public boolean inActiveRole(Integer roleID) throws ComplisutraException {
        Roles roles = roleRepository.findById(roleID).orElseThrow(
                () -> new ResourceNotFoundException("Roles", "RoleId", roleID + "")
        );
        roles.setActive(Boolean.FALSE);
        roleRepository.save(roles);
        return true;
    }
}
