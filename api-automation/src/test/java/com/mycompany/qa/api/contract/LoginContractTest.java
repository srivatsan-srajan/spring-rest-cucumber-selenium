package com.mycompany.qa.api.contract;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;

class LoginContractTest {

    private static final String SUCCESS_FIXTURE =
            "contract/response/login-success-response.json";

    private static final String SUCCESS_SCHEMA =
            "contract/schema/login-success-schema.json";

    private static final String ERROR_FIXTURE =
            "contract/response/login-error-response.json";

    private static final String ERROR_SCHEMA =
            "contract/schema/login-error-schema.json";

    private final ApiContractValidator validator = ContractTestSupport.validator();

    @Test
    void shouldValidateSuccessfulLoginResponse() throws IOException {

        String response = ContractTestSupport.loadFixture(SUCCESS_FIXTURE);

        validator.validateJson(response, SUCCESS_SCHEMA);
    }

    @Test
    void shouldRejectSuccessfulLoginWithoutToken() {

        String invalidResponse = """
                {
                  "user": "morpheus"
                }
                """;

        assertThrows(AssertionError.class,
                () -> validator.validateJson(invalidResponse, SUCCESS_SCHEMA));
    }

    @Test
    void shouldValidateFailedLoginResponse() throws IOException {

        String response = ContractTestSupport.loadFixture(ERROR_FIXTURE);

        validator.validateJson(response, ERROR_SCHEMA);
    }

    @Test
    void shouldRejectFailedLoginWithoutErrorMessage() {

        String invalidResponse = """
                {
                  "message": "Authentication failed"
                }
                """;

        assertThrows(AssertionError.class,
                () -> validator.validateJson(invalidResponse, ERROR_SCHEMA));
    }
}