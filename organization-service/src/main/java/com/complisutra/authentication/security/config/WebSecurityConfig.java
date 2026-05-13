package com.complisutra.authentication.security.config;

import com.complisutra.authentication.security.filter.JwtAuthenticationFilter;
import com.complisutra.authentication.security.services.UserDetailsServiceImpl;
import com.complisutra.authentication.security.filter.JwtAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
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

                        // Swagger v2
                        "/v2/api-docs",
                        "/swagger-ui.html",
                        "/swagger-resources",
                        "/swagger-resources/**",
                        "/configuration/ui",
                        "/configuration/security",
                        "/webjars/**",

                        // Swagger v3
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
        public AuthenticationManager authenticationManager(
                        AuthenticationConfiguration authConfig) throws Exception {

                return authConfig.getAuthenticationManager();
        }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http)
                        throws Exception {

                http

                                // ================= CORS ENABLE =================
                                .cors(cors -> {
                                })

                                // ================= CSRF DISABLE =================
                                .csrf(csrf -> csrf.disable())

                                // ================= EXCEPTION =================
                                .exceptionHandling(exception -> exception
                                                .authenticationEntryPoint(jwtAuthenticationEntryPoint))

                                // ================= SESSION =================
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                                // ================= AUTHORIZATION =================
                                .authorizeHttpRequests(auth ->

                                auth

                                                // ALLOW PREFLIGHT REQUESTS
                                                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                                                // AUTH APIs
                                                .requestMatchers(apiPath + "/v1/authentication/**").permitAll()

                                                // SWAGGER
                                                .requestMatchers(AUTH_WHITELIST).permitAll()

                                                // AI PROCESS API (TEMP PUBLIC FOR TESTING)
                                                .requestMatchers("/api/ai-process/**").permitAll()

                                                // USER
                                                .requestMatchers(apiPath + "/v1/user/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                // CIRCULAR ENTITY
                                                .requestMatchers(apiPath + "/v1/circularentity/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                // PARENT ORGANISATION
                                                .requestMatchers(apiPath + "/v1/parent-organisation/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                // PRODUCT
                                                .requestMatchers(apiPath + "/v1/product/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                // ORGANISATION
                                                .requestMatchers(apiPath + "/v1/organisation/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                // PROCESS CREATOR
                                                .requestMatchers(apiPath + "/v1/process/process-creator/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "PROCESS_CREATOR",
                                                                "DEFAULT_USER")

                                                // PROCESS VALIDATOR
                                                .requestMatchers(apiPath + "/v1/process/process-validator/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "PROCESS_VALIDATOR",
                                                                "DEFAULT_USER")

                                                // RISK OWNER
                                                .requestMatchers(apiPath + "/v1/risk/risk-owner/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "RISK_OWNER",
                                                                "DEFAULT_USER")

                                                // CONTROL OWNER
                                                .requestMatchers(apiPath + "/v1/control/control-owner/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "CONTROL_OWNER",
                                                                "DEFAULT_USER")

                                                // DASHBOARD
                                                .requestMatchers(apiPath + "/v1/dashboard/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                // DATA
                                                .requestMatchers(apiPath + "/v1/data/**")
                                                .hasAnyAuthority(
                                                                "SUPER_ADMIN",
                                                                "ADMIN",
                                                                "DEFAULT_USER")

                                                .anyRequest().authenticated());

                // ================= HEADERS =================

                http.headers(headers -> headers.frameOptions(frameOption -> frameOption.sameOrigin())
                                .contentSecurityPolicy(configurer -> {

                                        configurer.policyDirectives(
                                                        "default-src 'self'; " +
                                                                        "script-src 'self' 'unsafe-inline'; " +
                                                                        "object-src 'none';");
                                }));

                // ================= AUTH PROVIDER =================

                http.authenticationProvider(authenticationProvider());

                // ================= JWT FILTER =================

                http.addFilterBefore(
                                jwtAuthenticationFilter,
                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}