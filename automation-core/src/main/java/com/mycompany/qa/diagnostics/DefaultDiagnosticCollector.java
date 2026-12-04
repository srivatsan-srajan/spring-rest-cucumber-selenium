package com.mycompany.qa.diagnostics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DefaultDiagnosticCollector implements DiagnosticCollector {

    private static final Logger log =
            LoggerFactory.getLogger(DefaultDiagnosticCollector.class);

    @Override
    public void collect(DiagnosticEvent event) {

        switch (event.severity()) {
            case INFO -> log.info("{} | {}", event.message(), event.attributes());
            case WARN -> log.warn("{} | {}", event.message(), event.attributes());
            case ERROR -> log.error("{} | {}", event.message(), event.attributes());
        }
    }
}