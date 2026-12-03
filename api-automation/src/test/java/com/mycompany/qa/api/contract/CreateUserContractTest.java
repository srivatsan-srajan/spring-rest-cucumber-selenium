package com.mycompany.qa.api.contract;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;

class CreateUserContractTest {

    private static final String FIXTURE =
            "contract/response/create-user-response.json";

    private static final String SCHEMA =
            "contract/schema/create-user-schema.json";

    private final ApiContractValidator validator = ContractTestSupport.validator();

    @Test
    void shouldValidateCreateUserResponseContract() throws IOException {

        String response = ContractTestSupport.loadFixture(FIXTURE);

        validator.validateJson(response, SCHEMA);
    }

    @Test
    void shouldRejectResponseWithMissingRequiredField() {

        String invalidResponse = """
                {
                  "name": "morpheus",
                  "job": "leader",
                  "id": "123"
                }
                """;

        assertThrows(AssertionError.class,
                () -> validator.validateJson(invalidResponse, SCHEMA));
    }

    @Test
    void shouldRejectResponseWithIncorrectFieldType() {

        String invalidResponse = """
                {
                  "name": "morpheus",
                  "job": "leader",
                  "id": 123,
                  "createdAt": "2026-11-28T15:30:00.000Z"
                }
                """;

        assertThrows(AssertionError.class,
                () -> validator.validateJson(invalidResponse, SCHEMA));
    }
}