package com.complisutra.authentication.services;

import com.complisutra.authentication.model.*;
import com.complisutra.authentication.security.provider.JwtTokenProvider;
import com.complisutra.authentication.security.services.UserDetailsServiceImpl;
import static com.complisutra.common.constants.EmailEvents.*;
import com.complisutra.common.exception.ComplisutraException;
import com.complisutra.common.exception.ResourceNotFoundException;
import com.complisutra.common.notification.services.NotificationService;
import com.complisutra.common.services.AbstractApplicationService;
import com.complisutra.organisation.app.domain.entity.Organisation;
import com.complisutra.organisation.app.domain.repository.OrganisationRepository;
import com.complisutra.user.app.domain.entity.User;
import com.complisutra.user.app.domain.entity.UserProfile;
import com.complisutra.user.app.domain.repository.UserProfileRepository;
import com.complisutra.user.app.domain.repository.UserRepository;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService  extends AbstractApplicationService implements IAuthenticationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationService.class);

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private OrganisationRepository organisationRepository;

    @Autowired
    private NotificationService notificationService;
    /**
     * @param jwtRequest
     * @return
     * @throws ComplisutraException
     */
    @Override
    public JwtResponse authenticate(JwtRequest jwtRequest) throws ComplisutraException {

        if (LOGGER.isDebugEnabled()) {
            LOGGER.debug("inside the authentication service with the request object :: ", jwtRequest);
        }

        Authentication authentication = authenticate(jwtRequest.getUserName(), jwtRequest.getPassword());

        SecurityContextHolder.getContext().setAuthentication(authentication);
        boolean isPasswordReset = ((ComplisutraUserDetails) authentication.getPrincipal()).isPasswordReset();
        String userName = ((ComplisutraUserDetails) authentication.getPrincipal()).getUsername();
        Integer organisationID = ((ComplisutraUserDetails) authentication.getPrincipal()).getOrganisationID();
        Integer userID = ((ComplisutraUserDetails) authentication.getPrincipal()).getId();
        Integer parentOrgId=0;
        try {
            if (organisationID != null && organisationID!=0){
                Optional<Organisation> organisation = organisationRepository.findById(organisationID);
                parentOrgId = organisation.get().getParentOrganisationID();
            }
        }catch (Exception e){
            throw new ComplisutraException("parent organisationID not exists");
        }
        if(isPasswordReset){
            return JwtResponse.builder().isPasswordReset(isPasswordReset).build();
        }

        return JwtResponse.builder().
                userName(userName)
                .organisationID(organisationID)
                .userID(userID)
                .parentOrganisationID(parentOrgId)
                .jwt(jwtTokenProvider.generateToken(authentication)).build();
    }

    private Authentication authenticate(String userName, String password) throws ComplisutraException{
        try {
            return authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userName, password));
        }catch(DisabledException de){
            throw  new ComplisutraException("USER DISABLE !!!");
        }catch (BadCredentialsException e){
            throw new ComplisutraException("INVALID CREDENTIALS");
        }

    }


    /**
     * @param userForgetPassword
     * @return
     * @throws ComplisutraException
     */

    @Override
    public UserForgetPassword forgetPassWord(UserForgetPassword userForgetPassword) throws ComplisutraException {

        UserProfile userProfile = getUserProfile(userForgetPassword.getUserName());
        if (userProfile != null && StringUtils.equals(userProfile.getEmail(),userForgetPassword.getEmail())) {
            String password = "admin";//generateRandomPassword(6);
            User user = getUser(userProfile.getUserID());

            user.setPassword(encoder.encode(password));
            user.setPasswordReset(Boolean.TRUE);
            userRepository.save(user);
            Map<String, String> params = new HashMap<>();
            params.put("password", password);
            sendNotification(RESET_PASSWORD, params, null,"", userProfile.getEmail(), false);
        }else {
            throw new ComplisutraException("User Not found with the given user name and email " + userForgetPassword.getUserName());
        }
        
        return userForgetPassword;
    }

    private User getUser(int userID) {
        return   userRepository.findById(userID).orElseThrow(
                () -> new ResourceNotFoundException("User Profile", "userID", userID+"")
        );
    }

    private UserProfile getUserProfile(String userName) throws ResourceNotFoundException{
        return userProfileRepository.findByUserName(userName).orElseThrow(
                () -> new ResourceNotFoundException("User Profile", "userID", userName+"")
        );
    }

    /**
     * @param userConfirmPassword
     * @return
     * @throws ComplisutraException
     */
    @Override
    @Transactional
    public UserConfirmPassword confirmPassword(UserConfirmPassword userConfirmPassword) throws ComplisutraException {

        UserProfile userProfile = getUserProfile(userConfirmPassword.getUserName());

        User user = getUser(userProfile.getUserID());
        String encodedPassword = encoder.encode(userConfirmPassword.getNewPassWord());

        if (StringUtils.isNotBlank(userConfirmPassword.getCurrentPassword()) && encoder.matches(userConfirmPassword.getCurrentPassword(), user.getPassword())) {
            user.setPassword(encodedPassword);
            user.setPasswordReset(Boolean.FALSE);
            userRepository.saveAndFlush(user);
        }else {
            throw new ComplisutraException("Entered incorrect password!! ");
        }

        return userConfirmPassword;
    }

    private String generateRandomPassword(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";
        SecureRandom random = new SecureRandom();
        StringBuilder stringBuilder = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(characters.length());
            stringBuilder.append(characters.charAt(randomIndex));
        }
        return stringBuilder.toString();
    }
}


