package com.flowershop.product;

/**
 * Fixed-size array catalog managing available FlowerProduct instances (FR-01, UC-01, UC-02).
 * Traces to docs/icd.md (com.flowershop.product) — Member 1 (Husain).
 */
public class Catalog {

    private static final int DEFAULT_CAPACITY = 50;

    private final FlowerProduct[] products;
    private int count;

    /**
     * Constructs a Catalog with the default fixed capacity (50).
     */
    public Catalog() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * Constructs a Catalog with an explicit fixed capacity.
     *
     * @param capacity maximum number of products (must be greater than zero)
     */
    public Catalog(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Catalog capacity must be greater than zero.");
        }
        this.products = new FlowerProduct[capacity];
        this.count = 0;
    }

    /**
     * Registers a product in the catalog.
     *
     * @param product non-null FlowerProduct with a unique ID (case-insensitive)
     * @throws IllegalArgumentException if product is null or its ID already exists
     * @throws IllegalStateException    if the catalog has reached full capacity
     */
    public void addProduct(FlowerProduct product) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        if (findById(product.getId()) != null) {
            throw new IllegalArgumentException("Duplicate product ID: " + product.getId());
        }
        if (this.count >= this.products.length) {
            throw new IllegalStateException("Catalog is full (max " + this.products.length + " products).");
        }
        this.products[this.count++] = product;
    }

    /**
     * Finds a product by its ID (case-insensitive).
     *
     * @param id product identifier to search for
     * @return matching FlowerProduct, or null if blank or not found
     */
    public FlowerProduct findById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        String target = id.trim();
        for (int i = 0; i < this.count; i++) {
            if (this.products[i].getId().equalsIgnoreCase(target)) {
                return this.products[i];
            }
        }
        return null;
    }

    /**
     * Returns a defensive copy of all registered products sized strictly to count.
     *
     * @return array of currently registered FlowerProduct instances
     */
    public FlowerProduct[] getAllProducts() {
        FlowerProduct[] copy = new FlowerProduct[this.count];
        System.arraycopy(this.products, 0, copy, 0, this.count);
        return copy;
    }

    public int getCount() {
        return this.count;
    }
}
