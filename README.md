# PayPulse – Daily Payment Matching & Refund Alert Tool

## Project Overview
PayPulse is a Java-based application that helps businesses compare payment gateway records with bank settlement records. It identifies payment mismatches and generates a daily merchant-wise reconciliation report.

## Problem Statement
Businesses process many digital payments every day. Manually comparing gateway and bank records takes time and can lead to errors. PayPulse helps automate this reconciliation process.

## Technologies Used
- **Java** – Application development and reconciliation logic.
- **CSV Files** – Input data for gateway and bank transactions.
- **Text Files** – Storing processed-file information and reconciliation reports.

## Key Features
- Reads gateway and bank transaction CSV files.
- Matches transactions using Transaction ID and amount.
- Identifies missing transactions.
- Detects amount mismatches.
- Identifies pending refunds.
- Detects midnight cutoff date differences.
- Prevents processing the exact same file batch twice using SHA-256 hashing.
- Generates merchant-wise payout and discrepancy reports.

## Project Structure
```text
PayPulse/
├── src/
│   └── com.paypulse.reconciliation/
│       ├── Main.java
│       ├── Transaction.java
│       ├── FileManager.java
│       ├── ReconciliationService.java
│       └── ReportGenerator.java
├── data/
│   ├── gateway_orders.csv
│   └── bank_settlements.csv
├── TECH_CHOICES.md
├── .gitignore
└── README.md
```

## How to Run
1. Clone or download this repository.
2. Open Eclipse IDE.
3. Import the project into Eclipse.
4. Open `Main.java`.
5. Run the application as a Java Application.
6. View the reconciliation results in the console.
7. Check the generated report in the `data` folder.

## Sample Reconciliation Results
- TXN101 – Matched Successfully
- TXN102 – Amount Mismatch
- TXN103 – Midnight Cutoff Shift
- TXN104 – Missing in Bank
- TXN105 – Missing in Gateway
- TXN106 – Missing in Bank

## Future Improvements
- Database integration for larger transaction volumes.
- Automatic retrieval of payment and bank records.
- Historical report storage.
- Improved duplicate transaction validation.

## Author
Developed as a Java project to simplify daily payment reconciliation.
