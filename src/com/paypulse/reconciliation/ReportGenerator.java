
package com.paypulse.reconciliation;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportGenerator {

    private static class MerchantSummary {
        double gatewayTotal = 0;
        double bankTotal = 0;
        double matchedPayout = 0;
        int matchedCount = 0;
        int discrepancyCount = 0;
    }

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void generateReport(List<Transaction> gateway,
                               List<Transaction> bank) {

        Map<String, Transaction> bankMap = new HashMap<>();
        Map<String, MerchantSummary> summaries = new HashMap<>();

        // Store bank transactions for matching
        for (Transaction txn : bank) {
            bankMap.put(txn.getTransactionId(), txn);

            MerchantSummary summary = summaries.computeIfAbsent(
                    txn.getMerchantId(), k -> new MerchantSummary());

            summary.bankTotal += txn.getAmount();
        }

        // Process gateway transactions
        for (Transaction gatewayTxn : gateway) {

            MerchantSummary summary = summaries.computeIfAbsent(
                    gatewayTxn.getMerchantId(),
                    k -> new MerchantSummary());

            summary.gatewayTotal += gatewayTxn.getAmount();

            Transaction bankTxn =
                    bankMap.remove(gatewayTxn.getTransactionId());

            if (bankTxn == null) {
                summary.discrepancyCount++;
                continue;
            }

            if (!gatewayTxn.getMerchantId()
                    .equals(bankTxn.getMerchantId())) {
                summary.discrepancyCount++;
                continue;
            }

            if (gatewayTxn.getStatus().equalsIgnoreCase("REFUNDED")
                    && !bankTxn.getStatus().equalsIgnoreCase("REFUNDED")) {
                summary.discrepancyCount++;
                continue;
            }

            if (gatewayTxn.getAmount() != bankTxn.getAmount()) {
                summary.discrepancyCount++;
                continue;
            }

            if (isMidnightCutoffShift(
                    gatewayTxn.getTransactionDate(),
                    bankTxn.getTransactionDate())) {
                summary.discrepancyCount++;
                continue;
            }

            summary.matchedCount++;


            if (bankTxn.getStatus().trim().equalsIgnoreCase("SETTLED")) {
                summary.matchedPayout += bankTxn.getAmount();
            }
        }

        // Remaining bank records are missing in gateway
        for (Transaction txn : bankMap.values()) {
            MerchantSummary summary = summaries.computeIfAbsent(
                    txn.getMerchantId(),
                    k -> new MerchantSummary());

            summary.discrepancyCount++;
        }

        // Create and save report
        File folder = new File("data");
        folder.mkdirs();

        File reportFile =
                new File(folder, "daily_reconciliation_report.txt");

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(reportFile))) {

            writer.write("========================================");
            writer.newLine();
            writer.write("       PAYPULSE DAILY REPORT");
            writer.newLine();
            writer.write("Date: " + LocalDate.now());
            writer.newLine();
            writer.write("========================================");
            writer.newLine();

            writer.newLine();
            writer.write(String.format(
                    "%-12s %-12s %-12s %-12s %-12s",
                    "Merchant", "Gateway", "Bank",
                    "Payout", "Issues"));

            writer.newLine();

            writer.write(
                    "------------------------------------------------------------");
            writer.newLine();

            for (Map.Entry<String, MerchantSummary> entry
                    : summaries.entrySet()) {

                MerchantSummary s = entry.getValue();

                writer.write(String.format(
                        "%-12s %-12.2f %-12.2f %-12.2f %-12d",
                        entry.getKey(),
                        s.gatewayTotal,
                        s.bankTotal,
                        s.matchedPayout,
                        s.discrepancyCount));

                writer.newLine();
            }

            writer.newLine();
            writer.write("Matched Payout = Successfully matched settled amount.");
            writer.newLine();
            writer.write("Issues = Number of unmatched or mismatched records.");
            writer.newLine();

            System.out.println("\nDaily report generated successfully!");


        } catch (Exception e) {
            System.out.println("Error generating daily report.");
            e.printStackTrace();
        }
    }

    private boolean isMidnightCutoffShift(String gatewayDate,
                                          String bankDate) {

        try {
            LocalDateTime gatewayTime =
                    LocalDateTime.parse(gatewayDate, FORMATTER);

            LocalDateTime bankTime =
                    LocalDateTime.parse(bankDate, FORMATTER);

            if (gatewayTime.toLocalDate()
                    .equals(bankTime.toLocalDate())) {
                return false;
            }

            long difference = Math.abs(
                    Duration.between(gatewayTime, bankTime).toMinutes());

            return difference <= 10;

        } catch (DateTimeParseException e) {
            return false;
        }
    }
}
