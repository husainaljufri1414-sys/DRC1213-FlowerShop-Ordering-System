package com.flowershop.gui;

import com.flowershop.billing.Payable;
import com.flowershop.io.CustomerFileIO;
import com.flowershop.order.Customer;
import com.flowershop.order.Order;
import com.flowershop.order.OrderItem;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class CartPanel extends JPanel {

    private Order order;
    private final String customersPath;
    private final String ordersPath;
    private final Runnable onCartUpdated;
    private final Runnable onOrderCompleted;

    private final DefaultTableModel tableModel;
    private final JTable cartTable;
    private final JLabel subtotalLabel = new JLabel("Subtotal: RM 0.00");
    private final JLabel taxLabel = new JLabel("Service Tax (6%): RM 0.00");
    private final JLabel grandTotalLabel = new JLabel("Grand Total: RM 0.00");

    private final JTextField customerIdField = new JTextField();
    private final JTextField customerNameField = new JTextField();
    private final JTextField phoneField = new JTextField();

    public CartPanel(Order order, String customersPath, String ordersPath,
                     Runnable onCartUpdated, Runnable onOrderCompleted) {
        this.order = order;
        this.customersPath = customersPath;
        this.ordersPath = ordersPath;
        this.onCartUpdated = onCartUpdated;
        this.onOrderCompleted = onOrderCompleted;

        String[] columns = {"#", "ID", "Product", "Details", "Qty", "Unit (RM)", "Line Total (RM)", "Greeting Card"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.cartTable = new JTable(tableModel);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        initUI();
        refresh();
    }

    public void setOrder(Order order) {
        this.order = order;
        refresh();
    }

    private void initUI() {
        Font bodyFont = new Font("SansSerif", Font.PLAIN, 13);
        Font boldFont = new Font("SansSerif", Font.BOLD, 13);

        // Center: Cart JTable
        cartTable.setFont(bodyFont);
        cartTable.getTableHeader().setFont(boldFont);
        cartTable.setRowHeight(24);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(cartTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Shopping Cart - Max 20 Items (UC-03)"));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom container: Actions + Customer details + Totals
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));

        JPanel cartActionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton removeBtn = new JButton("Remove Selected Item");
        removeBtn.setFont(bodyFont);
        cartActionBar.add(removeBtn);

        JPanel totalsPanel = new JPanel(new GridLayout(1, 3, 12, 4));
        subtotalLabel.setFont(bodyFont);
        taxLabel.setFont(bodyFont);
        grandTotalLabel.setFont(boldFont);
        totalsPanel.add(subtotalLabel);
        totalsPanel.add(taxLabel);
        totalsPanel.add(grandTotalLabel);

        JPanel topOfBottom = new JPanel(new BorderLayout());
        topOfBottom.add(cartActionBar, BorderLayout.WEST);
        topOfBottom.add(totalsPanel, BorderLayout.EAST);
        bottomPanel.add(topOfBottom, BorderLayout.NORTH);

        JPanel customerPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        customerPanel.setBorder(BorderFactory.createTitledBorder("Customer Details (FR-03)"));
        customerPanel.add(makeLabel("Customer ID (e.g., C001):", bodyFont));
        customerIdField.setFont(bodyFont);
        customerPanel.add(customerIdField);
        customerPanel.add(makeLabel("Customer Full Name:", bodyFont));
        customerNameField.setFont(bodyFont);
        customerPanel.add(customerNameField);
        customerPanel.add(makeLabel("Phone No (9-15 digits/hyphens):", bodyFont));
        phoneField.setFont(bodyFont);
        customerPanel.add(phoneField);
        bottomPanel.add(customerPanel, BorderLayout.CENTER);

        JPanel checkoutBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton placeOrderBtn = new JButton("Place Order & Checkout");
        placeOrderBtn.setFont(boldFont);
        checkoutBar.add(placeOrderBtn);
        bottomPanel.add(checkoutBar, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        removeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleRemoveItem();
            }
        });

        placeOrderBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePlaceOrder();
            }
        });
    }

    public void refresh() {
        tableModel.setRowCount(0);
        OrderItem[] items = order.getItems();
        for (int i = 0; i < items.length; i++) {
            OrderItem item = items[i];
            tableModel.addRow(new Object[]{
                i + 1,
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getDetails(),
                item.getQuantity(),
                String.format("%.2f", item.getProduct().calculatePrice()),
                String.format("%.2f", item.calculateLineTotal()),
                item.getGreetingCardMessage()
            });
        }

        Payable payable = order;
        subtotalLabel.setText(String.format("Subtotal: RM %.2f", payable.calculateSubtotal()));
        taxLabel.setText(String.format("Service Tax (6%%): RM %.2f", payable.calculateTax()));
        grandTotalLabel.setText(String.format("Grand Total: RM %.2f", payable.calculateGrandTotal()));
    }

    private void handleRemoveItem() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a cart row to remove.",
                    "Remove Item", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            order.removeItemAt(selectedRow);
            refresh();
            if (onCartUpdated != null) {
                onCartUpdated.run();
            }
        } catch (IndexOutOfBoundsException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Remove Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handlePlaceOrder() {
        if (order.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "Cart is empty. Please add at least one item.",
                    "Checkout Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Customer customer;
        try {
            customer = new Customer(
                    customerIdField.getText(),
                    customerNameField.getText(),
                    phoneField.getText());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid Customer Details", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            CustomerFileIO.appendCustomer(customersPath, customer);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Warning: Failed to save customer record (" + ex.getMessage() + ").",
                    "Storage Warning", JOptionPane.WARNING_MESSAGE);
        }

        order.setCustomer(customer);

        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        CheckoutDialog dialog = new CheckoutDialog(owner, order, ordersPath);
        dialog.setVisible(true);

        // Reset session after receipt dialog closes so same order is not saved twice
        customerIdField.setText("");
        customerNameField.setText("");
        phoneField.setText("");
        if (onOrderCompleted != null) {
            onOrderCompleted.run();
        }
    }

    private JLabel makeLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }
}