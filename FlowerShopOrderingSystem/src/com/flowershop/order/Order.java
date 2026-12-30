package com.flowershop.order;

import com.flowershop.billing.Payable;
import com.flowershop.product.FlowerProduct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Customer order implementing Payable (6% service tax, no discounts),
 * Association to Customer, and Composition over OrderItem[20] (FR-03, FR-04, FR-05).
 * Traces to docs/icd.md (com.flowershop.order) — Member 2.
 */
public class Order implements Payable {

    private static final int MAX_ITEMS = 20;
    private static final DateTimeFormatter ORDER_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final String orderId;
    private final String orderDate;
    private Customer customer;
    private final OrderItem[] items;
    private int itemCount;

    /**
     * Constructs an Order with the current timestamp (yyyy-MM-dd HH:mm) and no customer bound yet.
     *
     * @param orderId unique non-blank order identifier
     */
    public Order(String orderId) {
        this(orderId, LocalDateTime.now().format(ORDER_DATE_FORMAT));
    }

    /**
     * Constructs an Order with an explicit timestamp and no customer bound yet (UC-03 flow).
     *
     * @param orderId   unique non-blank order identifier
     * @param orderDate valid date/time string in yyyy-MM-dd HH:mm format
     */
    public Order(String orderId, String orderDate) {
        this.orderId = validateOrderId(orderId);
        this.orderDate = validateOrderDate(orderDate);
        this.customer = null;
        this.items = new OrderItem[MAX_ITEMS];
        this.itemCount = 0;
    }

    /**
     * Constructs an Order with an explicit timestamp and a required non-null Customer.
     *
     * @param orderId   unique non-blank order identifier
     * @param orderDate valid date/time string in yyyy-MM-dd HH:mm format
     * @param customer  non-null Customer associated with this order
     */
    public Order(String orderId, String orderDate, Customer customer) {
        this(orderId, orderDate);
        this.customer = validateCustomer(customer);
    }

    private static String validateOrderId(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID must not be blank.");
        }
        return orderId.trim();
    }

    private static String validateOrderDate(String orderDate) {
        if (orderDate == null || orderDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Order date must follow format yyyy-MM-dd HH:mm.");
        }
        String trimmed = orderDate.trim();
        try {
            LocalDateTime parsed = LocalDateTime.parse(trimmed, ORDER_DATE_FORMAT);
            if (!ORDER_DATE_FORMAT.format(parsed).equals(trimmed)) {
                throw new IllegalArgumentException("Order date must follow format yyyy-MM-dd HH:mm.");
            }
            return trimmed;
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Order date must follow format yyyy-MM-dd HH:mm.");
        }
    }

    private static Customer validateCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null.");
        }
        return customer;
    }

    /**
     * Creates and adds a composed OrderItem to this order (max 20 items).
     *
     * @param product             non-null FlowerProduct from Catalog
     * @param quantity            quantity greater than zero
     * @param greetingCardMessage optional greeting card message
     * @throws IllegalStateException if the cart already holds 20 items
     */
    public void addItem(FlowerProduct product, int quantity, String greetingCardMessage) {
        if (this.itemCount >= MAX_ITEMS) {
            throw new IllegalStateException("Order cart is full (max " + MAX_ITEMS + " items).");
        }
        OrderItem item = new OrderItem(product, quantity, greetingCardMessage);
        this.items[this.itemCount++] = item;
    }

    /**
     * Removes the composed OrderItem at the specified index, shifting remaining items left.
     *
     * @param index zero-based index in [0, itemCount)
     * @throws IndexOutOfBoundsException if index is invalid
     */
    public void removeItemAt(int index) {
        if (index < 0 || index >= this.itemCount) {
            throw new IndexOutOfBoundsException("Invalid cart item index: " + index);
        }
        for (int i = index; i < this.itemCount - 1; i++) {
            this.items[i] = this.items[i + 1];
        }
        this.items[--this.itemCount] = null;
    }

    /**
     * Returns a defensive copy of the current cart items sized strictly to itemCount.
     *
     * @return array of OrderItem instances
     */
    public OrderItem[] getItems() {
        OrderItem[] copy = new OrderItem[this.itemCount];
        System.arraycopy(this.items, 0, copy, 0, this.itemCount);
        return copy;
    }

    public String getOrderId() {
        return this.orderId;
    }

    public String getOrderDate() {
        return this.orderDate;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = validateCustomer(customer);
    }

    public int getItemCount() {
        return this.itemCount;
    }

    @Override
    public double calculateSubtotal() {
        double subtotal = 0.0;
        for (int i = 0; i < this.itemCount; i++) {
            subtotal += this.items[i].calculateLineTotal();
        }
        return subtotal;
    }

    @Override
    public double calculateTax() {
        return calculateSubtotal() * SERVICE_TAX_RATE;
    }

    @Override
    public double calculateGrandTotal() {
        return calculateSubtotal() + calculateTax();
    }

    @Override
    public String generateReceipt() {
        if (this.itemCount == 0) {
            throw new IllegalStateException("Cannot generate receipt for an empty order.");
        }
        if (this.customer == null) {
            throw new IllegalStateException("Cannot generate receipt without customer details.");
        }

        StringBuilder sb = new StringBuilder();
        sb.append("============================================================\n");
        sb.append("        Flower Shop Ordering System - Official Receipt      \n");
        sb.append("============================================================\n");
        sb.append("Order ID        : ").append(getOrderId()).append("\n");
        sb.append("Order Date      : ").append(getOrderDate()).append("\n");
        sb.append("Customer        : ").append(getCustomer().toString()).append("\n");
        sb.append("------------------------------------------------------------\n");
        sb.append("Items:\n");
        for (int i = 0; i < this.itemCount; i++) {
            OrderItem item = this.items[i];
            sb.append(String.format("%d. %s%n", i + 1, item.getProduct().getDetails()));
            sb.append(String.format("   Qty: %d | Line Total: RM %.2f%n",
                    item.getQuantity(), item.calculateLineTotal()));
            String msg = item.getGreetingCardMessage();
            sb.append("   Greeting Card: ")
              .append(msg.isEmpty() ? "(None)" : "\"" + msg + "\"")
              .append("\n");
        }
        sb.append("------------------------------------------------------------\n");
        sb.append(String.format("Subtotal        : RM %.2f%n", calculateSubtotal()));
        sb.append(String.format("Service Tax (6%%): RM %.2f%n", calculateTax()));
        sb.append(String.format("Grand Total     : RM %.2f%n", calculateGrandTotal()));
        sb.append("============================================================");
        return sb.toString();
    }
}
