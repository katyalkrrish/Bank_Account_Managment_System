-- Sample data for Bank Account Management System (Oracle)

-- Insert sample accounts
INSERT INTO accounts (id, account_number, account_holder_name, balance, created_at) VALUES
(accounts_seq.NEXTVAL, 'ACC001', 'John Doe', 1000.00, CURRENT_TIMESTAMP);

INSERT INTO accounts (id, account_number, account_holder_name, balance, created_at) VALUES
(accounts_seq.NEXTVAL, 'ACC002', 'Jane Smith', 2500.50, CURRENT_TIMESTAMP);

INSERT INTO accounts (id, account_number, account_holder_name, balance, created_at) VALUES
(accounts_seq.NEXTVAL, 'ACC003', 'Bob Johnson', 750.25, CURRENT_TIMESTAMP);

INSERT INTO accounts (id, account_number, account_holder_name, balance, created_at) VALUES
(accounts_seq.NEXTVAL, 'ACC004', 'Alice Brown', 5000.00, CURRENT_TIMESTAMP);

-- Insert sample transactions
-- Initial deposits for the accounts
INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, NULL, 1, 1000.00, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 1000.00);

INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, NULL, 2, 2500.50, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 2500.50);

INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, NULL, 3, 750.25, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 750.25);

INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, NULL, 4, 5000.00, 'DEPOSIT', 'Initial deposit', CURRENT_TIMESTAMP, 5000.00);

-- Some additional sample transactions
INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, NULL, 1, 500.00, 'DEPOSIT', 'Salary deposit', CURRENT_TIMESTAMP - INTERVAL '2' HOUR, 1500.00);

INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, 2, NULL, 100.00, 'WITHDRAWAL', 'ATM withdrawal', CURRENT_TIMESTAMP - INTERVAL '1' HOUR, 2400.50);

INSERT INTO transactions (id, from_account_id, to_account_id, amount, transaction_type, description, transaction_date, balance_after) VALUES
(transactions_seq.NEXTVAL, 1, 3, 200.00, 'TRANSFER', 'Transfer to Bob', CURRENT_TIMESTAMP - INTERVAL '30' MINUTE, 1300.00);

-- Update account balances to reflect the sample transactions
UPDATE accounts SET balance = 1300.00, updated_at = CURRENT_TIMESTAMP WHERE account_number = 'ACC001';
UPDATE accounts SET balance = 2400.50, updated_at = CURRENT_TIMESTAMP WHERE account_number = 'ACC002';
UPDATE accounts SET balance = 950.25, updated_at = CURRENT_TIMESTAMP WHERE account_number = 'ACC003';

-- Commit the changes
COMMIT;