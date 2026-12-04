package com.mycompany.qa.ui.driver;

import com.mycompany.qa.driver.DriverFactory;
import com.mycompany.qa.driver.DriverOptions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("edge")
public class EdgeDriverFactory implements DriverFactory<WebDriver, DriverOptions> {

	private static final Logger log =
			LoggerFactory.getLogger(EdgeDriverFactory.class);

	@Override
	public WebDriver createDriver(DriverOptions driverOptions) {

		EdgeOptions edgeOptions = new EdgeOptions();

		if (driverOptions.headless()) {
			edgeOptions.addArguments("--headless=new");
		}

		log.info("Starting Edge browser (headless: {})", driverOptions.headless());

		if(driverOptions.remote()){
			Objects.requireNonNull(
					driverOptions.remoteUrl(),
					"Remote URL must be provided for remote execution");

			log.info("Starting remote edge browser at: {}",
					driverOptions.remoteUrl());

			WebDriver driver = new RemoteWebDriver(
					driverOptions.remoteUrl(),
					edgeOptions);

			log.info("Remote edge browser started successfully");

			return driver;
		}

		WebDriver driver = new EdgeDriver(edgeOptions);

		log.info("Edge browser started successfully");

		return driver;
	}
}