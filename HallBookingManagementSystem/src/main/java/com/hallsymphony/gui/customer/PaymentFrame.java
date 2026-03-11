package com.hallsymphony.gui.customer;

import com.hallsymphony.controller.CustomerController;
import com.hallsymphony.exception.PaymentFailedException;
import com.hallsymphony.model.booking.Booking;
import com.hallsymphony.model.payment.Payment;
import com.hallsymphony.model.payment.Receipt;
import com.hallsymphony.model.user.Customer;

import javax.swing.*;
import java.awt.*;

public class PaymentFrame extends JDialog {

    private Customer customer;
    private Booking booking;
    private CustomerController controller;

    private JLabel amountLabel;
    private JComboBox<String> paymentMethodCombo;
    private JButton payButton;
    private JButton cancelButton;

    public PaymentFrame(JFrame parent, Customer customer, Booking booking) {
        super(parent, "Payment", true);
        this.customer = customer;
        this.booking = booking;
        this.controller = new CustomerController();

        initializeUI();
    }

    private void initializeUI() {
        setSize(400, 300);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        // Main panel
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Booking info
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("Payment for Booking: " + booking.getBookingId(), SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.BOLD, 14));
        mainPanel.add(infoLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Amount Due:"), gbc);

        gbc.gridx = 1;
        amountLabel = new JLabel(String.format("RM %.2f", booking.getTotalAmount()));
        amountLabel.setFont(new Font("Arial", Font.BOLD, 16));
        amountLabel.setForeground(new Color(0, 102, 204));
        mainPanel.add(amountLabel, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Payment Method:"), gbc);

        gbc.gridx = 1;
        paymentMethodCombo = new JComboBox<>(new String[]{"Credit Card", "Debit Card", "Online Banking", "Cash"});
        mainPanel.add(paymentMethodCombo, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel noteLabel = new JLabel("Note: Payment is processed securely", SwingConstants.CENTER);
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        mainPanel.add(noteLabel, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        payButton = new JButton("Process Payment");
        payButton.setBackground(new Color(0, 153, 76));
        payButton.setForeground(Color.WHITE);
        payButton.setPreferredSize(new Dimension(150, 40));

        cancelButton = new JButton("Cancel");
        cancelButton.setBackground(Color.RED);
        cancelButton.setForeground(Color.WHITE);

        buttonPanel.add(payButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);

        // Add action listeners
        payButton.addActionListener(e -> processPayment());
        cancelButton.addActionListener(e -> dispose());
    }

    private void processPayment() {
        try {
            String paymentMethod = (String) paymentMethodCombo.getSelectedItem();

            // Process payment
            Payment payment = controller.processPayment(
                    booking.getBookingId(),
                    booking.getTotalAmount(),
                    paymentMethod
            );

            if (payment != null && "PAID".equals(payment.getPaymentStatus())) {
                // Generate receipt
                Receipt receipt = controller.generateReceipt(payment);

                JOptionPane.showMessageDialog(this,
                        "Payment successful! Your receipt has been generated.",
                        "Payment Success",
                        JOptionPane.INFORMATION_MESSAGE);

                // Show receipt
                new ReceiptFrame((JFrame) getParent(), receipt).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Payment failed. Please try again.",
                        "Payment Failed",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (PaymentFailedException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Payment Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}