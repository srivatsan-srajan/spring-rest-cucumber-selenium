package com.mycompany.qa.ui.driver;

import java.util.Map;

import com.mycompany.qa.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DriverFactoryRegistry {

	private static final Logger log =
			LoggerFactory.getLogger(DriverFactoryRegistry.class);

	private final Map<String, DriverFactory<WebDriver, Boolean>> factories;

	public DriverFactoryRegistry(
			Map<String, DriverFactory<WebDriver, Boolean>> factories) {
		this.factories = Map.copyOf(factories);
	}

	public DriverFactory<WebDriver, Boolean> getFactory(String browser) {

		if (browser == null || browser.isBlank()) {
			throw new IllegalArgumentException(
					"Browser must be specified");
		}

		String browserName = browser.trim().toLowerCase();

		DriverFactory<WebDriver, Boolean> factory =
				factories.get(browserName);

		if (factory == null) {
			throw new IllegalArgumentException(
					"Unsupported browser: " + browser);
		}

		log.info("Selected browser factory: {}", browserName);

		return factory;
	}
}