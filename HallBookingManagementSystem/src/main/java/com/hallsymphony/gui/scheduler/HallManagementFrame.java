package com.hallsymphony.gui.scheduler;

import com.hallsymphony.controller.SchedulerController;
import com.hallsymphony.model.hall.Hall;
import com.hallsymphony.model.user.Scheduler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class HallManagementFrame extends JPanel {

    private Scheduler scheduler;
    private SchedulerController controller;

    private JTable hallsTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JComboBox<String> filterCombo;

    public HallManagementFrame(Scheduler scheduler) {
        this.scheduler = scheduler;
        this.controller = new SchedulerController();

        initializeUI();
        loadHalls();
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top panel with filter
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Filter by Type:"));

        filterCombo = new JComboBox<>(new String[]{"All Halls", "Auditorium", "Banquet Hall", "Meeting Room"});
        filterCombo.addActionListener(e -> filterHalls());

        topPanel.add(filterCombo);
        add(topPanel, BorderLayout.NORTH);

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

        JScrollPane scrollPane = new JScrollPane(hallsTable);
        scrollPane.setPreferredSize(new Dimension(900, 400));
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addButton = new JButton("Add Hall");
        addButton.setBackground(new Color(0, 153, 76));
        addButton.setForeground(Color.WHITE);

        editButton = new JButton("Edit Hall");
        editButton.setBackground(new Color(255, 153, 0));
        editButton.setForeground(Color.WHITE);

        deleteButton = new JButton("Delete Hall");
        deleteButton.setBackground(Color.RED);
        deleteButton.setForeground(Color.WHITE);

        refreshButton = new JButton("Refresh");
        refreshButton.setBackground(new Color(0, 102, 204));
        refreshButton.setForeground(Color.WHITE);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        addButton.addActionListener(e -> openAddHallDialog());
        editButton.addActionListener(e -> openEditHallDialog());
        deleteButton.addActionListener(e -> deleteHall());
        refreshButton.addActionListener(e -> loadHalls());
    }

    private void loadHalls() {
        tableModel.setRowCount(0);
        var halls = controller.getAllHalls();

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
    }

    private void filterHalls() {
        String selected = (String) filterCombo.getSelectedItem();
        tableModel.setRowCount(0);

        var halls = controller.getAllHalls();

        for (Hall hall : halls) {
            if ("All Halls".equals(selected) ||
                    (selected.equals("Auditorium") && "AUDITORIUM".equals(hall.getHallType())) ||
                    (selected.equals("Banquet Hall") && "BANQUET".equals(hall.getHallType())) ||
                    (selected.equals("Meeting Room") && "MEETING".equals(hall.getHallType()))) {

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
        }
    }

    private void openAddHallDialog() {
        HallDialog dialog = new HallDialog((JFrame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);

        if (dialog.isSaved()) {
            loadHalls();
        }
    }

    private void openEditHallDialog() {
        int selectedRow = hallsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a hall to edit",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hallId = (String) tableModel.getValueAt(selectedRow, 0);
        Hall hall = controller.getHallById(hallId);

        if (hall != null) {
            HallDialog dialog = new HallDialog((JFrame) SwingUtilities.getWindowAncestor(this), hall);
            dialog.setVisible(true);

            if (dialog.isSaved()) {
                loadHalls();
            }
        }
    }

    private void deleteHall() {
        int selectedRow = hallsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a hall to delete",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String hallId = (String) tableModel.getValueAt(selectedRow, 0);
        String hallName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete hall: " + hallName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = controller.deleteHall(hallId);

            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Hall deleted successfully",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                loadHalls();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Failed to delete hall",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}