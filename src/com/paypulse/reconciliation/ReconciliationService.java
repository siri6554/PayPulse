
package com.paypulse.reconciliation;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReconciliationService {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void reconcile(List<Transaction> gateway,
                          List<Transaction> bank) {

        Map<String, Transaction> bankMap = new HashMap<>();

        for (Transaction transaction : bank) {
            bankMap.put(transaction.getTransactionId(), transaction);
        }

        System.out.println("\n===== RECONCILIATION RESULTS =====");

        for (Transaction gatewayTxn : gateway) {

            Transaction bankTxn =
                    bankMap.remove(gatewayTxn.getTransactionId());

            if (bankTxn == null) {
                System.out.println(gatewayTxn.getTransactionId()
                        + " - Missing in Bank");
                continue;
            }

            if (!gatewayTxn.getMerchantId()
                    .equals(bankTxn.getMerchantId())) {

                System.out.println(gatewayTxn.getTransactionId()
                        + " - Merchant ID Mismatch");
            }

            else if (gatewayTxn.getStatus()
                    .equalsIgnoreCase("REFUNDED")
                    && !bankTxn.getStatus()
                    .equalsIgnoreCase("REFUNDED")) {

                System.out.println(gatewayTxn.getTransactionId()
                        + " - Pending Refund");
            }

            else if (gatewayTxn.getAmount() != bankTxn.getAmount()) {

                System.out.println(gatewayTxn.getTransactionId()
                        + " - Amount Mismatch");
            }

            else if (isMidnightCutoffShift(
                    gatewayTxn.getTransactionDate(),
                    bankTxn.getTransactionDate())) {

                System.out.println(gatewayTxn.getTransactionId()
                        + " - Midnight Cutoff Shift");
            }

            else {
                System.out.println(gatewayTxn.getTransactionId()
                        + " - Matched Successfully");
            }
        }

        for (Transaction bankTxn : bankMap.values()) {
            System.out.println(bankTxn.getTransactionId()
                    + " - Missing in Gateway");
        }
    }

    private boolean isMidnightCutoffShift(String gatewayDate,
                                          String bankDate) {

        try {
            LocalDateTime gatewayTime =
                    LocalDateTime.parse(gatewayDate, FORMATTER);

            LocalDateTime bankTime =
                    LocalDateTime.parse(bankDate, FORMATTER);

            // Dates must be different
            if (gatewayTime.toLocalDate()
                    .equals(bankTime.toLocalDate())) {
                return false;
            }

            // The two records must be within 10 minutes
            long difference = Math.abs(
                    Duration.between(gatewayTime, bankTime).toMinutes());

            return difference <= 10;

        } catch (DateTimeParseException e) {
            System.out.println("Invalid transaction date format.");
            return false;
        }
    }
}
