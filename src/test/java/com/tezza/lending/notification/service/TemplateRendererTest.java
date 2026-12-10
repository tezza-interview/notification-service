package com.tezza.lending.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class TemplateRendererTest {

    private final TemplateRenderer renderer = new TemplateRenderer();

    @Test
    void substitutesVariables() {
        String result = renderer.render(
                "Hello {{customerName}}, loan {{loanReference}} due {{amountDue}} on {{dueDate}}.",
                Map.of(
                        "customerName", "Jane Doe",
                        "loanReference", "LN-ABC",
                        "amountDue", "500.00",
                        "dueDate", "2025-12-01"
                )
        );
        assertEquals("Hello Jane Doe, loan LN-ABC due 500.00 on 2025-12-01.", result);
    }
}