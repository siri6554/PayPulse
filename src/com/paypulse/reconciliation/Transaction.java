
package com.paypulse.reconciliation;

public class Transaction {

    private String transactionId;
    private String merchantId;
    private double amount;
    private String transactionDate;
    private String status;

    public Transaction(String transactionId, String merchantId,
                       double amount, String transactionDate,
                       String status) {

        this.transactionId = transactionId;
        this.merchantId = merchantId;
        this.amount = amount;
        this.transactionDate = transactionDate;
        this.status = status;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public double getAmount() {
        return amount;
    }

    public String getTransactionDate() {
        return transactionDate;
    }

    public String getStatus() {
        return status;
    }
}

