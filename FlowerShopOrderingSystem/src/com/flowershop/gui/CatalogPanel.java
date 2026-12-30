package com.flowershop.gui;

import com.flowershop.billing.FlowerBasket;
import com.flowershop.billing.PreservedFlower;
import com.flowershop.order.Order;
import com.flowershop.product.Catalog;
import com.flowershop.product.FlowerProduct;
import com.flowershop.product.FreshBouquet;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

public class CatalogPanel extends JPanel {

    private static final String CARD_FB = "FB";
    private static final String CARD_PF = "PF";
    private static final String CARD_BK = "BK";

    private final Catalog catalog;
    private Order order;
    private final Runnable onCartUpdated;
    private FlowerProduct[] products;

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> productList = new JList<>(listModel);
    private final JLabel detailsLabel = new JLabel("Select a product to customize.");
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel optionCardPanel = new JPanel(cardLayout);

    // FreshBouquet fields
    private final JTextField flowerTypeField = new JTextField();
    private final JTextField wrappingColorField = new JTextField();
    private final JTextField stemCountField = new JTextField();

    // PreservedFlower fields
    private final JComboBox<String> domeTypeCombo = new JComboBox<>(new String[]{"Standard", "Crystal"});
    private final JCheckBox ledCheckBox = new JCheckBox("Include LED Light (+RM 15.00)");

    // FlowerBasket fields
    private final JComboBox<String> basketSizeCombo = new JComboBox<>(new String[]{"Small", "Medium", "Large"});
    private final JCheckBox fruitCheckBox = new JCheckBox("Include Fruit Add-On (+RM 30.00)");

    // Common fields
    private final JTextField qtyField = new JTextField("1");
    private final JTextField cardMsgField = new JTextField();
    private final JLabel unitPriceLabel = new JLabel("Unit Price: RM 0.00");

