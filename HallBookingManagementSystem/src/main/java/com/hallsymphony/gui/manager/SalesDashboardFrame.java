package com.hallsymphony.gui.manager;

import com.hallsymphony.controller.ManagerController;
import com.hallsymphony.model.user.Manager;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class SalesDashboardFrame extends JPanel {

    private Manager manager;
    private ManagerController controller;

    private JLabel weeklyLabel;
    private JLabel monthlyLabel;
    private JLabel yearlyLabel;
    private JLabel bookingsCountLabel;
    private JLabel avgValueLabel;
    private JComboBox<String> periodCombo;
    private JTextArea breakdownArea;

    public SalesDashboardFrame(Manager manager) {
        this.manager = manager;
        this.controller = new ManagerController();

        initializeUI();
        loadSalesData();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel titleLabel = new JLabel("Sales Dashboard", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLabel, BorderLayout.NORTH);

        // Center panel with cards
        JPanel centerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Sales cards
        JPanel cardsPanel = new JPanel(new GridLayout(1, 3, 20, 0));

        // Weekly card
        JPanel weeklyCard = createSalesCard("Weekly Sales", "RM 0.00");
        weeklyLabel = (JLabel) ((JPanel) weeklyCard.getComponent(1)).getComponent(0);
        cardsPanel.add(weeklyCard);

        // Monthly card
        JPanel monthlyCard = createSalesCard("Monthly Sales", "RM 0.00");
        monthlyLabel = (JLabel) ((JPanel) monthlyCard.getComponent(1)).getComponent(0);
        cardsPanel.add(monthlyCard);

        // Yearly card
        JPanel yearlyCard = createSalesCard("Yearly Sales", "RM 0.00");
        yearlyLabel = (JLabel) ((JPanel) yearlyCard.getComponent(1)).getComponent(0);
        cardsPanel.add(yearlyCard);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        centerPanel.add(cardsPanel, gbc);

        // Stats panel
        JPanel statsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistics"));

        statsPanel.add(new JLabel("Total Bookings:"));
        bookingsCountLabel = new JLabel("0");
        statsPanel.add(bookingsCountLabel);

        statsPanel.add(new JLabel("Average Booking Value:"));
        avgValueLabel = new JLabel("RM 0.00");
        statsPanel.add(avgValueLabel);

        gbc.gridy = 1;
        gbc.gridwidth = 2;
        centerPanel.add(statsPanel, gbc);

        // Period selector
        JPanel periodPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        periodPanel.add(new JLabel("View Breakdown For:"));
        periodCombo = new JComboBox<>(new String[]{"Weekly", "Monthly", "Yearly"});
        periodCombo.addActionListener(e -> loadSalesBreakdown());
        periodPanel.add(periodCombo);

        gbc.gridy = 2;
        centerPanel.add(periodPanel, gbc);

        // Breakdown area
        breakdownArea = new JTextArea(10, 40);
        breakdownArea.setEditable(false);
        breakdownArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(breakdownArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Sales Breakdown by Hall Type"));

        gbc.gridy = 3;
        centerPanel.add(scrollPane, gbc);

        add(centerPanel, BorderLayout.CENTER);

        // Refresh button
        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);
        refreshButton.addActionListener(e -> loadSalesData());
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private JPanel createSalesCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        card.setBackground(new Color(240, 248, 255));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        card.add(titleLabel, BorderLayout.NORTH);

        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        valuePanel.setBackground(new Color(240, 248, 255));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 18));
        valueLabel.setForeground(new Color(0, 102, 204));
        valuePanel.add(valueLabel);

        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    private void loadSalesData() {
        double weekly = controller.getWeeklySales();
        double monthly = controller.getMonthlySales();
        double yearly = controller.getYearlySales();

        weeklyLabel.setText(String.format("RM %.2f", weekly));
        monthlyLabel.setText(String.format("RM %.2f", monthly));
        yearlyLabel.setText(String.format("RM %.2f", yearly));

        String period = (String) periodCombo.getSelectedItem();
        bookingsCountLabel.setText(String.valueOf(controller.getTotalBookingsCount(period)));
        avgValueLabel.setText(String.format("RM %.2f", controller.getAverageBookingValue(period)));

        loadSalesBreakdown();
    }

    private void loadSalesBreakdown() {
        String period = (String) periodCombo.getSelectedItem();
        Map<String, Double> breakdown = controller.getSalesByHallType(period);

        StringBuilder sb = new StringBuilder();
        sb.append("Sales Breakdown for ").append(period).append(" Period:\n\n");
        sb.append("----------------------------------------\n");
        sb.append(String.format("%-15s | %10s\n", "Hall Type", "Sales (RM)"));
        sb.append("----------------------------------------\n");

        for (Map.Entry<String, Double> entry : breakdown.entrySet()) {
            sb.append(String.format("%-15s | %10.2f\n", entry.getKey(), entry.getValue()));
        }

        sb.append("----------------------------------------\n");

        double total = breakdown.values().stream().mapToDouble(Double::doubleValue).sum();
        sb.append(String.format("%-15s | %10.2f\n", "TOTAL", total));

        breakdownArea.setText(sb.toString());
    }
}