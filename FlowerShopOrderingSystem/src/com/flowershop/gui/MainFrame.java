package com.flowershop.gui;

import com.flowershop.billing.FlowerBasket;
import com.flowershop.billing.PreservedFlower;
import com.flowershop.io.CatalogFileIO;
import com.flowershop.order.Order;
import com.flowershop.product.Catalog;
import com.flowershop.product.FlowerProduct;
import com.flowershop.product.FreshBouquet;
import java.awt.BorderLayout;
import java.awt.Font;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class MainFrame extends JFrame {

    private static final String CATALOG_PATH = "catalog.txt";
    private static final String CUSTOMERS_PATH = "customers.txt";
    private static final String ORDERS_PATH = "orders.txt";

    private final Catalog catalog = new Catalog();
    private int orderSequence = 1;
    private Order activeOrder;

    private final JLabel headerStatusLabel = new JLabel();
    private final CatalogPanel catalogPanel;
    private final CartPanel cartPanel;
    private final DailySalesPanel dailySalesPanel;

    public MainFrame() {
        super("UMPSA DRC1213 - Flower Shop Ordering System");
        loadOrSeedCatalog();
        this.activeOrder = new Order(nextOrderId());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header bar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel titleLabel = new JLabel("Flower Shop Ordering System");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        headerStatusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(headerStatusLabel, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // Tabs
        this.catalogPanel = new CatalogPanel(catalog, activeOrder, new Runnable() {
            @Override
            public void run() {
                cartPanel.refresh();
                updateStatusHeader();
            }
        });

        this.cartPanel = new CartPanel(activeOrder, CUSTOMERS_PATH, ORDERS_PATH,
                new Runnable() {
                    @Override
                    public void run() {
                        updateStatusHeader();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        startNewOrder();
                    }
                });

        this.dailySalesPanel = new DailySalesPanel(ORDERS_PATH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("1. Catalog (UC-01 / UC-02)", catalogPanel);
        tabbedPane.addTab("2. Cart & Checkout (UC-03 / UC-04)", cartPanel);
        tabbedPane.addTab("3. Daily Sales (UC-05)", dailySalesPanel);
        add(tabbedPane, BorderLayout.CENTER);

        updateStatusHeader();
    }

    private void loadOrSeedCatalog() {
        try {
            FlowerProduct[] loaded = CatalogFileIO.loadCatalog(CATALOG_PATH);
            if (loaded.length > 0) {
                for (FlowerProduct p : loaded) {
                    catalog.addProduct(p);
                }
                return;
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null,
                    "Warning: Unable to load catalog.txt (" + ex.getMessage() + "). Using default catalog.",
                    "Catalog Warning", JOptionPane.WARNING_MESSAGE);
        }

        // Seed default products matching Phase 2 CLI Figure 8.1
        catalog.addProduct(new FreshBouquet("FB01", "Classic Rose Bouquet", 25.00, "Red Rose", "Blush Pink", 12));
        catalog.addProduct(new FreshBouquet("FB02", "Sunny Sunflower Bouquet", 20.00, "Sunflower", "Kraft Paper", 6));
        catalog.addProduct(new PreservedFlower("PF01", "Eternal Rose Dome", 80.00, "Standard", false));
        catalog.addProduct(new PreservedFlower("PF02", "Royal Crystal Rose", 95.00, "Crystal", true));
        catalog.addProduct(new FlowerBasket("BK01", "Spring Blossom Basket", 70.00, "Small", false));
        catalog.addProduct(new FlowerBasket("BK02", "Grand Festive Hamper", 90.00, "Large", true));

        try {
            CatalogFileIO.saveCatalog(CATALOG_PATH, catalog.getAllProducts());
        } catch (IOException ex) {
            // ignore save failure on first seed
        }
    }

    private String nextOrderId() {
        return String.format("ORD-%04d", orderSequence++);
    }

    private void startNewOrder() {
        activeOrder = new Order(nextOrderId());
        catalogPanel.setOrder(activeOrder);
        cartPanel.setOrder(activeOrder);
        dailySalesPanel.refreshSalesData();
        updateStatusHeader();
    }

    private void updateStatusHeader() {
        headerStatusLabel.setText(String.format("Active Order: %s  |  Cart Items: %d / 20",
                activeOrder.getOrderId(), activeOrder.getItemCount()));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
            }
        });
    }
}