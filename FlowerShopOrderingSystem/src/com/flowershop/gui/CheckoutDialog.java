package com.flowershop.gui;

import com.flowershop.billing.Payable;
import com.flowershop.io.OrderFileIO;
import com.flowershop.order.Order;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class CheckoutDialog extends JDialog {

    private final Order order;
    private final String ordersPath;

    public CheckoutDialog(Frame owner, Order order, String ordersPath) {
        super(owner, "Checkout & Official Receipt (UC-04)", true);
        this.order = order;
        this.ordersPath = ordersPath;

        setSize(680, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        initUI();
    }

    private void initUI() {
        Font monoFont = new Font("Monospaced", Font.PLAIN, 12);
        Font boldFont = new Font("SansSerif", Font.BOLD, 13);

        Payable payable = order;
        String saveStatus = "Order saved to " + ordersPath + " successfully.";

        try {
            OrderFileIO.appendOrder(ordersPath, order);
        } catch (IOException ex) {
            saveStatus = "Warning: Order could not be saved (" + ex.getMessage() + ").";
            JOptionPane.showMessageDialog(this, saveStatus,
                    "File I/O Warning", JOptionPane.WARNING_MESSAGE);
        }

        JLabel statusLabel = new JLabel(saveStatus);
        statusLabel.setFont(boldFont);
        add(statusLabel, BorderLayout.NORTH);

        JTextArea receiptArea = new JTextArea(payable.generateReceipt());
        receiptArea.setEditable(false);
        receiptArea.setFont(monoFont);
        receiptArea.setCaretPosition(0);
        add(new JScrollPane(receiptArea), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        JButton newOrderBtn = new JButton("New Order");
        newOrderBtn.setFont(boldFont);
        newOrderBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        buttonPanel.add(newOrderBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }
}