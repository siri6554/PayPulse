
package com.paypulse.reconciliation;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        String gatewayFile = "data/gateway_orders.csv";
        String bankFile = "data/bank_settlements.csv";

        FileManager fileManager = new FileManager();

        System.out.println("==================================");
        System.out.println("     PAYPULSE RECONCILIATION");
        System.out.println("==================================");

        try {
            // Generate a unique fingerprint for both files
        	
        	String batchHash = fileManager.generateBatchHash(
                    gatewayFile, bankFile);

            // Check whether this batch was processed earlier
            if (fileManager.isAlreadyProcessed(batchHash)) {

                System.out.println("\nDuplicate upload detected!");
                System.out.println(
                        "This batch has already been processed.");
                System.out.println(
                        "Duplicate processing has been prevented.");
                return;
            }

            // Read transaction records
            List<Transaction> gatewayTransactions =
                    fileManager.readTransactions(gatewayFile);

            List<Transaction> bankTransactions =
                    fileManager.readTransactions(bankFile);

            System.out.println("\nGateway Records: "
                    + gatewayTransactions.size());

            System.out.println("Bank Records: "
                    + bankTransactions.size());

            // Perform reconciliation
            ReconciliationService service =
                    new ReconciliationService();

            service.reconcile(
                    gatewayTransactions, bankTransactions);
            
            ReportGenerator reportGenerator = new ReportGenerator();

            reportGenerator.generateReport(
                    gatewayTransactions, bankTransactions);

            // Mark the batch only after successful processing
            fileManager.markAsProcessed(batchHash);

            System.out.println("\n==================================");
            System.out.println("     RECONCILIATION COMPLETED");
            System.out.println("==================================");

        } catch (Exception e) {
            System.out.println("\nReconciliation failed!");
            System.out.println("Reason: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

