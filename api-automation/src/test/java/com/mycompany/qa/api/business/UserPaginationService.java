package com.mycompany.qa.api.business;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.mycompany.qa.api.payloads.UserListResponse;
import com.mycompany.qa.api.payloads.UserPayload;

@Component
@Profile("api")
public class UserPaginationService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserPaginationService.class);

    private final PaginationCalculator paginationCalculator;

    public UserPaginationService(PaginationCalculator paginationCalculator) {
        this.paginationCalculator = paginationCalculator;
    }

    public UserListResponse getAllUsers(
            UserListResponse firstPage,
            IntFunction<UserListResponse> pageFetcher) {

        Objects.requireNonNull(
                firstPage,
                "The first page response is required");

        Objects.requireNonNull(
                pageFetcher,
                "Page fetcher cannot be null");

        if (firstPage.getData() == null) {
            throw new IllegalArgumentException(
                    "First page user data is required");
        }

        if (firstPage.getPage() < 1
                || firstPage.getPerPage() <= 0
                || firstPage.getTotal() < 0) {

            throw new IllegalStateException(
                    "Invalid pagination metadata in first page response");
        }

        int calculatedTotalPages =
                paginationCalculator.calculateTotalPages(
                        firstPage.getTotal(),
                        firstPage.getPerPage());

        if (calculatedTotalPages != firstPage.getTotalPages()) {
            throw new IllegalStateException(
                    "Pagination metadata mismatch. Expected pages: "
                            + calculatedTotalPages
                            + ", API reported: "
                            + firstPage.getTotalPages());
        }

        List<UserPayload> allUsers =
                new ArrayList<>(firstPage.getData());

        int currentPage = firstPage.getPage();
        int totalPages = firstPage.getTotalPages();

        logger.info(
                "Retrieving all users | total records={} | total pages={}",
                firstPage.getTotal(),
                totalPages);

        while (paginationCalculator.hasNextPage(
                currentPage, totalPages)) {

            currentPage++;

            UserListResponse pageResult =
                    pageFetcher.apply(currentPage);

            if (pageResult == null || pageResult.getData() == null) {
                throw new IllegalStateException(
                        "No user data returned for page: " + currentPage);
            }

            if (pageResult.getPage() != currentPage) {
                throw new IllegalStateException(
                        "Unexpected page returned. Requested: "
                                + currentPage
                                + ", received: "
                                + pageResult.getPage());
            }

            allUsers.addAll(pageResult.getData());
        }

        if (allUsers.size() != firstPage.getTotal()) {
            throw new IllegalStateException(
                    "Pagination incomplete. Expected "
                            + firstPage.getTotal()
                            + " users but retrieved "
                            + allUsers.size());
        }

        UserListResponse combinedResponse = new UserListResponse();

        combinedResponse.setPage(firstPage.getPage());
        combinedResponse.setPerPage(firstPage.getPerPage());
        combinedResponse.setTotal(firstPage.getTotal());
        combinedResponse.setTotalPages(firstPage.getTotalPages());
        combinedResponse.setData(allUsers);

        logger.info(
                "Completed user pagination | total users retrieved={}",
                allUsers.size());

        return combinedResponse;
    }
}