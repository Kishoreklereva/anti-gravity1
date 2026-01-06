package com.complisutra.authentication.security.config;

import com.complisutra.authentication.security.filter.JwtAuthenticationFilter;
import com.complisutra.authentication.security.services.UserDetailsServiceImpl;
import com.complisutra.authentication.security.filter.JwtAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Value("${complisutra.api.url}")
    private String apiPath;

    private static final String[] AUTH_WHITELIST = {

            // for Swagger UI v2
            "/v2/api-docs",
            "/swagger-ui.html",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/webjars/**",

            // for Swagger UI v3 (OpenAPI)
            "/v3/api-docs/**",
            "/swagger-ui/**"
    };
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(encoder);

        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }


    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .exceptionHandling(exception -> exception.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers(apiPath+"/v1/authentication/**").permitAll()
                                .requestMatchers(AUTH_WHITELIST).permitAll()
                                .requestMatchers(apiPath+"/v1/user/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/circularentity/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})

                                .requestMatchers(apiPath+"/v1/parent-organisation/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/product/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/organisation/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/process/process-creator/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","PROCESS_CREATOR","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/process/process-validator/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","PROCESS_VALIDATOR", "DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/risk/risk-owner/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","RISK_OWNER","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/control/control-owner/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","CONTROL_OWNER","DEFAULT_USER"})
                                .requestMatchers(apiPath+"/v1/dashboard/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})
//                                .requestMatchers(apiPath+"/v1/incident/incident-creator/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","INCIDENT_CREATOR","DEFAULT_USER"})
//                                .requestMatchers(apiPath+"/v1/incident/incident-validator/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","INCIDENT_VALIDATOR"})
//                                .requestMatchers(apiPath+"/v1/incident/incident-approver/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","INCIDENT_APPROVER"})
                                .requestMatchers(apiPath+"/v1/data/**").hasAnyAuthority(new String[]{"SUPER_ADMIN","ADMIN","DEFAULT_USER"})
                                .anyRequest().authenticated());

        // Refused to display ' in a frame because it set 'X-Frame-Options' to 'deny'
        http.headers(headers -> headers.frameOptions(frameOption -> frameOption.sameOrigin())
                .contentSecurityPolicy(configurer -> {
                    configurer
                            .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline'; object-src 'none';");
                })
        );


        http.authenticationProvider(authenticationProvider());

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

}
