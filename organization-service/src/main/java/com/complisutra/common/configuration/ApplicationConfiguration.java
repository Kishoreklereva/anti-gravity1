package com.complisutra.common.configuration;

import com.complisutra.authentication.security.filter.JwtAuthenticationFilter;
import io.swagger.v3.oas.models.parameters.Parameter;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.RestTemplate;

/**
 * @author payal bopche
 */


@Configuration
public class ApplicationConfiguration {

    @Value("${webservice.client.connection.timeout}")
    private int clientConnectionTimeout;

    @Value("${webservice.client.read.timeout}")
    private int clientReadTimeout;
    @Bean
    public BCryptPasswordEncoder encoder(){
        return new BCryptPasswordEncoder();
    }

    private SimpleClientHttpRequestFactory getClientHttpRequestFactory() {

        SimpleClientHttpRequestFactory clientHttpRequestFactory  = new SimpleClientHttpRequestFactory();
        clientHttpRequestFactory.setConnectTimeout(clientConnectionTimeout);
        clientHttpRequestFactory.setReadTimeout(clientReadTimeout);
        return clientHttpRequestFactory;
    }

    @Bean
    RestTemplate restTemplate(){
        return new RestTemplate(getClientHttpRequestFactory());
    }

}
