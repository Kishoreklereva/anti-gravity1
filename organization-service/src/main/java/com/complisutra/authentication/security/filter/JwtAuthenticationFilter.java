package com.complisutra.authentication.security.filter;

import com.complisutra.authentication.security.provider.JwtTokenProvider;
import com.complisutra.authentication.security.services.UserDetailsServiceImpl;
import com.complisutra.common.model.ComplisutraErrorResponse;
import com.complisutra.common.util.ComplisutraUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.SignatureException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    /**
     * @param request
     * @param response
     * @param filterChain
     * @throws ServletException
     * @throws IOException
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        LOGGER.info("Inside Jwt Authentication Filter ");

        String userName = null;
        String token = ComplisutraUtil.getTokenFromRequest.apply(request);

        if (StringUtils.isNotBlank(token)) {

            try {
                userName = jwtTokenProvider.getUsername(token);
            } catch (IllegalArgumentException e) {
                LOGGER.error("an error occurred during getting username from token", e.getMessage());
                handleErrorResponse(request, response, HttpStatus.BAD_REQUEST);
                return;
            } catch (ExpiredJwtException e) {
                LOGGER.warn("the token is expired and not valid anymore", e.getMessage());
                handleErrorResponse(request, response, HttpStatus.UNAUTHORIZED);
                return;
            } catch (SignatureException e) {
                LOGGER.error("Authentication Failed. Username or Password not valid.", e.getMessage());
                handleErrorResponse(request, response, HttpStatus.INTERNAL_SERVER_ERROR);
                return;
            }
        } else {
            LOGGER.warn("couldn't find bearer string, will ignore the header");
        }

        if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {


            if (jwtTokenProvider.validateToken(token)) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userName);
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                LOGGER.info("authenticated user " + userName + ", setting security context");
            }
        }
        filterChain.doFilter(request, response);
    }


    /**
     * This method prepare error response as per the status code and write error response to HttpServletResponse output stream.
     * @param response : HttpServletResponse
     * @param status : HttpStatus
     * @throws IOException : can occurred while writing response on the output stream.
     */
    public void handleErrorResponse(HttpServletRequest request,HttpServletResponse response, HttpStatus status) throws IOException {
        LOGGER.trace("Inside handleErrorResponse() start");
        String message = "";
        if(HttpStatus.BAD_REQUEST.value() == status.value()){
            message = "an error occurred during getting username from token";
        } else if (HttpStatus.INTERNAL_SERVER_ERROR.value() == status.value()){
            message = "System cannot process the request currently. Please try later.";
        } else if (HttpStatus.UNAUTHORIZED.value() == status.value()){
            message = "Your session has been expired. Please re-login again.";
        }
        LOGGER.trace("Inside handleErrorResponse() end {} ", message);

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(status.value());

        ComplisutraErrorResponse body = ComplisutraErrorResponse.builder()
                .errorCode(status)
                .errorMessage(message)
                .apiPath(request.getServletPath())
                .errorTime(LocalDateTime.now()).build();


        final ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.writeValue(response.getOutputStream(), body);
    }

}
