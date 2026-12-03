package com.mycompany.qa.api.clients;

import java.time.Instant;
import java.util.Map;

import com.mycompany.qa.diagnostics.DiagnosticCollector;
import com.mycompany.qa.diagnostics.DiagnosticEvent;
import com.mycompany.qa.diagnostics.DiagnosticSeverity;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class ApiLoggingFilter implements Filter {

    private final DiagnosticCollector diagnosticCollector;

    public ApiLoggingFilter(DiagnosticCollector diagnosticCollector) {
        this.diagnosticCollector = diagnosticCollector;
    }

    @Override
    public Response filter(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpecification,
            FilterContext context) {

        long startTime = System.nanoTime();

        try {
            Response response = context.next(request, responseSpecification);

            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            diagnosticCollector.collect(new DiagnosticEvent(
                    Instant.now(),
                    null,
                    "API",
                    DiagnosticSeverity.INFO,
                    "HTTP request completed",
                    Map.of(
                            "method", request.getMethod(),
                            "uri", request.getURI(),
                            "status", String.valueOf(response.statusCode()),
                            "durationMs", String.valueOf(durationMs)
                    )
            ));

            return response;

        } catch (RuntimeException e) {
            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            diagnosticCollector.collect(new DiagnosticEvent(
                    Instant.now(),
                    null,
                    "API",
                    DiagnosticSeverity.ERROR,
                    "HTTP request failed",
                    Map.of(
                            "method", request.getMethod(),
                            "uri", request.getURI(),
                            "durationMs", String.valueOf(durationMs),
                            "exception", e.getClass().getSimpleName(),
                            "error", String.valueOf(e.getMessage())
                    )
            ));

            throw e;
        }
    }
}