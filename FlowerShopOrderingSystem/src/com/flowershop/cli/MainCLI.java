package com.flowershop.cli;

import com.flowershop.billing.FlowerBasket;
import com.flowershop.billing.Payable;
import com.flowershop.billing.PreservedFlower;
import com.flowershop.io.OrderFileIO;
import com.flowershop.order.Customer;
import com.flowershop.order.Order;
import com.flowershop.order.OrderItem;
import com.flowershop.product.Catalog;
import com.flowershop.product.FlowerProduct;
import com.flowershop.product.FreshBouquet;
import java.io.IOException;
import java.util.Scanner;

/**
 * Phase 2 Command-Line Interface for the UMPSA DRC1213 Flower Shop Ordering System.
 * Supports Customer ordering (UC-01..UC-04), Florist daily sales summary (UC-05),
 * and non-crashing invalid-input recovery (NFR-02).
 */
public class MainCLI {

    private static final String DEFAULT_ORDERS_PATH = "orders.txt";

    private final String ordersPath;
    private final Catalog catalog;
    private final Scanner scanner;
    private Order currentOrder;
    private int nextOrderSequence;

    public static void main(String[] args) {
        String path = (args != null && args.length > 0 && !args[0].trim().isEmpty())
                ? args[0].trim()
                : DEFAULT_ORDERS_PATH;
        new MainCLI(path).run();
    }

    public MainCLI(String ordersPath) {
        this.ordersPath = (ordersPath == null || ordersPath.trim().isEmpty())
                ? DEFAULT_ORDERS_PATH
                : ordersPath.trim();
        this.scanner = new Scanner(System.in);
        this.catalog = createDefaultCatalog();

        int initialCounter = 1;
        try {
            initialCounter = OrderFileIO.loadOrderLines(this.ordersPath).length + 1;
        } catch (IOException ex) {
            System.out.println("Warning: Could not read existing orders from " + this.ordersPath
                    + " (" + ex.getMessage() + "). Starting order sequence at 1.");
        }
        this.nextOrderSequence = initialCounter;
        this.currentOrder = startNewOrder();
    }

    private static Catalog createDefaultCatalog() {
        Catalog defaultCatalog = new Catalog();
        defaultCatalog.addProduct(new FreshBouquet(
                "FB01", "Classic Rose Bouquet", 25.00, "Red Rose", "Blush Pink", 12));
        defaultCatalog.addProduct(new FreshBouquet(
                "FB02", "Sunny Sunflower Bouquet", 20.00, "Sunflower", "Kraft Paper", 6));
        defaultCatalog.addProduct(new PreservedFlower(
                "PF01", "Eternal Rose Dome", 80.00, "Standard", false));
        defaultCatalog.addProduct(new PreservedFlower(
                "PF02", "Royal Crystal Rose", 95.00, "Crystal", true));
        defaultCatalog.addProduct(new FlowerBasket(
                "BK01", "Spring Blossom Basket", 70.00, "Small", false));
        defaultCatalog.addProduct(new FlowerBasket(
                "BK02", "Grand Festive Hamper", 90.00, "Large", true));
        return defaultCatalog;
    }

    private Order startNewOrder() {
        String orderId = String.format("ORD-%04d", this.nextOrderSequence++);
        return new Order(orderId);
    }

