package com.mycompany.qa.diagnostics;

public interface DiagnosticArtifactCollector<C> {

    void capture(C context);
}