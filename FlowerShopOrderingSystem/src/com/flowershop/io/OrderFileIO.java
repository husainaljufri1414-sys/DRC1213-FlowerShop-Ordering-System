package com.flowershop.io;

import com.flowershop.order.Customer;
import com.flowershop.order.Order;
import com.flowershop.order.OrderItem;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;

/**
 * UTF-8 pipe-delimited File I/O utility for persisting orders and computing UC-05 daily sales (FR-06, FR-07).
 * Uses pure String[] arrays without ArrayList to protect Member 3's Phase 2/3 array & File I/O rubric marks.
 * Traces to docs/icd.md (com.flowershop.io) — Member 3.
 */
public final class OrderFileIO {

    private static final int INITIAL_CAPACITY = 16;
    private static final int EXPECTED_COLUMNS = 9;

    private OrderFileIO() {
        // Static utility class
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", " ")
                .replace("\r", " ")
                .replace("\n", " ")
                .trim();
    }

    private static String buildItemSummary(OrderItem[] items) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.length; i++) {
            OrderItem item = items[i];
            if (i > 0) {
                sb.append("; ");
            }
            sb.append(sanitize(item.getProduct().getClass().getSimpleName()))
              .append("/")
              .append(sanitize(item.getProduct().getName()))
              .append(" x")
              .append(item.getQuantity());
            String card = sanitize(item.getGreetingCardMessage());
            if (!card.isEmpty()) {
                sb.append(" [Card: ").append(card).append("]");
            }
        }
        return sb.toString();
    }

    /**
     * Appends a confirmed Order record in 9-column UTF-8 pipe-delimited format (FR-06).
     * Format: ORDER_ID|YYYY-MM-DD HH:mm|CUSTOMER_ID|CUSTOMER_NAME|PHONE|ITEM_SUMMARY|SUBTOTAL|TAX|GRAND_TOTAL
     *
     * @param path  non-blank file path (e.g., "orders.txt")
     * @param order confirmed Order with at least one item and a bound Customer
     * @throws IOException if writing to disk fails
     */
    public static void appendOrder(String path, Order order) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        if (order == null) {
            throw new IllegalArgumentException("Order must not be null.");
        }
        if (order.getItemCount() == 0) {
            throw new IllegalStateException("Cannot save an empty order.");
        }
        Customer customer = order.getCustomer();
        if (customer == null) {
            throw new IllegalStateException("Cannot save an order without customer details.");
        }

        Path filePath = Paths.get(path.trim());
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        String record = String.join("|",
                sanitize(order.getOrderId()),
                sanitize(order.getOrderDate()),
                sanitize(customer.getCustomerId()),
                sanitize(customer.getName()),
                sanitize(customer.getPhoneNo()),
                buildItemSummary(order.getItems()),
                String.format(Locale.US, "%.2f", order.calculateSubtotal()),
                String.format(Locale.US, "%.2f", order.calculateTax()),
                String.format(Locale.US, "%.2f", order.calculateGrandTotal())
        );

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            writer.write(record);
            writer.newLine();
        }
    }

    /**
     * Loads all non-blank order lines from the UTF-8 orders file into a pure String[] array (FR-07).
     * Returns an empty String[0] gracefully if the file does not exist.
     *
     * @param path non-blank file path (e.g., "orders.txt")
     * @return exact-length array of non-blank order lines
     * @throws IOException if reading fails
     */
    public static String[] loadOrderLines(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        Path filePath = Paths.get(path.trim());
        if (!Files.exists(filePath)) {
            return new String[0];
        }

        String[] buffer = new String[INITIAL_CAPACITY];
        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (count == buffer.length) {
                    String[] grown = new String[buffer.length * 2];
                    System.arraycopy(buffer, 0, grown, 0, count);
                    buffer = grown;
                }
                buffer[count++] = trimmed;
            }
        }

        String[] result = new String[count];
        System.arraycopy(buffer, 0, result, 0, count);
        return result;
    }

    /**
     * Calculates cumulative grand-total revenue for orders matching datePrefix (UC-05 / FR-07).
     * If datePrefix is null or blank, sums all valid saved orders. Malformed lines or unparseable
     * amounts are skipped safely without throwing.
     *
     * @param path       non-blank file path (e.g., "orders.txt")
     * @param datePrefix optional YYYY-MM-DD prefix (null or blank = all dates)
     * @return cumulative revenue in RM (0.0 if file missing or no matching records)
     * @throws IOException if reading fails
     */
    public static double calculateDailySalesTotal(String path, String datePrefix) throws IOException {
        String[] lines = loadOrderLines(path);
        String filter = (datePrefix == null) ? "" : datePrefix.trim();
        double total = 0.0;

        for (int i = 0; i < lines.length; i++) {
            String[] parts = lines[i].split("\\|", -1);
            if (parts.length < EXPECTED_COLUMNS) {
                continue;
            }
            String orderDate = parts[1].trim();
            if (!filter.isEmpty() && !orderDate.startsWith(filter)) {
                continue;
            }
            try {
                double grandTotal = Double.parseDouble(parts[8].trim());
                if (!Double.isNaN(grandTotal) && !Double.isInfinite(grandTotal)) {
                    total += grandTotal;
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed grand total column
            }
        }
        return total;
    }
}
