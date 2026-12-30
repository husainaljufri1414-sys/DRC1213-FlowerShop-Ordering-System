package com.flowershop.io;

import com.flowershop.billing.FlowerBasket;
import com.flowershop.billing.PreservedFlower;
import com.flowershop.product.FlowerProduct;
import com.flowershop.product.FreshBouquet;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CatalogFileIO {

    private static final int INITIAL_CAPACITY = 16;

    public static void saveCatalog(String path, FlowerProduct[] products) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        Path filePath = Paths.get(path.trim());
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            if (products == null) {
                return;
            }
            for (FlowerProduct product : products) {
                if (product == null) {
                    continue;
                }
                String line;
                if (product instanceof FreshBouquet) {
                    FreshBouquet fb = (FreshBouquet) product;
                    line = String.join("|",
                            "FB",
                            sanitize(fb.getId()),
                            sanitize(fb.getName()),
                            String.valueOf(fb.getBasePrice()),
                            sanitize(fb.getFlowerType()),
                            sanitize(fb.getWrappingColor()),
                            String.valueOf(fb.getStemCount()));
                } else if (product instanceof PreservedFlower) {
                    PreservedFlower pf = (PreservedFlower) product;
                    line = String.join("|",
                            "PF",
                            sanitize(pf.getId()),
                            sanitize(pf.getName()),
                            String.valueOf(pf.getBasePrice()),
                            sanitize(pf.getGlassDomeType()),
                            String.valueOf(pf.isHasLedLight()));
                } else if (product instanceof FlowerBasket) {
                    FlowerBasket bk = (FlowerBasket) product;
                    line = String.join("|",
                            "BK",
                            sanitize(bk.getId()),
                            sanitize(bk.getName()),
                            String.valueOf(bk.getBasePrice()),
                            sanitize(bk.getBasketSize()),
                            String.valueOf(bk.isHasFruitAddOn()));
                } else {
                    continue;
                }
                writer.write(line);
                writer.newLine();
            }
        }
    }

    public static FlowerProduct[] loadCatalog(String path) throws IOException {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("File path must not be blank.");
        }
        Path filePath = Paths.get(path.trim());
        if (!Files.exists(filePath)) {
            return new FlowerProduct[0];
        }

        FlowerProduct[] buffer = new FlowerProduct[INITIAL_CAPACITY];
        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                FlowerProduct product = parseProductLine(trimmed);
                if (product == null) {
                    continue;
                }
                if (count == buffer.length) {
                    FlowerProduct[] grown = new FlowerProduct[buffer.length * 2];
                    System.arraycopy(buffer, 0, grown, 0, count);
                    buffer = grown;
                }
                buffer[count++] = product;
            }
        }

        FlowerProduct[] result = new FlowerProduct[count];
        System.arraycopy(buffer, 0, result, 0, count);
        return result;
    }

    private static FlowerProduct parseProductLine(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length < 6) {
            return null;
        }
        try {
            String type = parts[0].trim();
            String id = parts[1].trim();
            String name = parts[2].trim();
            double basePrice = Double.parseDouble(parts[3].trim());

            if ("FB".equalsIgnoreCase(type) && parts.length >= 7) {
                return new FreshBouquet(id, name, basePrice,
                        parts[4].trim(), parts[5].trim(),
                        Integer.parseInt(parts[6].trim()));
            } else if ("PF".equalsIgnoreCase(type)) {
                return new PreservedFlower(id, name, basePrice,
                        parts[4].trim(), Boolean.parseBoolean(parts[5].trim()));
            } else if ("BK".equalsIgnoreCase(type)) {
                return new FlowerBasket(id, name, basePrice,
                        parts[4].trim(), Boolean.parseBoolean(parts[5].trim()));
            }
        } catch (IllegalArgumentException ex) {
            return null;
        }
        return null;
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("|", "/").replace("\r", " ").replace("\n", " ").trim();
    }
}