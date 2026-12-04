package com.mycompany.qa.ui.driver;

import java.util.Map;

import com.mycompany.qa.driver.DriverFactory;
import com.mycompany.qa.driver.DriverOptions;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class DriverFactoryRegistry {

	private static final Logger log =
			LoggerFactory.getLogger(DriverFactoryRegistry.class);

	private final Map<String, DriverFactory<WebDriver, DriverOptions>> factories;

	public DriverFactoryRegistry(
			Map<String, DriverFactory<WebDriver, DriverOptions>> factories) {
		this.factories = Map.copyOf(factories);
	}

	public DriverFactory<WebDriver, DriverOptions> getFactory(String browser) {

		if (browser == null || browser.isBlank()) {
			throw new IllegalArgumentException(
					"Browser must be specified");
		}

		String browserName = browser.trim().toLowerCase();

		DriverFactory<WebDriver, DriverOptions> factory =
				factories.get(browserName);

		if (factory == null) {
			throw new IllegalArgumentException(
					"Unsupported browser: " + browser);
		}

		log.info("Selected browser factory: {}", browserName);

		return factory;
	}
}