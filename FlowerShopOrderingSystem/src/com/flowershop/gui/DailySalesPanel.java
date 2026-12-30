package com.flowershop.gui;

import com.flowershop.io.OrderFileIO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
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
import javax.swing.table.DefaultTableModel;

public class DailySalesPanel extends JPanel {

    private final String ordersPath;
    private final JTextField dateFilterField = new JTextField(12);
    private final DefaultTableModel tableModel;
    private final JLabel totalOrdersLabel = new JLabel("Total Orders: 0");
    private final JLabel totalRevenueLabel = new JLabel("Total Revenue: RM 0.00");

    public DailySalesPanel(String ordersPath) {
        this.ordersPath = ordersPath;

        String[] columns = {"#", "Order ID", "Order Date", "Customer ID", "Customer Name", "Phone", "Subtotal (RM)", "Tax (RM)", "Grand Total (RM)"};
        this.tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        initUI();
        refreshSalesData();
    }

    private void initUI() {
        Font bodyFont = new Font("SansSerif", Font.PLAIN, 13);
        Font boldFont = new Font("SansSerif", Font.BOLD, 13);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Florist: Daily Sales Filter (UC-05)"));
        JLabel filterLabel = new JLabel("Date Prefix (YYYY-MM-DD, blank = all):");
        filterLabel.setFont(bodyFont);
        dateFilterField.setFont(bodyFont);
        JButton filterBtn = new JButton("Load / Filter");
        filterBtn.setFont(boldFont);
        JButton showAllBtn = new JButton("Show All");
        showAllBtn.setFont(bodyFont);

        filterPanel.add(filterLabel);
        filterPanel.add(dateFilterField);
        filterPanel.add(filterBtn);
        filterPanel.add(showAllBtn);
        add(filterPanel, BorderLayout.NORTH);

        JTable salesTable = new JTable(tableModel);
        salesTable.setFont(bodyFont);
        salesTable.getTableHeader().setFont(boldFont);
        salesTable.setRowHeight(24);
        add(new JScrollPane(salesTable), BorderLayout.CENTER);

        JPanel summaryPanel = new JPanel(new GridLayout(1, 2, 15, 5));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));
        totalOrdersLabel.setFont(boldFont);
        totalRevenueLabel.setFont(boldFont);
        summaryPanel.add(totalOrdersLabel);
        summaryPanel.add(totalRevenueLabel);
        add(summaryPanel, BorderLayout.SOUTH);

        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshSalesData();
            }
        });

        showAllBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dateFilterField.setText("");
                refreshSalesData();
            }
        });
    }

    public void refreshSalesData() {
        tableModel.setRowCount(0);
        String filter = dateFilterField.getText().trim();
        int matchingOrders = 0;

        try {
            String[] lines = OrderFileIO.loadOrderLines(ordersPath);
            for (String line : lines) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 9) {
                    continue;
                }
                String orderDate = parts[1].trim();
                if (!filter.isEmpty() && !orderDate.startsWith(filter)) {
                    continue;
                }
                try {
                    double subtotal = Double.parseDouble(parts[6].trim());
                    double tax = Double.parseDouble(parts[7].trim());
                    double grandTotal = Double.parseDouble(parts[8].trim());
                    matchingOrders++;
                    tableModel.addRow(new Object[]{
                        matchingOrders,
                        parts[0].trim(),
                        orderDate,
                        parts[2].trim(),
                        parts[3].trim(),
                        parts[4].trim(),
                        String.format("%.2f", subtotal),
                        String.format("%.2f", tax),
                        String.format("%.2f", grandTotal)
                    });
                } catch (NumberFormatException ex) {
                    // skip malformed monetary fields safely
                }
            }

            double totalRevenue = OrderFileIO.calculateDailySalesTotal(ordersPath, filter);
            totalOrdersLabel.setText("Total Orders: " + matchingOrders);
            totalRevenueLabel.setText(String.format("Total Revenue: RM %.2f", totalRevenue));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to read sales records: " + ex.getMessage(),
                    "File Read Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}