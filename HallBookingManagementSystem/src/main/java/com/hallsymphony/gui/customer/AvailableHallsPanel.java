package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.user.Customer;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AvailableHallsPanel extends JPanel {

    private Customer customer;
    private CustomerController controller;
    private JTable hallsTable;
    private DefaultTableModel tableModel;
    private JButton bookButton;
    private JButton refreshButton;

    public AvailableHallsPanel(Customer customer) {
        this.customer = customer;
        this.controller = new CustomerController();
        initializeUI();
        loadAvailableHalls();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Available Halls for Booking", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Hall ID", "Hall Name", "Type", "Capacity", "Rate/Hour (RM)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        hallsTable = new JTable(tableModel);
        hallsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hallsTable.getSelectionModel().addListSelectionListener(e -> {
            bookButton.setEnabled(hallsTable.getSelectedRow() >= 0);
        });

        JScrollPane scrollPane = new JScrollPane(hallsTable);
        scrollPane.setPreferredSize(new Dimension(800, 300));
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        bookButton = new JButton("Book Selected Hall");
        bookButton.setEnabled(false);
        bookButton.setBackground(new Color(0, 153, 76));
        bookButton.setForeground(Color.WHITE);

        refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(bookButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        bookButton.addActionListener(e -> openBookingDialog());
        refreshButton.addActionListener(e -> loadAvailableHalls());
    }

    private void loadAvailableHalls() {
        tableModel.setRowCount(0);
        List<Hall> halls = controller.getAvailableHalls();

        for (Hall hall : halls) {
            Object[] row = {
                    hall.getHallId(),
                    hall.getHallName(),
                    hall.getHallType(),
                    hall.getCapacity(),
                    String.format("%.2f", hall.getRatePerHour()),
                    hall.getStatus()
            };
            tableModel.addRow(row);
        }

        if (halls.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No available halls at the moment",
                    "Information",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void openBookingDialog() {
        int selectedRow = hallsTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        String hallId = (String) tableModel.getValueAt(selectedRow, 0);
        String hallName = (String) tableModel.getValueAt(selectedRow, 1);
        double rate = Double.parseDouble((String) tableModel.getValueAt(selectedRow, 4));

        BookingDialog dialog = new BookingDialog(
                (JFrame) SwingUtilities.getWindowAncestor(this),
                customer,
                hallId,
                hallName,
                rate
        );
        dialog.setVisible(true);

        // Refresh after booking
        loadAvailableHalls();
    }
}