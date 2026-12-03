package com.mycompany.qa.api.auth;

import com.mycompany.qa.auth.AuthenticationStrategy;
import io.restassured.builder.RequestSpecBuilder;

public class ApiKeyAuthentication
		implements AuthenticationStrategy<RequestSpecBuilder> {

	private final String headerName;
	private final String apiKey;

	public ApiKeyAuthentication(String headerName, String apiKey) {
		if (headerName == null || headerName.isBlank()) {
			throw new IllegalArgumentException(
					"API key header name must not be blank");
		}

		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException(
					"API key must not be blank");
		}

		this.headerName = headerName;
		this.apiKey = apiKey;
	}

	@Override
	public void apply(RequestSpecBuilder builder) {
		builder.addHeader(headerName, apiKey);
	}
}