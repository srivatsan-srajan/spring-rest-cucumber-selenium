package com.mycompany.qa.api.contract;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import io.restassured.response.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@Component
@Profile("api")
public class ApiContractValidator {

    private static final Logger log =
            LoggerFactory.getLogger(ApiContractValidator.class);

    private final ObjectMapper objectMapper;

    public ApiContractValidator(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void validate(Response response, String schemaPath) {

        if (response == null) {
            throw new IllegalArgumentException(
                    "API response cannot be null");
        }

        validateJson(response.asString(), schemaPath);
    }

    public void validateRequest(Object request, String schemaPath) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "API request cannot be null");
        }

        try {
            String requestJson = objectMapper.writeValueAsString(request);
            validateJson(requestJson, schemaPath);

        } catch (IOException exception) {
            throw new IllegalArgumentException(
                    "Unable to serialize API request",
                    exception);
        }
    }

    public void validateJson(String json, String schemaPath) {

        if (json == null) {
            throw new IllegalArgumentException(
                    "JSON cannot be null");
        }

        validateSchemaPath(schemaPath);

        try {
            assertThat(json, matchesJsonSchemaInClasspath(schemaPath));

        } catch (AssertionError | RuntimeException e) {
            log.warn("JSON schema validation failed. Schema: {}", schemaPath);
            throw e;
        }
    }

    private void validateSchemaPath(String schemaPath) {

        if (schemaPath == null || schemaPath.isBlank()) {
            throw new IllegalArgumentException(
                    "Schema path cannot be null or blank");
        }
    }
}