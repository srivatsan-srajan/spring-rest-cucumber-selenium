package com.mycompany.qa.ui.driver;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

import com.mycompany.qa.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("chrome")
public class ChromeDriverFactory implements DriverFactory<WebDriver, Boolean> {

	private static final Logger log =
			LoggerFactory.getLogger(ChromeDriverFactory.class);

	@Override
	public WebDriver createDriver(Boolean headless) {

		ChromeOptions options = new ChromeOptions();

		Map<String, Object> preferences = new HashMap<>();
		preferences.put("credentials_enable_service", false);
		preferences.put("profile.password_manager_enabled", false);
		preferences.put("profile.password_manager_leak_detection", false);

		options.setExperimentalOption("prefs", preferences);

		LoggingPreferences logs = new LoggingPreferences();
		logs.enable(LogType.BROWSER, Level.ALL);

		options.setCapability("goog:loggingPrefs", logs);

		if (headless) {
			options.addArguments("--headless=new");
		}

		log.info("Starting Chrome browser (headless: {})", headless);

		WebDriver driver = new ChromeDriver(options);

		log.info("Chrome browser started successfully");

		return driver;
	}
}