package com.flowershop.billing;

import com.flowershop.product.FlowerProduct;

/**
 * Concrete product representing a preserved flower arrangement with glass dome and LED options (FR-01, FR-02, FR-04).
 * Traces to docs/icd.md (com.flowershop.billing) — Member 3.
 */
public class PreservedFlower extends FlowerProduct {

    private static final double STANDARD_DOME_SURCHARGE = 10.00;
    private static final double CRYSTAL_DOME_SURCHARGE = 25.00;
    private static final double LED_LIGHT_SURCHARGE = 15.00;

    private String glassDomeType;
    private boolean hasLedLight;

    /**
     * Constructs a validated PreservedFlower.
     *
     * @param id            unique non-blank product identifier
     * @param name          non-blank product display name
     * @param basePrice     base price in RM (must be greater than zero)
     * @param glassDomeType "Standard" or "Crystal" (case-insensitive, normalized)
     * @param hasLedLight   true if LED lighting add-on is included
     */
    public PreservedFlower(String id, String name, double basePrice,
                           String glassDomeType, boolean hasLedLight) {
        super(id, name, basePrice);
        this.glassDomeType = validateGlassDomeType(glassDomeType);
        this.hasLedLight = hasLedLight;
    }

    private static String validateGlassDomeType(String glassDomeType) {
        if (glassDomeType == null) {
            throw new IllegalArgumentException("Glass dome type must be 'Standard' or 'Crystal'.");
        }
        String trimmed = glassDomeType.trim();
        if ("Standard".equalsIgnoreCase(trimmed)) {
            return "Standard";
        }
        if ("Crystal".equalsIgnoreCase(trimmed)) {
            return "Crystal";
        }
        throw new IllegalArgumentException("Glass dome type must be 'Standard' or 'Crystal'.");
    }

    @Override
    public double calculatePrice() {
        double domeSurcharge = "Crystal".equals(getGlassDomeType())
                ? CRYSTAL_DOME_SURCHARGE
                : STANDARD_DOME_SURCHARGE;
        double ledSurcharge = isHasLedLight() ? LED_LIGHT_SURCHARGE : 0.0;
        return getBasePrice() + domeSurcharge + ledSurcharge;
    }

    @Override
    public String getDetails() {
        return String.format(
                "%s | Type: Preserved Flower | Dome: %s | LED Light: %s | Unit Price: RM %.2f",
                super.getDetails(), getGlassDomeType(), isHasLedLight() ? "Yes" : "No", calculatePrice());
    }

    public String getGlassDomeType() {
        return this.glassDomeType;
    }

    public void setGlassDomeType(String glassDomeType) {
        this.glassDomeType = validateGlassDomeType(glassDomeType);
    }

    public boolean isHasLedLight() {
        return this.hasLedLight;
    }

    public void setHasLedLight(boolean hasLedLight) {
        this.hasLedLight = hasLedLight;
    }
}
