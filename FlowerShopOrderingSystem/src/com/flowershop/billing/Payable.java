package com.flowershop.billing;

/**
 * Billing contract defining 6% service tax calculation and receipt generation (FR-04, FR-05).
 * Traces to docs/icd.md (com.flowershop.billing) — Member 3.
 */
public interface Payable {

    /**
     * Fixed 6% service tax rate (no discount feature in approved scope).
     */
    double SERVICE_TAX_RATE = 0.06;

    /**
     * Calculates the pre-tax subtotal across all order items.
     *
     * @return subtotal in RM
     */
    double calculateSubtotal();

    /**
     * Calculates the 6% service tax based on the subtotal.
     *
     * @return service tax amount in RM
     */
    double calculateTax();

    /**
     * Calculates the final grand total (subtotal + 6% service tax).
     *
     * @return grand total in RM
     */
    double calculateGrandTotal();

    /**
     * Generates a formatted itemized receipt string (FR-05).
     *
     * @return formatted receipt text
     */
    String generateReceipt();
}
