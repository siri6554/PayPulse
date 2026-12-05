# PayPulse – Technology Choices

## 1. Technologies Used

- **Java:** Used to develop the application because it supports object-oriented programming, file handling, collections, and transaction processing.
- **CSV Files:** Used to store gateway and bank transaction data in a simple tabular format.
- **Text Files:** Used to store processed-file records and daily reconciliation reports.

## 2. Storage Choice

I selected CSV and text-file storage because this is a small standalone application. It is simple to implement, does not require database installation, and is suitable for the current project requirements.

## 3. Alternative Considered

I considered MySQL but did not select it for Version 1.0 because it requires additional database setup and configuration. File-based storage is sufficient for this version.

## 4. What Happens If Daily Data Grows 10x?

If transaction data increases from around 15,000 to 150,000 records per day, processing may become slower because the application reads files and stores records in memory.

To handle this growth, I would consider using MySQL, adding indexes for faster transaction matching, and processing records in smaller batches.