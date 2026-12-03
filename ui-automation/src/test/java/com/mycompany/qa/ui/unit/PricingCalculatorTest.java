package com.mycompany.qa.ui.unit;

import com.mycompany.qa.ui.business.PricingCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingCalculatorTest {

    private PricingCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PricingCalculator();
    }

    @Test
    void shouldCalculateSubtotal() {
        BigDecimal subtotal = calculator.calculateSubtotal(
                List.of(
                        new BigDecimal("29.99"),
                        new BigDecimal("9.99"),
                        new BigDecimal("15.00")
                ));

        assertEquals(0,
                new BigDecimal("54.98").compareTo(subtotal));
    }

    @Test
    void shouldReturnZeroForEmptyPriceList() {
        assertEquals(BigDecimal.ZERO,
                calculator.calculateSubtotal(List.of()));
    }

    @Test
    void shouldCalculateFinalTotal() {
        BigDecimal total = calculator.calculateTotal(
                new BigDecimal("54.98"),
                new BigDecimal("4.40"));

        assertEquals(0,
                new BigDecimal("59.38").compareTo(total));
    }

    @Test
    void shouldRejectNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateSubtotal(
                        List.of(new BigDecimal("-10.00"))));
    }

    @Test
    void shouldRejectNullPriceList() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateSubtotal(null));
    }

    @Test
    void shouldRejectNullSubtotal() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateTotal(
                        null, new BigDecimal("5.00")));
    }
    @Test
    void shouldCalculateTax() {
        BigDecimal tax = calculator.calculateTax(
                new BigDecimal("100.00"),
                new BigDecimal("18"));

        assertEquals(0, new BigDecimal("18.00").compareTo(tax));
    }

    @Test
    void shouldRoundTaxToTwoDecimalPlaces() {
        BigDecimal tax = calculator.calculateTax(
                new BigDecimal("99.99"),
                new BigDecimal("18"));

        assertEquals(0, new BigDecimal("18.00").compareTo(tax));
    }

    @Test
    void shouldCalculateTotalIncludingTax() {
        BigDecimal subtotal = new BigDecimal("100.00");
        BigDecimal tax = calculator.calculateTax(
                subtotal, new BigDecimal("18"));

        BigDecimal total = calculator.calculateTotal(subtotal, tax);

        assertEquals(0, new BigDecimal("118.00").compareTo(total));
    }

    @Test
    void shouldReturnZeroTaxForZeroTaxRate() {
        BigDecimal tax = calculator.calculateTax(
                new BigDecimal("100.00"), BigDecimal.ZERO);

        assertEquals(0, BigDecimal.ZERO.compareTo(tax));
    }

    @Test
    void shouldRejectNegativeTaxRate() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateTax(
                        new BigDecimal("100.00"),
                        new BigDecimal("-5")));
    }
}