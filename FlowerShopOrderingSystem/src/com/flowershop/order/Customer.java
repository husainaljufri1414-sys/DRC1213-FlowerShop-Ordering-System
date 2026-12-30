package com.flowershop.order;

/**
 * Customer entity with validated ID, full name, and phone number (FR-03, UC-03).
 * Traces to docs/icd.md (com.flowershop.order) — Member 2.
 */
public class Customer {

    private static final String PHONE_REGEX = "^[0-9\\-]{9,15}$";

    private final String customerId;
    private String name;
    private String phoneNo;

    /**
     * Constructs a validated Customer.
     *
     * @param customerId unique non-blank customer identifier
     * @param name       non-blank full name
     * @param phoneNo    phone number matching ^[0-9\-]{9,15}$
     */
    public Customer(String customerId, String name, String phoneNo) {
        this.customerId = validateNonBlank(customerId, "Customer ID");
        this.name = validateNonBlank(name, "Customer name");
        this.phoneNo = validatePhoneNo(phoneNo);
    }

    private static String validateNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }

    private static String validatePhoneNo(String phoneNo) {
        if (phoneNo == null || !phoneNo.trim().matches(PHONE_REGEX)) {
            throw new IllegalArgumentException("Phone number must be 9 to 15 digits or hyphens.");
        }
        return phoneNo.trim();
    }

    public String getCustomerId() {
        return this.customerId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = validateNonBlank(name, "Customer name");
    }

    public String getPhoneNo() {
        return this.phoneNo;
    }

    public void setPhoneNo(String phoneNo) {
        this.phoneNo = validatePhoneNo(phoneNo);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", getCustomerId(), getName(), getPhoneNo());
    }
}
