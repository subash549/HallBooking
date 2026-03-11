package com.hallsymphony.model.payment;

public class Receipt {
    private String receiptId;
    private Payment payment;
    private String issuedDate;

    public Receipt(String receiptId, Payment payment, String issuedDate) {
        this.receiptId = receiptId;
        this.payment = payment;
        this.issuedDate = issuedDate;
    }

    public String displayReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n=====================================\n");
        sb.append("           PAYMENT RECEIPT\n");
        sb.append("=====================================\n");
        sb.append("Receipt ID: ").append(receiptId).append("\n");
        sb.append("Issued Date: ").append(issuedDate).append("\n");
        sb.append("-------------------------------------\n");
        sb.append("Payment ID: ").append(payment.getPaymentId()).append("\n");
        sb.append("Booking ID: ").append(payment.getBookingId()).append("\n");
        sb.append("Amount: RM ").append(String.format("%.2f", payment.getAmount())).append("\n");
        sb.append("Payment Method: ").append(payment.getPaymentMethod()).append("\n");
        sb.append("Payment Status: ").append(payment.getPaymentStatus()).append("\n");
        sb.append("=====================================\n");
        return sb.toString();
    }

    public String exportReceipt() {
        return receiptId + "|" + payment.getPaymentId() + "|" + payment.getAmount() + "|" + issuedDate;
    }

    // Getters and Setters
    public String getReceiptId() { return receiptId; }
    public void setReceiptId(String receiptId) { this.receiptId = receiptId; }

    public Payment getPayment() { return payment; }
    public void setPayment(Payment payment) { this.payment = payment; }

    public String getIssuedDate() { return issuedDate; }
    public void setIssuedDate(String issuedDate) { this.issuedDate = issuedDate; }
}