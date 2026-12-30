package com.flowershop.billing;

import com.flowershop.product.FlowerProduct;

/**
 * Concrete product representing a customizable flower basket with size and fruit add-on options (FR-01, FR-02, FR-04).
 * Traces to docs/icd.md (com.flowershop.billing) — Member 3.
 */
public class FlowerBasket extends FlowerProduct {

    private static final double SMALL_SIZE_SURCHARGE = 0.00;
    private static final double MEDIUM_SIZE_SURCHARGE = 15.00;
    private static final double LARGE_SIZE_SURCHARGE = 30.00;
    private static final double FRUIT_ADDON_SURCHARGE = 30.00;

    private String basketSize;
    private boolean hasFruitAddOn;

    /**
     * Constructs a validated FlowerBasket.
     *
     * @param id            unique non-blank product identifier
     * @param name          non-blank product display name
     * @param basePrice     base price in RM (must be greater than zero)
     * @param basketSize    "Small", "Medium", or "Large" (case-insensitive, normalized)
     * @param hasFruitAddOn true if fruit add-on is included
     */
    public FlowerBasket(String id, String name, double basePrice,
                        String basketSize, boolean hasFruitAddOn) {
        super(id, name, basePrice);
        this.basketSize = validateBasketSize(basketSize);
        this.hasFruitAddOn = hasFruitAddOn;
    }

    private static String validateBasketSize(String basketSize) {
        if (basketSize == null) {
            throw new IllegalArgumentException("Basket size must be 'Small', 'Medium', or 'Large'.");
        }
        String trimmed = basketSize.trim();
        if ("Small".equalsIgnoreCase(trimmed)) {
            return "Small";
        }
        if ("Medium".equalsIgnoreCase(trimmed)) {
            return "Medium";
        }
        if ("Large".equalsIgnoreCase(trimmed)) {
            return "Large";
        }
        throw new IllegalArgumentException("Basket size must be 'Small', 'Medium', or 'Large'.");
    }

    @Override
    public double calculatePrice() {
        double sizeSurcharge;
        String size = getBasketSize();
        if ("Large".equals(size)) {
            sizeSurcharge = LARGE_SIZE_SURCHARGE;
        } else if ("Medium".equals(size)) {
            sizeSurcharge = MEDIUM_SIZE_SURCHARGE;
        } else {
            sizeSurcharge = SMALL_SIZE_SURCHARGE;
        }
        double fruitSurcharge = isHasFruitAddOn() ? FRUIT_ADDON_SURCHARGE : 0.0;
        return getBasePrice() + sizeSurcharge + fruitSurcharge;
    }

    @Override
    public String getDetails() {
        return String.format(
                "%s | Type: Flower Basket | Size: %s | Fruit Add-On: %s | Unit Price: RM %.2f",
                super.getDetails(), getBasketSize(), isHasFruitAddOn() ? "Yes" : "No", calculatePrice());
    }

    public String getBasketSize() {
        return this.basketSize;
    }

    public void setBasketSize(String basketSize) {
        this.basketSize = validateBasketSize(basketSize);
    }

    public boolean isHasFruitAddOn() {
        return this.hasFruitAddOn;
    }

    public void setHasFruitAddOn(boolean hasFruitAddOn) {
        this.hasFruitAddOn = hasFruitAddOn;
    }
}
