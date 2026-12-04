package com.mycompany.qa.api.clients;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;

import com.mycompany.qa.api.config.ApiFrameworkProperties;
import com.mycompany.qa.auth.AuthenticationStrategy;
import com.mycompany.qa.diagnostics.DiagnosticCollector;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public abstract class BaseApiClient {

	private final ApiFrameworkProperties properties;
	private final AuthenticationStrategy<RequestSpecBuilder> authentication;
	private final DiagnosticCollector diagnosticCollector;
	private final RestAssuredConfig restAssuredConfig;

	protected BaseApiClient(
			ApiFrameworkProperties properties,
			AuthenticationStrategy<RequestSpecBuilder> authentication,
			DiagnosticCollector diagnosticCollector) {

		this.properties = properties;
		this.authentication = authentication;
		this.diagnosticCollector = diagnosticCollector;

		this.restAssuredConfig =
				RestAssuredConfig.config()
						.httpClient(
								HttpClientConfig.httpClientConfig()
										.setParam(
												"http.connection.timeout",
												properties.getConnectionTimeout())
										.setParam(
												"http.socket.timeout",
												properties.getResponseTimeout()));
	}

	protected RequestSpecification request() {

		RequestSpecBuilder builder = new RequestSpecBuilder()
				.setBaseUri(properties.getBaseUrl())
				.setContentType(ContentType.JSON)
				.setAccept(ContentType.JSON);

		if (authentication != null) {
			authentication.apply(builder);
		}

		return RestAssured.given()
				.spec(builder.build())
				.config(restAssuredConfig);
	}

	/**
	 * Executes GET requests with configurable retry handling.
	 */
	protected Response executeGet(Supplier<Response> request) {
		return executeWithRetry(request);
	}

	/**
	 * Executes POST requests without automatic retries.
	 */
	protected Response executePost(
			String endpoint,
			Object payload) {

		return request()
				.body(payload)
				.post(endpoint);
	}

	/**
	 * Executes a request with bounded retries for configured HTTP statuses.
	 */
	protected Response executeWithRetry(Supplier<Response> request) {

		ApiFrameworkProperties.Retry retry = properties.getRetry();

		int maxAttempts = retry.isEnabled()
				? Math.max(1, retry.getMaxAttempts())
				: 1;

		Response response = null;

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {

			response = request.get();

			if (!retry.isEnabled()
					|| !retry.getStatusCodes().contains(response.statusCode())
					|| attempt == maxAttempts) {

				return response;
			}

			waitBeforeRetry(attempt, response, retry);
		}

		return response;
	}

	private void waitBeforeRetry(
			int attempt,
			Response response,
			ApiFrameworkProperties.Retry retry) {

		long exponentialDelay =
				(long) (retry.getInitialDelayMs()
						* Math.pow(retry.getMultiplier(), attempt - 1));

		long delay = Math.min(
				exponentialDelay,
				retry.getMaxDelayMs());

		if (response.statusCode() == 429) {
			delay = Math.min(
					getRetryAfterDelay(response, delay),
					retry.getMaxDelayMs());
		}

		try {
			Thread.sleep(Math.max(0, delay));

		} catch (InterruptedException exception) {

			Thread.currentThread().interrupt();

			throw new IllegalStateException(
					"Interrupted while waiting to retry API request",
					exception);
		}
	}

	private long getRetryAfterDelay(
			Response response,
			long defaultDelay) {

		String retryAfter = response.getHeader("Retry-After");

		if (retryAfter == null || retryAfter.isBlank()) {
			return defaultDelay;
		}

		try {
			return Long.parseLong(retryAfter.trim()) * 1000;

		} catch (NumberFormatException ignored) {
			// Retry-After may contain an HTTP date.
		}

		try {
			Date retryDate = Date.from(
					ZonedDateTime.parse(
									retryAfter,
									DateTimeFormatter.RFC_1123_DATE_TIME)
							.toInstant());

			return Math.max(
					0,
					retryDate.getTime() - System.currentTimeMillis());

		} catch (Exception ignored) {
			return defaultDelay;
		}
	}
}