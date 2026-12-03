package com.mycompany.qa.ui.driver;

import com.mycompany.qa.driver.DriverFactory;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component("edge")
public class EdgeDriverFactory implements DriverFactory<WebDriver, Boolean> {

	private static final Logger log =
			LoggerFactory.getLogger(EdgeDriverFactory.class);

	@Override
	public WebDriver createDriver(Boolean headless) {

		EdgeOptions options = new EdgeOptions();

		if (headless) {
			options.addArguments("--headless=new");
		}

		log.info("Starting Edge browser (headless: {})", headless);

		WebDriver driver = new EdgeDriver(options);

		log.info("Edge browser started successfully");

		return driver;
	}
}