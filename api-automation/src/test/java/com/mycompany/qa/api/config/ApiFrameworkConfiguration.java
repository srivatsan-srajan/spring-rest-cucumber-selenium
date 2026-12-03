package com.mycompany.qa.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.qa.api.auth.ApiKeyAuthentication;

import com.mycompany.qa.auth.AuthenticationStrategy;
import io.restassured.builder.RequestSpecBuilder;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("api")
@EnableConfigurationProperties(ApiFrameworkProperties.class)
public class ApiFrameworkConfiguration {

    @Bean
    public AuthenticationStrategy<RequestSpecBuilder> reqResAuthentication(
            ApiFrameworkProperties properties) {

        return new ApiKeyAuthentication(
                properties.getApiKeyHeader(),
                properties.getApiKey());
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}