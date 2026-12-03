package com.mycompany.qa.ui.diagnostics;

import com.mycompany.qa.diagnostics.DiagnosticCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;


import com.mycompany.qa.diagnostics.DiagnosticEvent;

@Component
public class UiDiagnosticCollector implements DiagnosticCollector {

    private static final Logger log =
            LoggerFactory.getLogger(UiDiagnosticCollector.class);

    @Override
    public void collect(DiagnosticEvent event) {
        switch (event.severity()) {
            case INFO -> log.info("{} | {}", event.message(), event.attributes());
            case WARN -> log.warn("{} | {}", event.message(), event.attributes());
            case ERROR -> log.error("{} | {}", event.message(), event.attributes());
        }
    }
}