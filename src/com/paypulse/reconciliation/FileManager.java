
package com.paypulse.reconciliation;

import java.io.*;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String TRACKING_FILE =
            "data/processed_files.txt";

    // Remove unwanted quotation marks and spaces
    private String cleanField(String value) {

        value = value.trim();

        while (value.startsWith("\"")) {
            value = value.substring(1);
        }

        while (value.endsWith("\"")) {
            value = value.substring(0, value.length() - 1);
        }

        return value.trim();
    }

    public List<Transaction> readTransactions(String filePath) {

        List<Transaction> transactions = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(
                new FileReader(filePath))) {

            String line;
            br.readLine(); // Skip header

            while ((line = br.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] data = line.split(",", -1);

                if (data.length != 5) {
                    continue;
                }

                try {
                    String transactionId = cleanField(data[0]);
                    String merchantId = cleanField(data[1]);
                    double amount = Double.parseDouble(
                            cleanField(data[2]));

                    String transactionDate =
                            cleanField(data[3])
                            .replaceAll("\\s+", " ");

                    String status = cleanField(data[4]);

                    if (transactionId.isEmpty()
                            || merchantId.isEmpty()
                            || amount < 0
                            || transactionDate.isEmpty()
                            || status.isEmpty()) {
                        continue;
                    }

                    transactions.add(new Transaction(
                            transactionId,
                            merchantId,
                            amount,
                            transactionDate,
                            status
                    ));

                } catch (NumberFormatException e) {
                    System.out.println(
                            "Skipping invalid record: " + line);
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Error reading file: " + filePath, e);
        }

        return transactions;
    }

    public String generateBatchHash(String gatewayFile,
                                    String bankFile) throws Exception {

        MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

        digest.update(Files.readAllBytes(
                new File(gatewayFile).toPath()));

        digest.update(Files.readAllBytes(
                new File(bankFile).toPath()));

        byte[] hashBytes = digest.digest();

        StringBuilder hash = new StringBuilder();

        for (byte b : hashBytes) {
            hash.append(String.format("%02x", b));
        }

        return hash.toString();
    }

    public boolean isAlreadyProcessed(String hash) {

        File file = new File(TRACKING_FILE);

        if (!file.exists()) {
            return false;
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {
                if (line.trim().equals(hash)) {
                    return true;
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to check processed files.", e);
        }

        return false;
    }

    public void markAsProcessed(String hash) {

        File file = new File(TRACKING_FILE);

        File parent = file.getParentFile();

        if (!parent.exists() && !parent.mkdirs()) {
            throw new RuntimeException(
                    "Unable to create data folder.");
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(file, true))) {

            writer.write(hash);
            writer.newLine();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to save processed file.", e);
        }
    }
}
