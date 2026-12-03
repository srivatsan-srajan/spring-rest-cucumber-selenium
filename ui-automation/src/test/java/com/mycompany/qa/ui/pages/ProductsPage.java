package com.mycompany.qa.ui.pages;

import com.mycompany.qa.ui.config.UiFrameworkProperties;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class ProductsPage extends BasePage {

	private final By shoppingCart = By.className("shopping_cart_link");
	private final By inventoryContainer = By.cssSelector("[data-test='inventory-container']");

	public ProductsPage(WebDriver driver, UiFrameworkProperties properties) {
		super(driver, properties);
	}

	public void addProductToCart(String productName) {
		click(ProductLocators.addToCartButton(productName));
	}

	public void openShoppingCart() {
		click(shoppingCart);
	}

	public boolean isDisplayed() {
		return visible(inventoryContainer).isDisplayed();
	}
}
