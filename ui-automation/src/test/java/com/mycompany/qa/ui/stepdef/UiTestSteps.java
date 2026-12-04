package com.mycompany.qa.ui.stepdef;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.WebDriver;

import com.mycompany.qa.ui.business.PricingCalculator;
import com.mycompany.qa.ui.config.UiFrameworkProperties;
import com.mycompany.qa.ui.context.UiScenarioContext;
import com.mycompany.qa.ui.pages.CartPage;
import com.mycompany.qa.ui.pages.CheckoutPage;
import com.mycompany.qa.ui.pages.LoginPage;
import com.mycompany.qa.ui.pages.ProductsPage;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class UiTestSteps {

	private final UiScenarioContext context;
	private final UiFrameworkProperties properties;
	private final WebDriver driver;

	private final LoginPage loginPage;
	private final ProductsPage productsPage;
	private final CartPage cartPage;
	private final CheckoutPage checkoutPage;

	private final PricingCalculator pricingCalculator;

	public UiTestSteps(
			UiScenarioContext context,
			UiFrameworkProperties properties,
			WebDriver driver,
			LoginPage loginPage,
			ProductsPage productsPage,
			CartPage cartPage,
			CheckoutPage checkoutPage,
			PricingCalculator pricingCalculator) {

		this.context = context;
		this.properties = properties;
		this.driver = driver;
		this.loginPage = loginPage;
		this.productsPage = productsPage;
		this.cartPage = cartPage;
		this.checkoutPage = checkoutPage;
		this.pricingCalculator = pricingCalculator;
	}

	@Given("I am on the home page")
	public void navigateToHomePage() {
		driver.get(properties.getBaseUrl());
	}

	@Given("I login in with the following details")
	public void login(DataTable dataTable) {

		Map<String, String> credentials = dataTable.asMaps().get(0);

		loginPage.performLogin(
				credentials.get("userName"),
				credentials.get("Password"));
	}

	@When("I login with username {string} and password {string}")
	public void loginWithCredentials(String username, String password) {
		loginPage.performLogin(username, password);
	}

	@Then("I should see the login error {string}")
	public void verifyLoginError(String expectedError) {
		assertEquals(
				expectedError,
				loginPage.getLoginError(),
				"Unexpected login error message");
	}

	@Then("I should remain on the login page")
	public void verifyLoginPageDisplayed() {
		assertTrue(
				loginPage.isLoginPageDisplayed(),
				"User should remain on the login page");
	}

	@Given("I add the following items to the basket")
	public void addItemsToBasket(DataTable dataTable) {

		List<Map<String, String>> products = dataTable.asMaps();

		assertFalse(
				products.isEmpty(),
				"At least one product must be provided");

		context.getSelectedProducts().clear();
		context.getExpectedProductPrices().clear();

		for (Map<String, String> product : products) {

			String productName = product.get("Product Name");
			String price = product.get("Expected Price");

			assertNotNull(productName, "Product Name cannot be null");
			assertFalse(productName.isBlank(), "Product Name cannot be empty");

			assertNotNull(price, "Expected Price cannot be null");
			assertFalse(price.isBlank(), "Expected Price cannot be empty");

			BigDecimal expectedPrice = new BigDecimal(price);

			context.getSelectedProducts().add(productName);
			context.getExpectedProductPrices().put(productName, expectedPrice);

			productsPage.addProductToCart(productName);
		}
	}

	@Then("I should see {int} items added to the shopping cart")
	public void verifyShoppingCartCount(int expectedCount) {
		assertEquals(
				expectedCount,
				cartPage.waitForCartItemCount(expectedCount),
				"Shopping cart count does not match the expected count");
	}

	@Given("I click on the shopping cart")
	public void openShoppingCart() {
		productsPage.openShoppingCart();
	}

	@Given("I verify that the QTY count for each item should be {int}")
	public void verifyItemQuantities(int expectedQuantity) {

		for (String product : context.getSelectedProducts()) {
			assertEquals(
					expectedQuantity,
					cartPage.getProductQuantity(product),
					"Incorrect quantity for product: " + product);
		}
	}

	@Given("I remove the following item:")
	public void removeItem(DataTable dataTable) {

		List<String> products = dataTable.asList();

		for (String product : products) {

			assertTrue(
					context.getSelectedProducts().contains(product),
					"Product was not selected: " + product);

			cartPage.removeProduct(product);
			context.getSelectedProducts().remove(product);
			context.getExpectedProductPrices().remove(product);
		}
	}

	@Then("I should see the following products in the shopping cart:")
	public void verifyProductsInShoppingCart(DataTable dataTable) {

		List<String> expectedProducts = dataTable.asList();
		List<String> actualProducts = cartPage.getProductNames();

		assertEquals(
				expectedProducts,
				actualProducts,
				"Products in the shopping cart do not match the expected products");
	}

	@Given("I click on the CHECKOUT button")
	public void clickCheckout() {
		cartPage.checkout();
	}

	@Given("I type {string} for First Name")
	public void enterFirstName(String firstName) {
		checkoutPage.enterFirstName(firstName);
	}

	@Given("I type {string} for Last Name")
	public void enterLastName(String lastName) {
		checkoutPage.enterLastName(lastName);
	}

	@Given("I type {string} for ZIP\\/Postal Code")
	public void enterPostalCode(String postalCode) {
		checkoutPage.enterPostalCode(postalCode);
	}

	@When("I click on the CONTINUE button")
	public void continueToOverview() {
		checkoutPage.continueToOverview();
	}

	@When("I submit the checkout information")
	public void submitCheckoutInformation() {
		checkoutPage.submitInformation();
	}

	@Then("I should see the checkout error {string}")
	public void verifyCheckoutError(String expectedError) {
		assertEquals(
				expectedError,
				checkoutPage.getCheckoutError(),
				"Unexpected checkout validation message");
	}

	@Then("I should remain on the checkout information page")
	public void verifyCheckoutInformationPage() {
		assertTrue(
				checkoutPage.isCheckoutInformationPageDisplayed(),
				"User should remain on the checkout information page");
	}

	@Then("Item total will be equal to the total of items on the list")
	public void verifyItemSubtotal() {

		Map<String, BigDecimal> expectedPrices =
				context.getExpectedProductPrices();

		Map<String, BigDecimal> actualPrices =
				checkoutPage.getDisplayedProductPrices();

		assertEquals(
				expectedPrices.keySet(),
				actualPrices.keySet(),
				"Checkout products do not match the expected products");

		for (Map.Entry<String, BigDecimal> entry : expectedPrices.entrySet()) {

			String productName = entry.getKey();
			BigDecimal expectedPrice = entry.getValue();
			BigDecimal actualPrice = actualPrices.get(productName);

			assertNotNull(actualPrice, "Missing displayed price for: " + productName);

			assertTrue(
					expectedPrice.compareTo(actualPrice) == 0,
					"Incorrect price for product: " + productName
							+ " Expected: " + expectedPrice
							+ " Actual: " + actualPrice);
		}

		BigDecimal expectedSubtotal =
				pricingCalculator.calculateSubtotal(
						expectedPrices.values().stream().toList());

		context.setExpectedSubtotal(expectedSubtotal);

		BigDecimal actualSubtotal = checkoutPage.getItemSubtotal();

		assertTrue(
				expectedSubtotal.compareTo(actualSubtotal) == 0,
				"Checkout subtotal mismatch. Expected: "
						+ expectedSubtotal
						+ " Actual: "
						+ actualSubtotal);
	}

	@Then("a Tax rate of {int} % is applied to the total")
	public void verifyTaxRate(int expectedTaxRate) {

		BigDecimal expectedSubtotal = context.getExpectedSubtotal();

		BigDecimal expectedTax =
				pricingCalculator.calculateTax(
						expectedSubtotal,
						BigDecimal.valueOf(expectedTaxRate));

		BigDecimal expectedTotal =
				pricingCalculator.calculateTotal(
						expectedSubtotal,
						expectedTax);

		BigDecimal actualTax = checkoutPage.getTax();

		assertTrue(
				expectedTax.compareTo(actualTax) == 0,
				"Displayed tax mismatch. Expected: "
						+ expectedTax
						+ " Actual: "
						+ actualTax);

		BigDecimal actualTotal = checkoutPage.getTotal();

		assertTrue(
				expectedTotal.compareTo(actualTotal) == 0,
				"Displayed total mismatch. Expected: "
						+ expectedTotal
						+ " Actual: "
						+ actualTotal);
	}

	@When("the user finishes the checkout")
	public void completeCheckout() {
		checkoutPage.finishCheckout();
	}

	@Then("the order confirmation message should be {string}")
	public void verifyOrderConfirmation(String expectedMessage) {
		assertEquals(
				expectedMessage,
				checkoutPage.getConfirmationMessage());
	}

	@Then("the order dispatch message should be {string}")
	public void verifyOrderDispatchMessage(String expectedMessage) {
		assertEquals(
				expectedMessage,
				checkoutPage.getDispatchMessage());
	}
}
