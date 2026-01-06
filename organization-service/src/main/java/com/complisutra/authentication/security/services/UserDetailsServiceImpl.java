package com.complisutra.authentication.security.services;

import com.complisutra.authentication.model.ComplisutraUserDetails;
import com.complisutra.authentication.model.UserModel;
import com.complisutra.common.util.ComplisutraUtil;
import com.complisutra.user.app.domain.repository.RoleRepository;
import com.complisutra.user.app.domain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserRepository repository;
    @Autowired
    private RoleRepository roleRepository;

    /**
     * @param username
     * @return
     * @throws UsernameNotFoundException
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        List<Object[]> userDataArrList =  repository.findByUserName(username);

        if(userDataArrList.size() == 0){
            throw new UsernameNotFoundException("User Not Found with username : "+ username);
        }

        UserModel userModel = userDataArrList.stream().map(objects -> constructUserModelObject(objects)).findFirst().get();
        return ComplisutraUserDetails.build(userModel);

    }

    private UserModel constructUserModelObject(Object[] objects) {
        int userID = ComplisutraUtil.optInt.apply(objects[0]);
        return UserModel.builder()
                .userID(userID)
                .userName(ComplisutraUtil.optString.apply(objects[1]))
                .prefix(ComplisutraUtil.optString.apply(objects[2]))
                .firstName(ComplisutraUtil.optString.apply(objects[3]))
                .middleName(ComplisutraUtil.optString.apply(objects[4]))
                .lastName(ComplisutraUtil.optString.apply(objects[5]))
                .email(ComplisutraUtil.optString.apply(objects[6]))
                .mobileNo(ComplisutraUtil.optString.apply(objects[7]))
                .organisationID(ComplisutraUtil.optInt.apply(objects[8]))
                .password(ComplisutraUtil.optString.apply(objects[9]))
                .isLock(ComplisutraUtil.optBoolean.apply(objects[10]))
                .failedCount(ComplisutraUtil.optInt.apply(objects[11]))
                .successAttemptTime(ComplisutraUtil.optLocalDateTime.apply(objects[12]))
                .failedAttemptTime(ComplisutraUtil.optLocalDateTime.apply(objects[13]))
                .successCount(ComplisutraUtil.optInt.apply(objects[14]))
                .lockTime(ComplisutraUtil.optLocalDateTime.apply(objects[15]))
                .isPasswordReset(ComplisutraUtil.optBoolean.apply(objects[16]))
                .roles(roleRepository.findRolesByUserID(userID))
                .isPasswordReset(ComplisutraUtil.optBoolean.apply(objects[16]))
                .build();
    }
}