    public void run() {
        System.out.println("============================================================");
        System.out.println("       UMPSA DRC1213 Flower Shop Ordering System (CLI)      ");
        System.out.println("============================================================");

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInRange("Select an option (0-5): ", 0, 5);
            if (choice == -1) {
                break; // Clean EOF exit
            }
            switch (choice) {
                case 1:
                    handleViewCatalog();
                    break;
                case 2:
                    handleCustomizeAndAddToCart();
                    break;
                case 3:
                    handleViewAndManageCart();
                    break;
                case 4:
                    handleCheckout();
                    break;
                case 5:
                    handleDailySalesSummary();
                    break;
                case 0:
                    System.out.println("Thank you for using Flower Shop Ordering System. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid menu option. Please enter a number from 0 to 5.");
                    break;
            }
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("--- Main Menu (Active Cart: " + this.currentOrder.getOrderId()
                + " | Items: " + this.currentOrder.getItemCount() + ") ---");
        System.out.println("1. View Flower Catalog (UC-01)");
        System.out.println("2. Select & Customize Product and Add to Cart (UC-02 / UC-03)");
        System.out.println("3. View Cart / Remove Item (UC-03)");
        System.out.println("4. Checkout & Generate Receipt (UC-03 / UC-04)");
        System.out.println("5. Florist: View Daily Sales Summary (UC-05)");
        System.out.println("0. Exit");
    }

    private void handleViewCatalog() {
        System.out.println();
        System.out.println("=== Flower Product Catalog ===");
        FlowerProduct[] products = this.catalog.getAllProducts();
        if (products.length == 0) {
            System.out.println("Catalog is currently empty.");
            return;
        }
        for (int i = 0; i < products.length; i++) {
            System.out.println((i + 1) + ". " + products[i].getDetails());
        }
    }

    private void handleCustomizeAndAddToCart() {
        handleViewCatalog();
        FlowerProduct template = null;
        while (template == null) {
            String input = readLineSafe("Enter Product ID to customize (or 0 to cancel): ");
            if (input == null || "0".equals(input.trim())) {
                System.out.println("Product selection cancelled.");
                return;
            }
            template = this.catalog.findById(input);
            if (template == null) {
                System.out.println("Product ID not found: '" + input.trim() + "'. Please try again.");
            }
        }

        FlowerProduct customized = customizeProduct(template);
        if (customized == null) {
            return;
        }

        System.out.printf("Customized Product: %s%n", customized.getDetails());
        System.out.printf("Calculated Unit Price: RM %.2f%n", customized.calculatePrice());

        int quantity = readPositiveInt("Enter quantity (positive integer): ");
        if (quantity == -1) {
            return;
        }

        String cardMsg = readLineSafe("Enter optional greeting card message (press Enter for none): ");
        if (cardMsg == null) {
            return;
        }

        try {
            this.currentOrder.addItem(customized, quantity, cardMsg);
            System.out.printf("Added to cart! Active cart now has %d item(s).%n",
                    this.currentOrder.getItemCount());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            System.out.println("Could not add item to cart: " + ex.getMessage());
        }
    }

    private FlowerProduct customizeProduct(FlowerProduct template) {
        System.out.println();
        System.out.println("Customizing: " + template.getDetails());

        if (template instanceof FreshBouquet) {
            FreshBouquet src = (FreshBouquet) template;
            FreshBouquet copy = new FreshBouquet(
                    src.getId(), src.getName(), src.getBasePrice(),
                    src.getFlowerType(), src.getWrappingColor(), src.getStemCount());

            while (true) {
                String flowerType = readNonBlank("Enter flower type (e.g., Red Rose): ");
                if (flowerType == null) {
                    return null;
                }
                try {
                    copy.setFlowerType(flowerType);
                    break;
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid input: " + ex.getMessage());
                }
            }

            while (true) {
                int stemCount = readPositiveInt("Enter stem count (positive integer): ");
                if (stemCount == -1) {
                    return null;
                }
                try {
                    copy.setStemCount(stemCount);
                    break;
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid input: " + ex.getMessage());
                }
            }

            while (true) {
                String wrappingColor = readNonBlank("Enter wrapping color (e.g., Blush Pink): ");
                if (wrappingColor == null) {
                    return null;
                }
                try {
                    copy.setWrappingColor(wrappingColor);
                    break;
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid input: " + ex.getMessage());
                }
            }
            return copy;
        }

        if (template instanceof PreservedFlower) {
            PreservedFlower src = (PreservedFlower) template;
            PreservedFlower copy = new PreservedFlower(
                    src.getId(), src.getName(), src.getBasePrice(),
                    src.getGlassDomeType(), src.isHasLedLight());

            while (true) {
                String dome = readLineSafe("Enter glass dome type (Standard / Crystal): ");
                if (dome == null) {
                    return null;
                }
                try {
                    copy.setGlassDomeType(dome);
                    break;
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid input: " + ex.getMessage());
                }
            }

            Boolean hasLed = readYesNo("Include LED light add-on (+RM 15.00)? (y/n): ");
            if (hasLed == null) {
                return null;
            }
            copy.setHasLedLight(hasLed);
            return copy;
        }

        if (template instanceof FlowerBasket) {
            FlowerBasket src = (FlowerBasket) template;
            FlowerBasket copy = new FlowerBasket(
                    src.getId(), src.getName(), src.getBasePrice(),
                    src.getBasketSize(), src.isHasFruitAddOn());

            while (true) {
                String size = readLineSafe("Enter basket size (Small / Medium / Large): ");
                if (size == null) {
                    return null;
                }
                try {
                    copy.setBasketSize(size);
                    break;
                } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid input: " + ex.getMessage());
                }
            }

            Boolean hasFruit = readYesNo("Include fruit add-on (+RM 30.00)? (y/n): ");
            if (hasFruit == null) {
                return null;
            }
            copy.setHasFruitAddOn(hasFruit);
            return copy;
        }

