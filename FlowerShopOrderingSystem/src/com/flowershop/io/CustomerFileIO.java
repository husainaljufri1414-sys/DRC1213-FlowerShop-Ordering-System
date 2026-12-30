package com.flowershop.io;

import com.flowershop.order.Customer;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class CustomerFileIO {

    private static final int INITIAL_CAPACITY = 16;

    public static void appendCustomer(String path, Customer customer) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer must not be null.");
        }

        Path filePath = Paths.get(path.trim());
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        String line = String.join("|",
                sanitize(customer.getCustomerId()),
                sanitize(customer.getName()),
                sanitize(customer.getPhoneNo()));

        try (BufferedWriter writer = Files.newBufferedWriter(
                filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        }
    }

    public static Customer[] loadCustomers(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        Path filePath = Paths.get(path.trim());
        if (!Files.exists(filePath)) {
            return new Customer[0];
        }

        Customer[] buffer = new Customer[INITIAL_CAPACITY];
        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                String[] parts = trimmed.split("\\|", -1);
                if (parts.length < 3) {
                    continue;
                }
                try {
                    Customer customer = new Customer(parts[0].trim(), parts[1].trim(), parts[2].trim());
                    if (count == buffer.length) {
                        Customer[] grown = new Customer[buffer.length * 2];
                        System.arraycopy(buffer, 0, grown, 0, count);
                        buffer = grown;
                    }
                    buffer[count++] = customer;
                } catch (IllegalArgumentException ex) {
                    // skip malformed customer row safely
                }
            }
        }

        Customer[] result = new Customer[count];
        System.arraycopy(buffer, 0, result, 0, count);
        return result;
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }
}