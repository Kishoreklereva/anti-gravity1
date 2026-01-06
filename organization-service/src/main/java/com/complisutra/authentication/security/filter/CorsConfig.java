package com.complisutra.authentication.security.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    private final long MAX_AGE_SECS = 3600;

    @Value("${complisutra.app.cors.allowedOrigins}")
    private String[] allowedOrigins;

    @Value("${complisutra.api.url}")
    private String[] apiPath;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping(apiPath+"/v1/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("HEAD", "OPTIONS", "GET", "POST", "PUT", "PATCH", "DELETE")
                .allowedHeaders("*")
                .maxAge(MAX_AGE_SECS);
    }
}