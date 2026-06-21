package com.kkhanna.pipeline.model;

import lombok.Data;

// Loaded from pipeline-rules.json at startup.
// Each rule tells the pipeline how to handle a specific event type —
// what to validate, transform, and where to route it.
@Data
public class PipelineRule {

    private String eventType;
    private boolean requiresValidation;
    private String transformStrategy;   // "passthrough" | "normalize" | "enrich"
    private int processingDelayMs;      // simulate real work

    // TODO: add routing config (e.g. downstream service URL) when ready
}
