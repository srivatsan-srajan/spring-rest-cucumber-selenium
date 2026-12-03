package com.mycompany.qa.ui.diagnostics;

import java.time.Instant;
import java.util.Map;

import com.mycompany.qa.diagnostics.DiagnosticCollector;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.scope.ScopedObject;
import org.springframework.stereotype.Component;

import com.mycompany.qa.diagnostics.DiagnosticArtifactCollector;
import com.mycompany.qa.diagnostics.DiagnosticEvent;
import com.mycompany.qa.diagnostics.DiagnosticSeverity;

import io.cucumber.java.Scenario;

@Component
public class UiDiagnostics
		implements DiagnosticArtifactCollector<UiDiagnosticContext> {

	private static final Logger logger =
			LoggerFactory.getLogger(UiDiagnostics.class);

	private final DiagnosticCollector diagnosticCollector;

	public UiDiagnostics(DiagnosticCollector diagnosticCollector) {
		this.diagnosticCollector = diagnosticCollector;
	}

	@Override
	public void capture(UiDiagnosticContext context) {

		WebDriver driver = getTargetDriver(context.driver());
		Scenario scenario = context.scenario();

		publishFailureEvent(scenario);
		captureScreenshot(driver, scenario);
		captureCurrentUrl(driver, scenario);
		captureBrowserConsole(driver, scenario);
	}

	private WebDriver getTargetDriver(WebDriver driver) {

		if (driver instanceof ScopedObject scopedObject) {
			return (WebDriver) scopedObject.getTargetObject();
		}

		return driver;
	}

	private void publishFailureEvent(Scenario scenario) {

		DiagnosticEvent event = new DiagnosticEvent(
				Instant.now(),
				scenario.getId(),
				"UI",
				DiagnosticSeverity.ERROR,
				"UI scenario failed",
				Map.of("scenarioName", scenario.getName()));

		diagnosticCollector.collect(event);
	}

	private void captureScreenshot(WebDriver driver, Scenario scenario) {
		try {
			byte[] screenshot =
					((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

			scenario.attach(screenshot, "image/png", "Failure Screenshot");

		} catch (Exception e) {
			logger.warn("Unable to capture failure screenshot", e);
		}
	}

	private void captureCurrentUrl(WebDriver driver, Scenario scenario) {
		try {
			scenario.attach(
					driver.getCurrentUrl(),
					"text/plain",
					"Current URL");

		} catch (Exception e) {
			logger.warn("Unable to capture current URL", e);
		}
	}

	private void captureBrowserConsole(WebDriver driver, Scenario scenario) {
		try {
			LogEntries logs = driver.manage().logs().get(LogType.BROWSER);

			StringBuilder consoleOutput = new StringBuilder();

			for (LogEntry entry : logs) {
				consoleOutput.append(entry.getLevel())
						.append(" | ")
						.append(entry.getMessage())
						.append(System.lineSeparator());
			}

			if (!consoleOutput.isEmpty()) {
				scenario.attach(
						consoleOutput.toString(),
						"text/plain",
						"Browser Console Logs");
			}

		} catch (Exception e) {
			logger.warn("Unable to capture browser console logs", e);
		}
	}
}