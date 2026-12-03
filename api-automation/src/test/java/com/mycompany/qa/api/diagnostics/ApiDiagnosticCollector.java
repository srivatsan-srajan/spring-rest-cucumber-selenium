package com.mycompany.qa.api.diagnostics;

import com.mycompany.qa.diagnostics.DiagnosticCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import com.mycompany.qa.diagnostics.DiagnosticEvent;

@Component
@Profile("api")
public class ApiDiagnosticCollector implements DiagnosticCollector {

    private static final Logger log =
            LoggerFactory.getLogger(ApiDiagnosticCollector.class);

    @Override
    public void collect(DiagnosticEvent event) {

        switch (event.severity()) {
            case INFO -> log.info("{} | {}", event.message(), event.attributes());
            case WARN -> log.warn("{} | {}", event.message(), event.attributes());
            case ERROR -> log.error("{} | {}", event.message(), event.attributes());
        }
    }
}