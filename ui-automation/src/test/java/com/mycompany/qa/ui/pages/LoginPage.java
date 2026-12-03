package com.mycompany.qa.ui.pages;

import com.mycompany.qa.ui.config.UiFrameworkProperties;
import io.cucumber.spring.ScenarioScope;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.springframework.stereotype.Component;

@Component
@ScenarioScope
public class LoginPage extends BasePage {

	private final By username = By.id("user-name");
	private final By password = By.id("password");
	private final By loginButton = By.id("login-button");
	private final By loginError = By.cssSelector("[data-test='error']");

	public LoginPage(WebDriver driver, UiFrameworkProperties properties) {
		super(driver, properties);
	}

	public void performLogin(String userName, String passwordValue) {
		visible(username).clear();
		type(username, userName);

		visible(password).clear();
		type(password, passwordValue);

		click(loginButton);
	}

	public String getLoginError() {
		return text(loginError);
	}

	public boolean isLoginPageDisplayed() {
		return visible(loginButton).isDisplayed();
	}
}
