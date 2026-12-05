package com.insurance.concurrency.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Aggregated result from querying multiple suppliers along with total elapsed time.
 */
public record AggregationReport(
        String executionMode,
        List<SupplierQuote> quotes,
        SupplierQuote lowestValidQuote,
        long totalElapsedMs
) {
}
