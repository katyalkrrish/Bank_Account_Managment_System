-- Oracle Schema for Bank Account Management System

-- Create sequence for accounts table
CREATE SEQUENCE accounts_seq
  START WITH 1
  INCREMENT BY 1
  NOCACHE
  NOCYCLE;

-- Create sequence for transactions table
CREATE SEQUENCE transactions_seq
  START WITH 1
  INCREMENT BY 1
  NOCACHE
  NOCYCLE;

-- Create accounts table
CREATE TABLE accounts (
    id NUMBER(19) PRIMARY KEY,
    account_number VARCHAR2(20) UNIQUE NOT NULL,
    account_holder_name VARCHAR2(100) NOT NULL,
    balance NUMBER(15,2) DEFAULT 0.00 NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NULL
);

-- Create transactions table
CREATE TABLE transactions (
    id NUMBER(19) PRIMARY KEY,
    from_account_id NUMBER(19) NULL,
    to_account_id NUMBER(19) NULL,
    amount NUMBER(15,2) NOT NULL,
    transaction_type VARCHAR2(20) NOT NULL,
    description VARCHAR2(255),
    transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    balance_after NUMBER(15,2) NOT NULL,
    CONSTRAINT fk_transactions_from_account FOREIGN KEY (from_account_id) REFERENCES accounts(id) ON DELETE CASCADE,
    CONSTRAINT fk_transactions_to_account FOREIGN KEY (to_account_id) REFERENCES accounts(id) ON DELETE CASCADE,
    CONSTRAINT chk_transaction_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')),
    CONSTRAINT chk_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_balance_not_negative CHECK (balance_after >= 0)
);

-- Create triggers for auto-increment using sequences
CREATE OR REPLACE TRIGGER accounts_trigger
  BEFORE INSERT ON accounts
  FOR EACH ROW
BEGIN
  IF :NEW.id IS NULL THEN
    SELECT accounts_seq.NEXTVAL INTO :NEW.id FROM dual;
  END IF;
END;
/

CREATE OR REPLACE TRIGGER transactions_trigger
  BEFORE INSERT ON transactions
  FOR EACH ROW
BEGIN
  IF :NEW.id IS NULL THEN
    SELECT transactions_seq.NEXTVAL INTO :NEW.id FROM dual;
  END IF;
END;
/

-- Create indexes for better performance
CREATE INDEX idx_accounts_number ON accounts(account_number);
CREATE INDEX idx_transactions_from_account ON transactions(from_account_id);
CREATE INDEX idx_transactions_to_account ON transactions(to_account_id);
CREATE INDEX idx_transactions_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_type ON transactions(transaction_type);

-- Add comments for documentation
COMMENT ON TABLE accounts IS 'Bank accounts table storing account information';
COMMENT ON TABLE transactions IS 'Transaction history table storing all financial transactions';
COMMENT ON COLUMN accounts.account_number IS 'Unique account identifier';
COMMENT ON COLUMN accounts.balance IS 'Current account balance in currency units';
COMMENT ON COLUMN transactions.transaction_type IS 'Type of transaction: DEPOSIT, WITHDRAWAL, or TRANSFER';
COMMENT ON COLUMN transactions.balance_after IS 'Account balance after the transaction';