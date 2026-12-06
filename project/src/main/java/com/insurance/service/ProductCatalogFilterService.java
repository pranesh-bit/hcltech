package com.insurance.service;

import com.insurance.constants.InsuranceConstants;
import com.insurance.model.InsuranceProduct;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Day 13 Integration — Product Catalog Filter Engine:
 * Demonstrates {@link Predicate} composition ({@code and}, {@code or}, {@code negate}),
 * {@link Function} transformation pipelines ({@code andThen}), {@link Consumer} decoupling,
 * {@link Supplier} seed generation, and idiomatic method references on {@link InsuranceProduct}.
 */
public class ProductCatalogFilterService {

    /**
     * Supplier generating the default catalog products defined in {@link InsuranceConstants#DEFAULT_PRODUCTS_CATALOG}.
     */
    public static final Supplier<List<InsuranceProduct>> DEFAULT_CATALOG_SUPPLIER = () -> {
        java.util.ArrayList<InsuranceProduct> products = new java.util.ArrayList<>();
        for (String[] row : InsuranceConstants.DEFAULT_PRODUCTS_CATALOG) {
            products.add(new InsuranceProduct(
                    row[0],
                    row[1],
                    row[2],
                    Double.parseDouble(row[3]),
                    Double.parseDouble(row[4])
            ));
        }
        return Collections.unmodifiableList(products);
    };

    public static Predicate<InsuranceProduct> minCoverage(double minSumInsured) {
        return product -> product.getSumInsured() >= minSumInsured;
    }

    public static Predicate<InsuranceProduct> maxBasePremium(double maxPremium) {
        return product -> product.getBaseAnnualPremium() <= maxPremium;
    }

    public static Predicate<InsuranceProduct> minBasePremium(double minPremium) {
        return product -> product.getBaseAnnualPremium() >= minPremium;
    }

    public static Predicate<InsuranceProduct> premiumBetween(double minPremium, double maxPremium) {
        if (minPremium > maxPremium) {
            throw new IllegalArgumentException("minPremium cannot exceed maxPremium");
        }
        return minBasePremium(minPremium).and(maxBasePremium(maxPremium));
    }

    public static Predicate<InsuranceProduct> category(String category) {
        Objects.requireNonNull(category, "Category cannot be null");
        String trimmed = category.trim();
        return product -> product.getCategory().equalsIgnoreCase(trimmed);
    }

    public static Predicate<InsuranceProduct> activeOnly() {
        return InsuranceProduct::isActive;
    }

    public List<InsuranceProduct> filter(List<InsuranceProduct> products, Predicate<InsuranceProduct> predicate) {
        Objects.requireNonNull(products, "Products list cannot be null");
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        return products.stream()
                .filter(predicate)
                .toList();
    }

    public static final Function<InsuranceProduct, String> EXTRACT_NAME = InsuranceProduct::getName;

    public static final Function<String, String> NORMALIZE_BADGE =
            name -> "[IRDAI VERIFIED] " + name.strip().toUpperCase();

    public static final Function<InsuranceProduct, String> PRODUCT_DISPLAY_PIPELINE =
            EXTRACT_NAME.andThen(NORMALIZE_BADGE);

    public <R> List<R> transform(List<InsuranceProduct> products, Function<InsuranceProduct, R> transformer) {
        Objects.requireNonNull(products, "Products list cannot be null");
        Objects.requireNonNull(transformer, "Transformer function cannot be null");
        return products.stream()
                .map(transformer)
                .collect(Collectors.toUnmodifiableList());
    }

    public static final Consumer<InsuranceProduct> COMPACT_PRINTER = System.out::println;

    public void printProducts(List<InsuranceProduct> products, Consumer<InsuranceProduct> consumer) {
        Objects.requireNonNull(products, "Products list cannot be null");
        Objects.requireNonNull(consumer, "Consumer cannot be null");
        products.forEach(consumer);
    }
}
