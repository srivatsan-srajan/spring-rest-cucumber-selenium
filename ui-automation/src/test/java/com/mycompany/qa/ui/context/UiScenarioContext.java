package com.mycompany.qa.ui.context;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import io.cucumber.spring.ScenarioScope;

@Component
@ScenarioScope
public class UiScenarioContext {

	private final List<String> selectedProducts = new ArrayList<>();
	private final Map<String, BigDecimal> expectedProductPrices =
			new LinkedHashMap<>();

	private BigDecimal expectedSubtotal;

	public List<String> getSelectedProducts() {
		return selectedProducts;
	}

	public BigDecimal getExpectedSubtotal() {
		return expectedSubtotal;
	}

	public void setExpectedSubtotal(BigDecimal expectedSubtotal) {
		this.expectedSubtotal = expectedSubtotal;
	}

	public Map<String, BigDecimal> getExpectedProductPrices() {
		return expectedProductPrices;
	}
}