package com.insurance.concurrency.service;

import com.insurance.concurrency.model.AggregationReport;
import com.insurance.concurrency.model.SupplierQuote;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

/**
 * Price Aggregator demonstrating:
 * 1. Sequential blocking calls
 * 2. ExecutorService + Callable + Future.get()
 * 3. CompletableFuture.supplyAsync + thenApply + allOf + exceptionally failure recovery
 */
public class PriceAggregator {

    /**
     * Defines a simulated slow supplier endpoint.
     */
    public record SupplierSpec(String name, BigDecimal price, long delayMs, boolean shouldFail) {
    }

    public static List<SupplierSpec> defaultSlowSuppliers() {
        return List.of(
                new SupplierSpec("Supplier-Alpha", new BigDecimal("1499.00"), 1100L, false),
                new SupplierSpec("Supplier-Beta", new BigDecimal("1349.00"), 1600L, false),
                new SupplierSpec("Supplier-Gamma", new BigDecimal("1425.00"), 1300L, false)
        );
    }

    /**
     * 1. Sequential execution: total latency is the sum of all supplier delays.
     */
    public AggregationReport fetchSequentially(List<SupplierSpec> suppliers) {
        Objects.requireNonNull(suppliers, "Suppliers list cannot be null");
        long startNs = System.nanoTime();
        List<SupplierQuote> quotes = new ArrayList<>();
        for (SupplierSpec spec : suppliers) {
            quotes.add(safeDirectFetch(spec));
        }
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
        return new AggregationReport("Sequential", Collections.unmodifiableList(quotes), findLowest(quotes), elapsedMs);
    }

    /**
     * 2. ExecutorService + Callable + Future.get() execution.
     */
    public AggregationReport fetchWithExecutorService(List<SupplierSpec> suppliers) {
        Objects.requireNonNull(suppliers, "Suppliers list cannot be null");
        long startNs = System.nanoTime();
        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, suppliers.size()));
        try {
            List<Callable<SupplierQuote>> tasks = new ArrayList<>();
            for (SupplierSpec spec : suppliers) {
                tasks.add(() -> fetchFromSupplier(spec));
            }
            List<Future<SupplierQuote>> futures = new ArrayList<>();
            for (Callable<SupplierQuote> task : tasks) {
                futures.add(executor.submit(task));
            }

            List<SupplierQuote> quotes = new ArrayList<>();
            for (int i = 0; i < futures.size(); i++) {
                SupplierSpec spec = suppliers.get(i);
                try {
                    // Future.get() blocks until that specific Callable finishes
                    quotes.add(futures.get(i).get());
                } catch (ExecutionException ex) {
                    quotes.add(fallbackQuote(spec, ex.getCause()));
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    quotes.add(fallbackQuote(spec, ex));
                }
            }
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
            return new AggregationReport("ExecutorService + Callable", Collections.unmodifiableList(quotes), findLowest(quotes), elapsedMs);
        } finally {
            executor.shutdown();
        }
    }

    /**
     * 3. CompletableFuture.supplyAsync + thenApply + allOf + exceptionally error handling.
     */
    public AggregationReport fetchWithCompletableFuture(List<SupplierSpec> suppliers) {
        Objects.requireNonNull(suppliers, "Suppliers list cannot be null");
        long startNs = System.nanoTime();
        ExecutorService ioPool = Executors.newFixedThreadPool(Math.max(1, suppliers.size()));
        try {
            List<CompletableFuture<SupplierQuote>> futures = suppliers.stream()
                    .map(spec -> CompletableFuture
                            .supplyAsync(() -> fetchFromSupplier(spec), ioPool)
                            .thenApply(q -> new SupplierQuote(
                                    q.supplierName(), q.price(), q.latencyMs(), false, "Fetched asynchronously"))
                            .exceptionally(throwable -> fallbackQuote(spec, throwable)))
                    .toList();

            CompletableFuture<Void> allDone = CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
            List<SupplierQuote> quotes = allDone
                    .thenApply(ignored -> futures.stream().map(CompletableFuture::join).toList())
                    .join();

            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs);
            return new AggregationReport("CompletableFuture.allOf", quotes, findLowest(quotes), elapsedMs);
        } finally {
            ioPool.shutdown();
        }
    }

    private SupplierQuote safeDirectFetch(SupplierSpec spec) {
        try {
            return fetchFromSupplier(spec);
        } catch (RuntimeException ex) {
            return fallbackQuote(spec, ex);
        }
    }

    private SupplierQuote fetchFromSupplier(SupplierSpec spec) {
        sleepQuietly(spec.delayMs());
        if (spec.shouldFail()) {
            throw new IllegalStateException("Timeout / 503 from " + spec.name());
        }
        return new SupplierQuote(spec.name(), spec.price(), spec.delayMs(), false, "OK");
    }

    private SupplierQuote fallbackQuote(SupplierSpec spec, Throwable cause) {
        String message = cause == null ? "Unknown error" : cause.getMessage();
        return new SupplierQuote(spec.name(), null, spec.delayMs(), true, "Fallback handled: " + message);
    }

    private SupplierQuote findLowest(List<SupplierQuote> quotes) {
        return quotes.stream()
                .filter(q -> !q.fallbackUsed() && q.price() != null)
                .min(Comparator.comparing(SupplierQuote::price))
                .orElse(null);
    }

    private void sleepQuietly(long delayMs) {
        if (delayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(delayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting on supplier I/O", e);
        }
    }
}
