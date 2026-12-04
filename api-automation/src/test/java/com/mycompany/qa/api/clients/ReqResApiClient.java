package com.mycompany.qa.api.clients;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.mycompany.qa.api.config.ApiFrameworkProperties;
import com.mycompany.qa.api.payloads.CreateUserRequest;
import com.mycompany.qa.api.payloads.LoginPayload;
import com.mycompany.qa.auth.AuthenticationStrategy;
import com.mycompany.qa.diagnostics.DiagnosticCollector;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;

@Component
@Profile("api")
public class ReqResApiClient extends BaseApiClient {

	private static final String USERS_ENDPOINT = "/api/users";
	private static final String LOGIN_ENDPOINT = "/api/login";

	public ReqResApiClient(
			ApiFrameworkProperties properties,
			AuthenticationStrategy<RequestSpecBuilder> authentication,
			DiagnosticCollector diagnosticCollector) {

		super(
				properties,
				authentication,
				diagnosticCollector);
	}

	public Response getUsersByPage(int page) {

		return executeGet(() ->
				request()
						.queryParam("page", page)
						.get(USERS_ENDPOINT));
	}

	public Response getUserById(int userId) {

		return executeGet(() ->
				request()
						.pathParam("id", userId)
						.get(USERS_ENDPOINT + "/{id}"));
	}

	public Response createUser(CreateUserRequest user) {

		return executePost(USERS_ENDPOINT, user);
	}

	public Response login(LoginPayload login) {

		return executePost(LOGIN_ENDPOINT, login);
	}

	public Response getUsersWithDelay(
			int delayInSeconds,
			int page) {

		return executeGet(() ->
				request()
						.queryParam("delay", delayInSeconds)
						.queryParam("page", page)
						.get(USERS_ENDPOINT));
	}
}