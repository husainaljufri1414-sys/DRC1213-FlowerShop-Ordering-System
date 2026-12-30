package com.flowershop.product;

/**
 * Abstract base class for all flower shop products (FR-01, FR-02, FR-04).
 * Traces to docs/icd.md (com.flowershop.product) — Member 1 (Husain).
 */
public abstract class FlowerProduct {

    private final String id;
    private String name;
    private double basePrice;

    /**
     * Constructs a validated FlowerProduct.
     *
     * @param id        unique non-blank product identifier
     * @param name      non-blank product display name
     * @param basePrice base price in RM (must be greater than zero)
     */
    public FlowerProduct(String id, String name, double basePrice) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.basePrice = validateBasePrice(basePrice);
    }

    private static String validateId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Product ID must not be blank.");
        }
        return id.trim();
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Product name must not be blank.");
        }
        return name.trim();
    }

    private static double validateBasePrice(double basePrice) {
        if (Double.isNaN(basePrice) || Double.isInfinite(basePrice) || basePrice <= 0.0) {
            throw new IllegalArgumentException("Base price must be greater than zero.");
        }
        return basePrice;
    }

    /**
     * Polymorphically calculates the final unit price of this product (FR-04).
     *
     * @return calculated unit price in RM
     */
    public abstract double calculatePrice();

    /**
     * Returns a formatted summary of the product's core attributes (FR-01).
     *
     * @return formatted product details string
     */
    public String getDetails() {
        return String.format("[%s] %s (Base: RM %.2f)", getId(), getName(), getBasePrice());
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public double getBasePrice() {
        return this.basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = validateBasePrice(basePrice);
    }

    @Override
    public String toString() {
        return getDetails();
    }
}
