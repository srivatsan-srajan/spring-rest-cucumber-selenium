package com.mycompany.qa.api.contract;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;


class GetUsersContractTest {

    private static final String SCHEMA =
            "contract/schema/users-list-schema.json";

    private final ApiContractValidator validator = ContractTestSupport.validator();

    @Test
    void shouldValidateGetUsersResponseContract() throws IOException {

        String response = ContractTestSupport.loadFixture(
                "contract/response/users-list-response.json");

        validator.validateJson(response, SCHEMA);
    }

    @Test
    void shouldRejectResponseWithMissingRequiredField() throws IOException {

        String response = ContractTestSupport.loadFixture(
                "contract/response/users-list-invalid-response.json");

        assertThrows(AssertionError.class,
                () -> validator.validateJson(response, SCHEMA));
    }
}