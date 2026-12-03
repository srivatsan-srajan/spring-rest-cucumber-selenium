package com.mycompany.qa.ui.business;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class PricingCalculator {

    public BigDecimal calculateSubtotal(List<BigDecimal> prices) {

        if (prices == null) {
            throw new IllegalArgumentException("Prices cannot be null");
        }

        return prices.stream()
                .map(price -> {
                    if (price == null || price.signum() < 0) {
                        throw new IllegalArgumentException(
                                "Price cannot be null or negative");
                    }
                    return price;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculateTax(BigDecimal subtotal, BigDecimal taxRate) {

        if (subtotal == null || taxRate == null
                || subtotal.signum() < 0 || taxRate.signum() < 0) {
            throw new IllegalArgumentException(
                    "Subtotal and tax rate must be non-negative");
        }

        return subtotal.multiply(taxRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTotal(
            BigDecimal subtotal, BigDecimal tax) {

        if (subtotal == null || tax == null
                || subtotal.signum() < 0 || tax.signum() < 0) {
            throw new IllegalArgumentException(
                    "Subtotal and tax must be non-negative");
        }

        return subtotal.add(tax);
    }
}
