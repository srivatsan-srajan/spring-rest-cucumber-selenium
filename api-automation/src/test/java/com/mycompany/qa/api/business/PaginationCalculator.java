package com.mycompany.qa.api.business;

import org.springframework.stereotype.Component;

@Component
public class PaginationCalculator {

    public int calculateTotalPages(int totalRecords, int pageSize) {

        if (totalRecords < 0) {
            throw new IllegalArgumentException(
                    "Total records cannot be negative");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException(
                    "Page size must be greater than zero");
        }

        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    public boolean hasNextPage(int currentPage, int totalPages) {

        if (currentPage < 1 || totalPages < 0) {
            throw new IllegalArgumentException("Invalid pagination values");
        }

        return currentPage < totalPages;
    }
}