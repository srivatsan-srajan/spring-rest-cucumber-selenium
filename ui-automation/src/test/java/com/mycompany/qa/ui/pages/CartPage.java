package com.mycompany.qa.ui.pages;

import com.mycompany.qa.ui.config.UiFrameworkProperties;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.By;
import java.util.List;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class CartPage extends BasePage {

	private final By checkoutButton = By.id("checkout");
	private final By cartBadge = By.className("shopping_cart_badge");
	private final By cartProductNames =
			By.cssSelector("[data-test='inventory-item-name']");

	public CartPage(WebDriver driver, UiFrameworkProperties properties) {
		super(driver, properties);
	}

	public int getProductQuantity(String productName) {
		return Integer.parseInt(visible(ProductLocators.itemQuantity(productName)).getText());
	}

	public void removeProduct(String productName) {
		click(ProductLocators.removeButton(productName));
		wait.until(ExpectedConditions.invisibilityOfElementLocated(ProductLocators.cartItem(productName)));
	}

	public int getCartItemCount() {
		List<WebElement> badges = driver.findElements(cartBadge);
		return badges.isEmpty() ? 0 : Integer.parseInt(badges.get(0).getText());
	}

	public int waitForCartItemCount(int expectedCount) {
		wait.until(d -> getCartItemCount() == expectedCount);
		return getCartItemCount();
	}

	public List<String> getProductNames() {
		return driver.findElements(cartProductNames)
				.stream()
				.map(WebElement::getText)
				.toList();
	}

	public void checkout() {
		click(checkoutButton);
	}

}
