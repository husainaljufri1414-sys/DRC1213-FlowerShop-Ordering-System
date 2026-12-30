package com.flowershop.product;

/**
 * Concrete product representing a customizable fresh flower bouquet (FR-01, FR-02, NFR-02).
 * Traces to docs/icd.md (com.flowershop.product) — Member 1 (Husain).
 */
public class FreshBouquet extends FlowerProduct {

    private static final double PRICE_PER_STEM = 3.50;

    private String flowerType;
    private String wrappingColor;
    private int stemCount;

    /**
     * Constructs a validated FreshBouquet.
     *
     * @param id            unique non-blank product identifier
     * @param name          non-blank product display name
     * @param basePrice     base price in RM (must be greater than zero)
     * @param flowerType    non-blank flower variety (e.g., Red Rose)
     * @param wrappingColor non-blank wrapping color
     * @param stemCount     number of stems (must be greater than zero)
     */
    public FreshBouquet(String id, String name, double basePrice,
                        String flowerType, String wrappingColor, int stemCount) {
        super(id, name, basePrice);
        this.flowerType = validateFlowerType(flowerType);
        this.wrappingColor = validateWrappingColor(wrappingColor);
        this.stemCount = validateStemCount(stemCount);
    }

    private static String validateFlowerType(String flowerType) {
        if (flowerType == null || flowerType.trim().isEmpty()) {
            throw new IllegalArgumentException("Flower type must not be blank.");
        }
        return flowerType.trim();
    }

    private static String validateWrappingColor(String wrappingColor) {
        if (wrappingColor == null || wrappingColor.trim().isEmpty()) {
            throw new IllegalArgumentException("Wrapping color must not be blank.");
        }
        return wrappingColor.trim();
    }

    private static int validateStemCount(int stemCount) {
        if (stemCount <= 0) {
            throw new IllegalArgumentException("Stem count must be greater than zero.");
        }
        return stemCount;
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() + (getStemCount() * PRICE_PER_STEM);
    }

    @Override
    public String getDetails() {
        return String.format(
                "%s | Type: Fresh Bouquet | Flower: %s | Stems: %d | Wrapping: %s | Unit Price: RM %.2f",
                super.getDetails(), getFlowerType(), getStemCount(), getWrappingColor(), calculatePrice());
    }

    public String getFlowerType() {
        return this.flowerType;
    }

    public void setFlowerType(String flowerType) {
        this.flowerType = validateFlowerType(flowerType);
    }

    public String getWrappingColor() {
        return this.wrappingColor;
    }

    public void setWrappingColor(String wrappingColor) {
        this.wrappingColor = validateWrappingColor(wrappingColor);
    }

    public int getStemCount() {
        return this.stemCount;
    }

    public void setStemCount(int stemCount) {
        this.stemCount = validateStemCount(stemCount);
    }
}
