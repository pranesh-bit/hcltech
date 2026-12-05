package com.insurance.concurrency.model;

import java.math.BigDecimal;

/**
 * Quote returned by an external supplier or fallback handler.
 */
public record SupplierQuote(
        String supplierName,
        BigDecimal price,
        long latencyMs,
        boolean fallbackUsed,
        String note
) {
}
