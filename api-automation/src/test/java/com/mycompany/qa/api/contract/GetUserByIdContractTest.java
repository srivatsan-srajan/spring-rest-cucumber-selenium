package com.mycompany.qa.api.contract;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;

import org.junit.jupiter.api.Test;


class GetUserByIdContractTest {

    private static final String FIXTURE =
            "contract/response/single-user-response.json";

    private static final String SCHEMA =
            "contract/schema/single-user-schema.json";

    private final ApiContractValidator validator = ContractTestSupport.validator();


    @Test
    void shouldValidateSingleUserResponseContract() throws IOException {

        String response = ContractTestSupport.loadFixture(FIXTURE);

        validator.validateJson(response, SCHEMA);
    }

    @Test
    void shouldRejectResponseWithMissingRequiredField() {

        String invalidResponse = """
                {
                  "data": {
                    "id": 2,
                    "first_name": "Janet",
                    "last_name": "Weaver",
                    "avatar": "https://reqres.in/img/faces/2-image.jpg"
                  }
                }
                """;

        assertThrows(AssertionError.class,
                () -> validator.validateJson(invalidResponse, SCHEMA));
    }

    @Test
    void shouldRejectResponseWithIncorrectFieldType() {

        String invalidResponse = """
                {
                  "data": {
                    "id": "2",
                    "email": "janet.weaver@reqres.in",
                    "first_name": "Janet",
                    "last_name": "Weaver",
                    "avatar": "https://reqres.in/img/faces/2-image.jpg"
                  }
                }
                """;

        assertThrows(AssertionError.class,
                () -> validator.validateJson(invalidResponse, SCHEMA));
    }
}