        return template;
    }

    private void handleViewAndManageCart() {
        System.out.println();
        System.out.println("=== Shopping Cart (" + this.currentOrder.getOrderId() + ") ===");
        OrderItem[] items = this.currentOrder.getItems();
        if (items.length == 0) {
            System.out.println("Your cart is currently empty.");
            return;
        }

        for (int i = 0; i < items.length; i++) {
            System.out.printf("%d. %s%n", i + 1, items[i].toString());
        }
        System.out.println("------------------------------------------------------------");
        System.out.printf("Subtotal        : RM %.2f%n", this.currentOrder.calculateSubtotal());
        System.out.printf("Service Tax (6%%): RM %.2f%n", this.currentOrder.calculateTax());
        System.out.printf("Grand Total     : RM %.2f%n", this.currentOrder.calculateGrandTotal());

        int removeChoice = readIntInRange(
                "Enter item number to remove (1-" + items.length + ", or 0 to keep all): ",
                0, items.length);
        if (removeChoice <= 0) {
            return;
        }
        try {
            this.currentOrder.removeItemAt(removeChoice - 1);
            System.out.println("Removed item #" + removeChoice + " from cart.");
        } catch (IndexOutOfBoundsException ex) {
            System.out.println("Invalid item index: " + ex.getMessage());
        }
    }

    private void handleCheckout() {
        System.out.println();
        if (this.currentOrder.getItemCount() == 0) {
            System.out.println("Cart is empty. Add at least one item before checkout.");
            return;
        }

        System.out.println("=== Checkout: Customer Details (FR-03) ===");
        Customer customer = null;
        while (customer == null) {
            String custId = readLineSafe("Enter Customer ID (e.g., C001): ");
            if (custId == null) {
                return;
            }
            String custName = readLineSafe("Enter Customer Full Name: ");
            if (custName == null) {
                return;
            }
            String phoneNo = readLineSafe("Enter Phone Number (9-15 digits/hyphens, e.g., 012-3456789): ");
            if (phoneNo == null) {
                return;
            }
            try {
                customer = new Customer(custId, custName, phoneNo);
            } catch (IllegalArgumentException ex) {
                System.out.println("Validation error: " + ex.getMessage() + " Please re-enter customer details.");
            }
        }

        this.currentOrder.setCustomer(customer);

        try {
            OrderFileIO.appendOrder(this.ordersPath, this.currentOrder);
            System.out.println("Order saved to " + this.ordersPath + ".");
        } catch (IOException ex) {
            System.out.println("Warning: Failed to save order to " + this.ordersPath
                    + " (" + ex.getMessage() + "). Receipt will still be displayed.");
        }

        Payable payable = this.currentOrder;
        System.out.println();
        System.out.println(payable.generateReceipt());

        this.currentOrder = startNewOrder();
        System.out.println("Cart cleared. Ready for next order (" + this.currentOrder.getOrderId() + ").");
    }

    private void handleDailySalesSummary() {
        System.out.println();
        System.out.println("=== Florist: Daily Sales Summary (UC-05) ===");
        String datePrefix = readLineSafe("Enter date filter (YYYY-MM-DD) or press Enter for all orders: ");
        if (datePrefix == null) {
            return;
        }
        String filter = datePrefix.trim();

        try {
            String[] lines = OrderFileIO.loadOrderLines(this.ordersPath);
            double totalRevenue = OrderFileIO.calculateDailySalesTotal(this.ordersPath, filter);

            int matchedCount = 0;
            for (int i = 0; i < lines.length; i++) {
                String[] parts = lines[i].split("\\|", -1);
                if (parts.length < 9) {
                    continue;
                }
                String orderDate = parts[1].trim();
                if (!filter.isEmpty() && !orderDate.startsWith(filter)) {
                    continue;
                }
                double grandTotal;
                try {
                    grandTotal = Double.parseDouble(parts[8].trim());
                    if (Double.isNaN(grandTotal) || Double.isInfinite(grandTotal)) {
                        continue;
                    }
                } catch (NumberFormatException ignored) {
                    continue;
                }
                matchedCount++;
                System.out.printf("%d. %s | %s | %s (%s) | Grand Total: RM %.2f%n",
                        matchedCount,
                        parts[0].trim(),
                        orderDate,
                        parts[3].trim(),
                        parts[2].trim(),
                        grandTotal);
            }

            if (matchedCount == 0) {
                System.out.println(filter.isEmpty()
                        ? "No saved orders found in " + this.ordersPath + "."
                        : "No saved orders found for date '" + filter + "'.");
            }
            System.out.println("------------------------------------------------------------");
            System.out.println("Filter          : " + (filter.isEmpty() ? "ALL DATES" : filter));
            System.out.println("Total Orders    : " + matchedCount);
            System.out.printf("Total Revenue   : RM %.2f%n", totalRevenue);
        } catch (IOException ex) {
            System.out.println("Error reading orders file (" + this.ordersPath + "): " + ex.getMessage());
        }
    }

    private String readLineSafe(String prompt) {
        System.out.print(prompt);
        if (!this.scanner.hasNextLine()) {
            return null;
        }
        return this.scanner.nextLine();
    }

    private String readNonBlank(String prompt) {
        while (true) {
            String line = readLineSafe(prompt);
            if (line == null) {
                return null;
            }
            if (!line.trim().isEmpty()) {
                return line.trim();
            }
            System.out.println("Invalid input: value must not be blank. Please try again.");
        }
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            String line = readLineSafe(prompt);
            if (line == null) {
                return -1;
            }
            try {
                int value = Integer.parseInt(line.trim());
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Invalid input: please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input: please enter a valid integer.");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            String line = readLineSafe(prompt);
            if (line == null) {
                return -1;
            }
            try {
                int value = Integer.parseInt(line.trim());
                if (value > 0) {
                    return value;
                }
                System.out.println("Invalid input: please enter a positive integer greater than zero.");
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input: please enter a positive integer.");
            }
        }
    }

    private Boolean readYesNo(String prompt) {
        while (true) {
            String line = readLineSafe(prompt);
            if (line == null) {
                return null;
            }
            String trimmed = line.trim();
            if ("y".equalsIgnoreCase(trimmed) || "yes".equalsIgnoreCase(trimmed)) {
                return Boolean.TRUE;
            }
            if ("n".equalsIgnoreCase(trimmed) || "no".equalsIgnoreCase(trimmed)) {
                return Boolean.FALSE;
            }
            System.out.println("Invalid input: please enter 'y' or 'n'.");
        }
    }
}
