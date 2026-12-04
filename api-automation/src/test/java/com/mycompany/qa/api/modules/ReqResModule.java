package com.mycompany.qa.api.modules;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.mycompany.qa.api.business.UserPaginationService;
import com.mycompany.qa.api.clients.ReqResApiClient;
import com.mycompany.qa.api.config.ApiSchemas;
import com.mycompany.qa.api.contract.ApiContractValidator;
import com.mycompany.qa.api.payloads.CreateUserRequest;
import com.mycompany.qa.api.payloads.LoginPayload;
import com.mycompany.qa.api.payloads.UserListResponse;

import io.restassured.response.Response;

@Component
@Profile("api")
public class ReqResModule {

	private static final Logger logger =
			LoggerFactory.getLogger(ReqResModule.class);

	private final ReqResApiClient apiClient;
	private final ApiContractValidator contractValidator;
	private final UserPaginationService paginationService;

	public ReqResModule(
			ReqResApiClient apiClient,
			ApiContractValidator contractValidator,
			UserPaginationService paginationService) {

		this.apiClient = Objects.requireNonNull(apiClient);
		this.contractValidator = Objects.requireNonNull(contractValidator);
		this.paginationService = Objects.requireNonNull(paginationService);
	}

	public UserListResponse getUsersOnPage(int page) {

		if (page < 1) {
			throw new IllegalArgumentException(
					"Page number must be positive");
		}

		Response response = apiClient.getUsersByPage(page);

		validateSuccessfulResponse(
				response,
				200,
				ApiSchemas.USERS_LIST);

		return response.as(UserListResponse.class);
	}

	public UserListResponse getAllUsers(UserListResponse firstPage) {

		return paginationService.getAllUsers(
				firstPage,
				this::getUsersOnPage);
	}

	public Response getUserById(int userId) {

		if (userId <= 0) {
			throw new IllegalArgumentException(
					"User ID must be greater than zero");
		}

		Response response = apiClient.getUserById(userId);

		validateSuccessfulResponse(
				response,
				200,
				ApiSchemas.SINGLE_USER);

		return response;
	}

	public Response createUser(CreateUserRequest user) {

		Objects.requireNonNull(
				user,
				"Create user request cannot be null");

		contractValidator.validateRequest(
				user,
				ApiSchemas.CREATE_USER_REQUEST);

		Response response = apiClient.createUser(user);

		validateSuccessfulResponse(
				response,
				201,
				ApiSchemas.CREATE_USER);

		return response;
	}

	public Response login(LoginPayload login) {

		Objects.requireNonNull(
				login,
				"Login payload cannot be null");

		Response response = apiClient.login(login);

		switch (response.statusCode()) {
			case 200 -> contractValidator.validate(
					response,
					ApiSchemas.LOGIN_SUCCESS);

			case 400 -> contractValidator.validate(
					response,
					ApiSchemas.LOGIN_ERROR);

			default -> logger.debug(
					"No response schema configured for login status {}",
					response.statusCode());
		}

		return response;
	}

	public UserListResponse getUsersWithDelay(
			int delayInSeconds, int page) {

		if (delayInSeconds < 0 || page < 1) {
			throw new IllegalArgumentException(
					"Delay cannot be negative and page must be positive");
		}

		Response response =
				apiClient.getUsersWithDelay(delayInSeconds, page);

		validateSuccessfulResponse(
				response,
				200,
				ApiSchemas.USERS_LIST);

		return response.as(UserListResponse.class);
	}

	private void validateSuccessfulResponse(
			Response response,
			int successStatus,
			String schema) {

		if (response.statusCode() == successStatus) {
			contractValidator.validate(response, schema);
		}else{
			new AssertionError(
					"Expected status code: " + successStatus
							+ ", but received: " + response.statusCode()
							+ "\nResponse body: " + response.asString()
			);
		}
	}
}