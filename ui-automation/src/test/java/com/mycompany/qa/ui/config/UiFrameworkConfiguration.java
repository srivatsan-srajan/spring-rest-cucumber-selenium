package com.mycompany.qa.ui.config;

import com.mycompany.qa.driver.DriverFactory;
import com.mycompany.qa.driver.DriverOptions;
import com.mycompany.qa.ui.driver.DriverFactoryRegistry;

import org.openqa.selenium.WebDriver;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.cucumber.spring.ScenarioScope;

@Configuration
@EnableConfigurationProperties(UiFrameworkProperties.class)
public class UiFrameworkConfiguration {

    @Bean(destroyMethod = "")
    @ScenarioScope
    public WebDriver webDriver(
            DriverFactoryRegistry registry,
            UiFrameworkProperties properties) {

        DriverFactory<WebDriver, DriverOptions> factory =
                registry.getFactory(properties.getBrowser());


        DriverOptions options =
                DriverOptions.local(properties.isHeadless());

        WebDriver driver = factory.createDriver(options);

        if (!properties.isHeadless()) {
            driver.manage().window().maximize();
        }

        return driver;
    }
}