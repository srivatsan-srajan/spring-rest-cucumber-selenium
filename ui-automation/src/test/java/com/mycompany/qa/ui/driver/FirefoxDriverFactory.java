package com.mycompany.qa.ui.driver;

import com.mycompany.qa.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("firefox")
public class FirefoxDriverFactory implements DriverFactory<WebDriver, Boolean> {

	private static final Logger log =
			LoggerFactory.getLogger(FirefoxDriverFactory.class);

	@Override
	public WebDriver createDriver(Boolean headless) {

		FirefoxOptions options = new FirefoxOptions();

		if (headless) {
			options.addArguments("-headless");
		}

		log.info("Starting Firefox browser (headless: {})", headless);

		WebDriver driver = new FirefoxDriver(options);

		log.info("Firefox browser started successfully");

		return driver;
	}
}