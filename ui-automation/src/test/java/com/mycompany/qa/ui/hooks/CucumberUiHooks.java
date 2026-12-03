package com.mycompany.qa.ui.hooks;

import org.openqa.selenium.WebDriver;
import org.springframework.beans.factory.ObjectProvider;

import com.mycompany.qa.ui.diagnostics.UiDiagnosticContext;
import com.mycompany.qa.ui.diagnostics.UiDiagnostics;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class CucumberUiHooks {

	private final ObjectProvider<WebDriver> driverProvider;
	private final UiDiagnostics diagnostics;

	public CucumberUiHooks(
			ObjectProvider<WebDriver> driverProvider,
			UiDiagnostics diagnostics) {

		this.driverProvider = driverProvider;
		this.diagnostics = diagnostics;
	}

	@Before(value = "@ui", order = 0)
	public void setUp() {
		driverProvider.getObject();
	}

	@After(value = "@ui", order = 0)
	public void tearDown(Scenario scenario) {

		WebDriver driver = driverProvider.getIfAvailable();

		if (driver == null) {
			return;
		}

		try {
			if (scenario.isFailed()) {
				diagnostics.capture(
						new UiDiagnosticContext(driver, scenario));
			}
		} finally {
			driver.quit();
		}
	}
}