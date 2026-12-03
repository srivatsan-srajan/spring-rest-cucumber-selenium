package com.mycompany.qa.api.clients;

import static io.restassured.RestAssured.given;


import com.mycompany.qa.auth.AuthenticationStrategy;
import com.mycompany.qa.diagnostics.DiagnosticCollector;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public abstract class BaseApiClient {

	private final RequestSpecification requestSpecification;

	protected BaseApiClient(
			String baseUrl,
			AuthenticationStrategy<RequestSpecBuilder> authentication,
			DiagnosticCollector diagnosticCollector) {

		if (baseUrl == null || baseUrl.isBlank()) {
			throw new IllegalArgumentException("Base URL must not be blank");
		}

		if (authentication == null) {
			throw new IllegalArgumentException(
					"Authentication strategy cannot be null");
		}

		if (diagnosticCollector == null) {
			throw new IllegalArgumentException(
					"Diagnostic collector cannot be null");
		}

		RequestSpecBuilder builder = new RequestSpecBuilder()
				.setBaseUri(baseUrl)
				.setContentType(ContentType.JSON)
				.setAccept(ContentType.JSON);

		authentication.apply(builder);

		builder.addFilter(new ApiLoggingFilter(diagnosticCollector));

		requestSpecification = builder.build();
	}

	protected RequestSpecification request() {
		return given().spec(requestSpecification);
	}
}