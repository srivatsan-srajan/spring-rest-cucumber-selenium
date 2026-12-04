package com.mycompany.qa.api.stepdef;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.qa.api.context.ApiScenarioContext;
import com.mycompany.qa.api.modules.ReqResModule;
import com.mycompany.qa.api.payloads.CreateUserRequest;
import com.mycompany.qa.api.payloads.LoginPayload;
import com.mycompany.qa.api.payloads.UserPayload;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ApiTestSteps {

	private final ApiScenarioContext context;
	private final ReqResModule reqResModule;

	private final ObjectMapper objectMapper;

	public ApiTestSteps(
			ApiScenarioContext context,
			ReqResModule reqResModule,
			ObjectMapper objectMapper) {

		this.context = context;
		this.reqResModule = reqResModule;
		this.objectMapper = objectMapper;
	}

	private void assertNotBlank(String value, String message) {
		assertNotNull(value, message);
		assertFalse(value.isBlank(), message);
	}

	@Given("I get the default list of users for on 1st page")
	public void getDefaultListOfUsers() {

		var userList = reqResModule.getUsersOnPage(1);

		assertNotNull(userList);
		assertNotNull(userList.getData());

		context.setUserList(userList);
		context.setExpectedTotalUsers(userList.getTotal());
	}

	@When("I get the list of all users within every page")
	public void getAllUsers() {

		context.setUserList(
				reqResModule.getAllUsers(context.getUserList()));
	}

	@Then("I should see total users count equals the number of user ids")
	public void verifyTotalUserCount() {

		var userList = context.getUserList();

		assertNotNull(userList, "User list should be available");
		assertNotNull(userList.getData(), "User data should be available");

		assertEquals(
				context.getExpectedTotalUsers(),
				userList.getData().size(),
				"Total users count does not match the number of retrieved users");

		for (UserPayload user : userList.getData()) {

			assertNotNull(user, "User record should not be null");

			assertTrue(
					user.getId() > 0,
					"User ID should be positive");

			assertNotBlank(user.getEmail(), "User email should not be blank");
			assertNotBlank(user.getFirstName(), "User first name should not be blank");
			assertNotBlank(user.getLastName(), "User last name should not be blank");
		}
	}

	@When("I make a search for user {int}")
	public void getUserById(int userId) {

		context.setResponse(
				reqResModule.getUserById(userId));
	}

	@Then("I should see the following user data")
	public void verifyRetrievedUserData(DataTable dataTable) {

		var response = context.getResponse();

		assertNotNull(response);
		assertEquals(200, response.statusCode());

		UserPayload actualUser =
				response.jsonPath().getObject("data", UserPayload.class);

		assertNotNull(
				actualUser,
				"User data should be present in response");

		assertTrue(actualUser.getId() > 0);

		assertNotBlank(actualUser.getEmail(), "User email should not be blank");
		assertNotBlank(actualUser.getFirstName(), "User first name should not be blank");
		assertNotBlank(actualUser.getLastName(), "User last name should not be blank");
		assertNotBlank(actualUser.getAvatar(), "User avatar should not be blank");

		Map<String, String> expected =
				dataTable.asMaps().get(0);

		assertEquals(
				expected.get("first_name"),
				actualUser.getFirstName());

		assertEquals(
				expected.get("email"),
				actualUser.getEmail());
	}

	@Then("I receive error code {int} in response")
	@Then("I should get a response code of {int}")
	public void verifyResponseStatus(int expectedStatus) {

		Response response = context.getResponse();

		assertNotNull(
				response,
				"API response should be available");

		assertEquals(
				expectedStatus,
				response.statusCode(),
				"Unexpected HTTP response status");

		if (expectedStatus == 404) {
			assertTrue(
					response.jsonPath().get("data") == null,
					"A non-existing user should not return user data");
		}
	}

	@Given("I create a user with following {string} {string}")
	public void createNewUser(String name, String job) {

		context.setResponse(
				reqResModule.createUser(
						new CreateUserRequest(name, job)));
	}

	@Then("response should contain the following data")
	public void verifyCreatedUser(DataTable dataTable) {

		Response response = context.getResponse();

		assertNotNull(response, "Create user response should be available");
		assertEquals(201, response.statusCode(),
				"Unexpected create user response status");

		UserPayload createdUser = response.as(UserPayload.class);

		assertNotNull(
				createdUser,
				"Created user response should be available");

		Map<String, String> expected =
				dataTable.asMaps().get(0);

		List<String> fields = dataTable.row(0);

		Map<String, Object> actual =
				objectMapper.convertValue(
						createdUser,
						new TypeReference<Map<String, Object>>() {
						});

		for (String field : fields) {

			assertTrue(
					actual.containsKey(field),
					"Response does not contain field: " + field);

			Object actualValue = actual.get(field);
			String expectedValue = expected.get(field);

			if (expectedValue != null && !expectedValue.isBlank()) {

				assertEquals(
						expectedValue,
						String.valueOf(actualValue),
						"Mismatch in field: " + field);

			} else {

				assertNotNull(
						actualValue,
						"Field should not be null: " + field);

				assertFalse(
						String.valueOf(actualValue).isBlank(),
						"Field should not be empty: " + field);
			}
		}

		assertTrue(
				createdUser.getId() > 0,
				"Created user ID should be positive");

		assertNotBlank(createdUser.getCreatedAt(), "Created timestamp should not be blank");
	}

	@Given("I wait for the user list to load with a delay of {int} seconds")
	public void waitForUserLoad(int delayInSeconds) {

		int page = 1;

		long startTime = System.nanoTime();

		var delayedResponse =
				reqResModule.getUsersWithDelay(delayInSeconds, page);

		long elapsedTimeMillis =
				(System.nanoTime() - startTime) / 1_000_000;

		context.setResponseTimeMillis(elapsedTimeMillis);
		context.setDelayedUsers(delayedResponse.getData());
	}

	@Then("the response should take at least {int} seconds")
	public void verifyResponseTime(int expectedDelaySeconds) {

		assertTrue(
				context.getResponseTimeMillis()
						>= expectedDelaySeconds * 1000L,
				"Response took less time than expected. Actual: "
						+ context.getResponseTimeMillis()
						+ " ms");
	}

	@Then("I should see that every user has a unique id")
	public void verifyUniqueIdForUsers() {

		List<UserPayload> delayedUsers =
				context.getDelayedUsers();

		assertNotNull(
				delayedUsers,
				"Delayed user list should be available");

		assertFalse(
				delayedUsers.isEmpty(),
				"Delayed user list should not be empty");

		Set<Integer> userIds = new HashSet<>();

		for (UserPayload user : delayedUsers) {

			assertNotNull(user);

			assertTrue(
					user.getId() > 0,
					"User ID should be positive");

			assertTrue(
					userIds.add(user.getId()),
					"Duplicate user ID found: " + user.getId());
		}
	}

	@Given("I login successfully with the following data")
	@Given("I login unsuccessfully with the following data")
	public void loginWithData(DataTable dataTable) {

		Map<String, String> credentials =
				dataTable.asMaps().get(0);

		LoginPayload payload = new LoginPayload(
				credentials.get("Email"),
				credentials.get("Password"));

		context.setResponse(reqResModule.login(payload));
	}

	@Then("I should receive an authentication token")
	public void verifyAuthenticationToken() {

		assertNotNull(context.getResponse());

		String token =
				context.getResponse().jsonPath().getString("token");

		assertNotBlank(token, "Authentication token should be present and not empty");
	}

	@Then("I should see the following response message {string}")
	public void verifyLoginError(String expectedError) {

		assertNotNull(context.getResponse());

		String actualError =
				context.getResponse().jsonPath().getString("error");

		assertEquals(
				expectedError,
				actualError,
				"Unexpected login error message");
	}
}