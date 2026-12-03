package com.mycompany.qa.api.unit;

import static org.junit.jupiter.api.Assertions.*;
import com.mycompany.qa.api.business.PaginationCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


class PaginationCalculatorTest {

    private PaginationCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new PaginationCalculator();
    }

    @Test
    void shouldCalculateTotalPages() {
        assertEquals(5, calculator.calculateTotalPages(50, 10));
    }

    @Test
    void shouldRoundUpPartialPage() {
        assertEquals(6, calculator.calculateTotalPages(51, 10));
    }

    @Test
    void shouldReturnZeroPagesForZeroRecords() {
        assertEquals(0, calculator.calculateTotalPages(0, 10));
    }

    @Test
    void shouldRejectNegativeTotalRecords() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateTotalPages(-1, 10));
    }

    @Test
    void shouldRejectZeroPageSize() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateTotalPages(50, 0));
    }

    @Test
    void shouldIdentifyNextPage() {
        assertTrue(calculator.hasNextPage(1, 5));
    }

    @Test
    void shouldIdentifyLastPage() {
        assertFalse(calculator.hasNextPage(5, 5));
    }

    @Test
    void shouldRejectInvalidCurrentPage() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.hasNextPage(0, 5));
    }
}
