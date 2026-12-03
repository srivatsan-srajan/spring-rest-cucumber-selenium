package com.mycompany.qa.api.contract;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.databind.ObjectMapper;

final class ContractTestSupport {

    private static final ApiContractValidator VALIDATOR =
            new ApiContractValidator(new ObjectMapper());

    private ContractTestSupport() {
    }

    static ApiContractValidator validator() {
        return VALIDATOR;
    }

    static String loadFixture(String path) throws IOException {

        try (InputStream input = ContractTestSupport.class
                .getClassLoader()
                .getResourceAsStream(path)) {

            if (input == null) {
                throw new IllegalArgumentException(
                        "Fixture not found: " + path);
            }

            return new String(input.readAllBytes(),
                    StandardCharsets.UTF_8);
        }
    }
}