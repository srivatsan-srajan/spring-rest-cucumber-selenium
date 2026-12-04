package com.mycompany.qa.api.contract;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import com.mycompany.qa.api.business.PaginationCalculator;
import com.mycompany.qa.api.business.UserPaginationService;
import com.mycompany.qa.api.modules.ReqResModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mycompany.qa.api.clients.ReqResApiClient;
import com.mycompany.qa.api.payloads.CreateUserRequest;

class ReqResModuleContractTest {

    private ReqResApiClient apiClient;
    private ReqResModule reqResModule;

    @BeforeEach
    void setUp() {

        apiClient = mock(ReqResApiClient.class);

        reqResModule = new ReqResModule(
                apiClient,
                ContractTestSupport.validator(),
                new UserPaginationService(new PaginationCalculator()));
    }

    @Test
    void shouldRejectCreateUserRequestWithBlankName() {

        CreateUserRequest request =
                new CreateUserRequest("", "Manager");

        assertThrows(
                AssertionError.class,
                () -> reqResModule.createUser(request));

        verifyNoInteractions(apiClient);
    }

    @Test
    void shouldRejectCreateUserRequestWithBlankJob() {

        CreateUserRequest request =
                new CreateUserRequest("Peter", "");

        assertThrows(
                AssertionError.class,
                () -> reqResModule.createUser(request));

        verifyNoInteractions(apiClient);
    }
}