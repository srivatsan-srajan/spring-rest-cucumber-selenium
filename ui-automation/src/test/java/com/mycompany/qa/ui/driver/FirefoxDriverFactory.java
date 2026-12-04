package com.mycompany.qa.ui.driver;

import com.mycompany.qa.driver.DriverFactory;
import com.mycompany.qa.driver.DriverOptions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("firefox")
public class FirefoxDriverFactory implements DriverFactory<WebDriver, DriverOptions> {

	private static final Logger log =
			LoggerFactory.getLogger(FirefoxDriverFactory.class);

	@Override
	public WebDriver createDriver(DriverOptions driverOptions) {

		FirefoxOptions firefoxOptions = new FirefoxOptions();

		if (driverOptions.headless()) {
			firefoxOptions.addArguments("-headless");
		}

		log.info("Starting Firefox browser (headless: {})", driverOptions.headless());

		if(driverOptions.remote()){
			Objects.requireNonNull(
					driverOptions.remoteUrl(),
					"Remote URL must be provided for remote execution");

			log.info("Starting remote firefox browser at: {}",
					driverOptions.remoteUrl());

			WebDriver driver = new RemoteWebDriver(
					driverOptions.remoteUrl(),
					firefoxOptions);

			log.info("Remote firefox browser started successfully");

			return driver;
		}

		WebDriver driver = new FirefoxDriver(firefoxOptions);

		log.info("Firefox browser started successfully");

		return driver;
	}
}