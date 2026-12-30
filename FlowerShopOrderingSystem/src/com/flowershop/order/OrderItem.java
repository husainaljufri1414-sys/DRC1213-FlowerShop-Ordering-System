package com.flowershop.order;

import com.flowershop.product.FlowerProduct;

/**
 * Line item in an Order demonstrating Aggregation to FlowerProduct (FR-02, FR-04, NFR-02).
 * Traces to docs/icd.md (com.flowershop.order) — Member 2.
 */
public class OrderItem {

    private final FlowerProduct product;
    private int quantity;
    private String greetingCardMessage;

    /**
     * Constructs an OrderItem with no greeting card message (defaults to "").
     *
     * @param product  non-null FlowerProduct reference from Catalog
     * @param quantity item quantity (must be greater than zero)
     */
    public OrderItem(FlowerProduct product, int quantity) {
        this(product, quantity, "");
    }

    /**
     * Constructs a validated OrderItem.
     *
     * @param product             non-null FlowerProduct reference from Catalog
     * @param quantity            item quantity (must be greater than zero)
     * @param greetingCardMessage optional greeting card message (null normalized to "")
     */
    public OrderItem(FlowerProduct product, int quantity, String greetingCardMessage) {
        if (product == null) {
            throw new IllegalArgumentException("Product must not be null.");
        }
        this.product = product;
        this.quantity = validateQuantity(quantity);
        this.greetingCardMessage = normalizeMessage(greetingCardMessage);
    }

    private static int validateQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        return quantity;
    }

    private static String normalizeMessage(String message) {
        return (message == null) ? "" : message.trim();
    }

    /**
     * Computes this item's line total polymorphically via FlowerProduct.calculatePrice() (FR-04).
     *
     * @return unit price multiplied by quantity in RM
     */
    public double calculateLineTotal() {
        return getProduct().calculatePrice() * getQuantity();
    }

    public FlowerProduct getProduct() {
        return this.product;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = validateQuantity(quantity);
    }

    public String getGreetingCardMessage() {
        return this.greetingCardMessage;
    }

    public void setGreetingCardMessage(String greetingCardMessage) {
        this.greetingCardMessage = normalizeMessage(greetingCardMessage);
    }

    @Override
    public String toString() {
        String cardNote = getGreetingCardMessage().isEmpty()
                ? ""
                : " (Card: \"" + getGreetingCardMessage() + "\")";
        return String.format("%s x%d = RM %.2f%s",
                getProduct().getName(), getQuantity(), calculateLineTotal(), cardNote);
    }
}