    public CatalogPanel(Catalog catalog, Order order, Runnable onCartUpdated) {
        this.catalog = catalog;
        this.order = order;
        this.onCartUpdated = onCartUpdated;

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        initUI();
        reloadCatalogList();
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    private void initUI() {
        Font bodyFont = new Font("SansSerif", Font.PLAIN, 13);
        Font boldFont = new Font("SansSerif", Font.BOLD, 13);

        // Left: Product catalog list (UC-01)
        productList.setFont(bodyFont);
        productList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScroll = new JScrollPane(productList);
        listScroll.setBorder(BorderFactory.createTitledBorder("Flower Product Catalog (UC-01)"));
        listScroll.setPreferredSize(new Dimension(380, 320));
        add(listScroll, BorderLayout.WEST);

        // Right: Customization panel (UC-02)
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Customize Selected Product (UC-02)"));

        detailsLabel.setFont(boldFont);
        rightPanel.add(detailsLabel, BorderLayout.NORTH);

        // Card 1: FreshBouquet
        JPanel fbPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        fbPanel.add(makeLabel("Flower Type:", bodyFont));
        flowerTypeField.setFont(bodyFont);
        fbPanel.add(flowerTypeField);
        fbPanel.add(makeLabel("Wrapping Color:", bodyFont));
        wrappingColorField.setFont(bodyFont);
        fbPanel.add(wrappingColorField);
        fbPanel.add(makeLabel("Stem Count (+RM 3.50/stem):", bodyFont));
        stemCountField.setFont(bodyFont);
        fbPanel.add(stemCountField);

        // Card 2: PreservedFlower
        JPanel pfPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        pfPanel.add(makeLabel("Glass Dome Type:", bodyFont));
        domeTypeCombo.setFont(bodyFont);
        pfPanel.add(domeTypeCombo);
        pfPanel.add(makeLabel("LED Option:", bodyFont));
        ledCheckBox.setFont(bodyFont);
        pfPanel.add(ledCheckBox);

        // Card 3: FlowerBasket
        JPanel bkPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        bkPanel.add(makeLabel("Basket Size:", bodyFont));
        basketSizeCombo.setFont(bodyFont);
        bkPanel.add(basketSizeCombo);
        bkPanel.add(makeLabel("Add-On Option:", bodyFont));
        fruitCheckBox.setFont(bodyFont);
        bkPanel.add(fruitCheckBox);

        optionCardPanel.add(fbPanel, CARD_FB);
        optionCardPanel.add(pfPanel, CARD_PF);
        optionCardPanel.add(bkPanel, CARD_BK);

        JPanel commonPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        commonPanel.add(makeLabel("Quantity:", bodyFont));
        qtyField.setFont(bodyFont);
        commonPanel.add(qtyField);
        commonPanel.add(makeLabel("Greeting Card (Optional):", bodyFont));
        cardMsgField.setFont(bodyFont);
        commonPanel.add(cardMsgField);
        unitPriceLabel.setFont(boldFont);
        commonPanel.add(unitPriceLabel);
        commonPanel.add(new JLabel(""));

        // Balut formStack dalam formTopWrapper (NORTH) supaya kotak input tak memanjang
        JPanel formStack = new JPanel(new BorderLayout(8, 12));
        formStack.add(optionCardPanel, BorderLayout.NORTH);
        formStack.add(commonPanel, BorderLayout.CENTER);

        JPanel formTopWrapper = new JPanel(new BorderLayout());
        formTopWrapper.add(formStack, BorderLayout.NORTH);
        rightPanel.add(formTopWrapper, BorderLayout.CENTER);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton previewBtn = new JButton("Calculate Unit Price");
        previewBtn.setFont(bodyFont);
        JButton addToCartBtn = new JButton("Add to Cart");
        addToCartBtn.setFont(boldFont);
        buttonBar.add(previewBtn);
        buttonBar.add(addToCartBtn);
        rightPanel.add(buttonBar, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.CENTER);

        // ListSelectionListener
        productList.addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    loadSelectedProductIntoForm();
                }
            }
        });

        // ActionListeners
        previewBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePreviewPrice();
            }
        });

        addToCartBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleAddToCart();
            }
        });
    }

    public void reloadCatalogList() {
        products = catalog.getAllProducts();
        listModel.clear();
        for (FlowerProduct p : products) {
            listModel.addElement(String.format("[%s] %s (Base: RM %.2f)",
                    p.getId(), p.getName(), p.getBasePrice()));
        }
        if (products.length > 0) {
            productList.setSelectedIndex(0);
        }
    }

    private void loadSelectedProductIntoForm() {
        int idx = productList.getSelectedIndex();
        if (idx < 0 || idx >= products.length) {
            return;
        }
        FlowerProduct p = products[idx];
        detailsLabel.setText(String.format("Selected: [%s] %s (Base: RM %.2f)",
                p.getId(), p.getName(), p.getBasePrice()));

        if (p instanceof FreshBouquet) {
            FreshBouquet fb = (FreshBouquet) p;
            flowerTypeField.setText(fb.getFlowerType());
            wrappingColorField.setText(fb.getWrappingColor());
            stemCountField.setText(String.valueOf(fb.getStemCount()));
            cardLayout.show(optionCardPanel, CARD_FB);
        } else if (p instanceof PreservedFlower) {
            PreservedFlower pf = (PreservedFlower) p;
            domeTypeCombo.setSelectedItem(pf.getGlassDomeType());
            ledCheckBox.setSelected(pf.isHasLedLight());
            cardLayout.show(optionCardPanel, CARD_PF);
        } else if (p instanceof FlowerBasket) {
            FlowerBasket bk = (FlowerBasket) p;
            basketSizeCombo.setSelectedItem(bk.getBasketSize());
            fruitCheckBox.setSelected(bk.isHasFruitAddOn());
            cardLayout.show(optionCardPanel, CARD_BK);
        }
        unitPriceLabel.setText(String.format("Unit Price: RM %.2f", p.calculatePrice()));
        qtyField.setText("1");
        cardMsgField.setText("");
    }

    private FlowerProduct buildCustomizedCopy(FlowerProduct template) {
        if (template instanceof FreshBouquet) {
            int stems;
            try {
                stems = Integer.parseInt(stemCountField.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Stem count must be a positive integer.");
            }
            return new FreshBouquet(
                    template.getId(),
                    template.getName(),
                    template.getBasePrice(),
                    flowerTypeField.getText(),
                    wrappingColorField.getText(),
                    stems);
        } else if (template instanceof PreservedFlower) {
            String dome = String.valueOf(domeTypeCombo.getSelectedItem());
            return new PreservedFlower(
                    template.getId(),
                    template.getName(),
                    template.getBasePrice(),
                    dome,
                    ledCheckBox.isSelected());
        } else {
            String size = String.valueOf(basketSizeCombo.getSelectedItem());
            return new FlowerBasket(
                    template.getId(),
                    template.getName(),
                    template.getBasePrice(),
                    size,
                    fruitCheckBox.isSelected());
        }
    }

    private void handlePreviewPrice() {
        int idx = productList.getSelectedIndex();
        if (idx < 0 || idx >= products.length) {
            showError("Please select a product from the catalog first.");
            return;
        }
        try {
            FlowerProduct customized = buildCustomizedCopy(products[idx]);
            unitPriceLabel.setText(String.format("Unit Price: RM %.2f", customized.calculatePrice()));
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddToCart() {
        int idx = productList.getSelectedIndex();
        if (idx < 0 || idx >= products.length) {
            showError("Please select a product from the catalog first.");
            return;
        }
        try {
            FlowerProduct customized = buildCustomizedCopy(products[idx]);
            int qty;
            try {
                qty = Integer.parseInt(qtyField.getText().trim());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Quantity must be a positive integer.");
            }
            String message = cardMsgField.getText().trim();

            order.addItem(customized, qty, message);
            unitPriceLabel.setText(String.format("Unit Price: RM %.2f", customized.calculatePrice()));
            if (onCartUpdated != null) {
                onCartUpdated.run();
            }
            JOptionPane.showMessageDialog(this,
                    String.format("Added %d x %s to cart.\nUnit Price: RM %.2f",
                            qty, customized.getName(), customized.calculatePrice()),
                    "Added to Cart", JOptionPane.INFORMATION_MESSAGE);
            qtyField.setText("1");
            cardMsgField.setText("");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private JLabel makeLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Input Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}