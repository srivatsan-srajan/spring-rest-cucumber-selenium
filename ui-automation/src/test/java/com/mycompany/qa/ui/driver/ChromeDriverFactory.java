package com.mycompany.qa.ui.driver;

import java.sql.Driver;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;

import com.mycompany.qa.driver.DriverFactory;
import com.mycompany.qa.driver.DriverOptions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("chrome")
public class ChromeDriverFactory implements DriverFactory<WebDriver, DriverOptions> {

	private static final Logger log =
			LoggerFactory.getLogger(ChromeDriverFactory.class);
	private static final String HEADLESS_WINDOW_SIZE = "1920,1080";

	@Override
	public WebDriver createDriver(DriverOptions driverOptions) {

		ChromeOptions chromeOptions = new ChromeOptions();

		Map<String, Object> preferences = new HashMap<>();
		preferences.put("credentials_enable_service", false);
		preferences.put("profile.password_manager_enabled", false);
		preferences.put("profile.password_manager_leak_detection", false);

		chromeOptions.setExperimentalOption("prefs", preferences);

		LoggingPreferences logs = new LoggingPreferences();
		logs.enable(LogType.BROWSER, Level.ALL);

		chromeOptions.setCapability("goog:loggingPrefs", logs);

		if (driverOptions.headless()) {
			chromeOptions.addArguments("--headless=new");
			chromeOptions.addArguments("--window-size=" + HEADLESS_WINDOW_SIZE);
		}

		if(driverOptions.remote()){
			Objects.requireNonNull(
					driverOptions.remoteUrl(),
					"Remote URL must be provided for remote execution");

			log.info("Starting remote Chrome browser at: {}",
					driverOptions.remoteUrl());

			WebDriver driver = new RemoteWebDriver(
					driverOptions.remoteUrl(),
					chromeOptions);

			log.info("Remote Chrome browser started successfully");

			return driver;
		}

		log.info("Starting Chrome browser (headless: {})", driverOptions.headless());

		WebDriver driver = new ChromeDriver(chromeOptions);

		log.info("Chrome browser started successfully");

		return driver;
	}
}