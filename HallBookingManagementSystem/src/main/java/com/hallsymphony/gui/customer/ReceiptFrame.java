package com.hallsymphony.gui.customer;

import com.hallsymphony.model.payment.Receipt;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

public class ReceiptFrame extends JDialog {

    private Receipt receipt;
    private JTextArea receiptArea;

    public ReceiptFrame(JFrame parent, Receipt receipt) {
        super(parent, "Payment Receipt", true);
        this.receipt = receipt;

        initializeUI();
    }

    private void initializeUI() {
        setSize(500, 400);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        // Title
        JLabel titleLabel = new JLabel("Payment Receipt", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // Receipt display
        receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setText(receipt.displayReceipt());

        JScrollPane scrollPane = new JScrollPane(receiptArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton printButton = new JButton("Print");
        printButton.setBackground(new Color(0, 102, 204));
        printButton.setForeground(Color.WHITE);

        JButton copyButton = new JButton("Copy to Clipboard");
        copyButton.setBackground(new Color(0, 153, 76));
        copyButton.setForeground(Color.WHITE);

        JButton closeButton = new JButton("Close");
        closeButton.setBackground(Color.RED);
        closeButton.setForeground(Color.WHITE);

        buttonPanel.add(printButton);
        buttonPanel.add(copyButton);
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        printButton.addActionListener(e -> printReceipt());
        copyButton.addActionListener(e -> copyToClipboard());
        closeButton.addActionListener(e -> dispose());
    }

    private void printReceipt() {
        try {
            receiptArea.print();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Error printing receipt: " + ex.getMessage(),
                    "Print Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void copyToClipboard() {
        StringSelection selection = new StringSelection(receipt.displayReceipt());
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);

        JOptionPane.showMessageDialog(this,
                "Receipt copied to clipboard",
                "Success",
                JOptionPane.INFORMATION_MESSAGE);
    }
}