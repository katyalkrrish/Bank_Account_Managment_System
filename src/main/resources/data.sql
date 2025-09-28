-- Sample data for Bank Account Management System

-- Insert sample accounts
INSERT INTO accounts (account_number, account_holder_name, balance, created_at) VALUES
('ACC001', 'John Doe', 1000.00, CURRENT_TIMESTAMP),
('ACC002', 'Jane Smith', 2500.50, CURRENT_TIMESTAMP),
('ACC003', 'Bob Johnson', 750.25, CURRENT_TIMESTAMP),
('ACC004', 'Alice Brown', 5000.00, CURRENT_TIMESTAMP),
('ACC005', 'Test User', 0.00, CURRENT_TIMESTAMP);

-- Insert sample transactions
-- Initial deposits for the accounts
INSERT INTO transactions (from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(NULL, 1, 1000.00, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 1000.00),
(NULL, 2, 2500.50, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 2500.50),
(NULL, 3, 750.25, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 750.25),
(NULL, 4, 5000.00, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 5000.00);

-- Some additional sample transactions
INSERT INTO transactions (from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(NULL, 1, 500.00, 'DEPOSIT', 'Salary deposit', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 1500.00),
(2, NULL, 100.00, 'WITHDRAWAL', 'ATM withdrawal', DATEADD('HOUR', -1, CURRENT_TIMESTAMP), 2400.50),
(1, 3, 200.00, 'TRANSFER', 'Transfer to Bob', DATEADD('MINUTE', -30, CURRENT_TIMESTAMP), 1300.00);

-- Update account balances to reflect the sample transactions
UPDATE accounts SET balance = 1300.00, updated_at = CURRENT_TIMESTAMP WHERE account_number = 'ACC001';
UPDATE accounts SET balance = 2400.50, updated_at = CURRENT_TIMESTAMP WHERE account_number = 'ACC002';
UPDATE accounts SET balance = 950.25, updated_at = CURRENT_TIMESTAMP WHERE account_number = 'ACC003';