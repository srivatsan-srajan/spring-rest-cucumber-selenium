package com.mycompany.qa.ui.diagnostics;

import org.openqa.selenium.WebDriver;

import io.cucumber.java.Scenario;

public record UiDiagnosticContext(
        WebDriver driver,
        Scenario scenario) {
}