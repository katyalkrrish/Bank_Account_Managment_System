# Bank Account Management System

A com   └── resources/
       ├── application.properties      # Oracle database configuration
       ├── oracle-schema.sql          # Oracle database schema with sequences
       └── oracle-data.sql           # Sample data for Oracle-line based bank account management system built with Spring Boot, Hibernate, and H2 database.

## Features

- **Create Account**: Create new bank accounts with unique account numbers
- **Deposit**: Add money to an account
- **Withdraw**: Remove money from an account (with sufficient balance check)
- **Transfer**: Transfer money between accounts
- **Transaction History**: View all transactions for a specific account
- **Balance Check**: Check current account balance
- **List Accounts**: View all accounts in the system

## Technology Stack

- **Java 21 LTS**
- **Spring Boot 3.2.0**
- **Spring Data JPA (Hibernate)**
- **Spring JDBC**
- **Oracle Database** (12c or higher)
- **Maven** for dependency management

## Project Structure

```
src/
├── main/
│   ├── java/com/example/
│   │   ├── App.java                    # Main Spring Boot application
│   │   ├── controller/
│   │   │   └── BankCLIController.java  # Command-line interface
│   │   ├── entity/
│   │   │   ├── Account.java            # Account entity
│   │   │   ├── Transaction.java        # Transaction entity
│   │   │   └── TransactionType.java    # Transaction type enum
│   │   ├── repository/
│   │   │   ├── AccountRepository.java  # JDBC-based account repository
│   │   │   └── TransactionRepository.java # JDBC-based transaction repository
│   │   └── service/
│   │       └── AccountService.java     # Business logic service
│   └── resources/
│       ├── application.properties      # Application configuration
│       ├── schema.sql                  # Database schema
│       └── data.sql                   # Sample data
└── test/
    └── java/com/example/
        └── AppTest.java               # Unit tests
```

## Prerequisites

- Java 21 LTS or higher
- Maven 3.6 or higher
- Oracle Database (12c or higher) or Oracle XE
- Oracle Database user with appropriate privileges

## Database Setup

**Important**: You need to set up Oracle Database before running the application.

### Quick Setup with Oracle XE (Recommended for Development):

1. **Download and Install Oracle XE** from Oracle's website
2. **Create a database user**:
   ```sql
   -- Connect as SYSTEM user
   sqlplus system@localhost:1521:XE
   
   -- Create user
   CREATE USER bankuser IDENTIFIED BY bankpass;
   GRANT CONNECT, RESOURCE TO bankuser;
   GRANT UNLIMITED TABLESPACE TO bankuser;
   ```

3. **Update database configuration** in `application.properties` if needed:
   ```properties
   spring.datasource.url=jdbc:oracle:thin:@localhost:1521:XE
   spring.datasource.username=bankuser
   spring.datasource.password=bankpass
   ```

📖 **Detailed Setup Instructions**: See [ORACLE_SETUP.md](ORACLE_SETUP.md) for comprehensive Oracle database setup guide.

## How to Build and Run

### 1. Clone or Download the Project

```bash
cd Bank_Account_Management_System
```

### 2. Build the Project

**Note**: Ensure Oracle Database is running and accessible before building.

```bash
mvn clean compile
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

Alternatively, you can package the application and run the JAR:

```bash
mvn clean package
java -jar target/Bank_Account_Management_System-1.0-SNAPSHOT.jar
```

## Usage

Once the application starts, you'll see a menu with the following options:

```
=== Bank Account Management System ===
1. Create Account
2. Deposit
3. Withdraw
4. Transfer
5. View Transaction History
6. Check Balance
7. List All Accounts
8. Exit
```

### Sample Usage

The application comes with pre-loaded sample accounts:
- ACC001 (John Doe) - Balance: $1,300.00
- ACC002 (Jane Smith) - Balance: $2,400.50
- ACC003 (Bob Johnson) - Balance: $950.25
- ACC004 (Alice Brown) - Balance: $5,000.00

You can immediately test the features with these accounts or create new ones.

### Example Commands

1. **Check Balance**: Enter option 6, then account number "ACC001"
2. **Deposit**: Enter option 2, account "ACC001", amount "500.00"
3. **Transfer**: Enter option 4, from "ACC001", to "ACC002", amount "100.00"
4. **View History**: Enter option 5, account "ACC001"

## Database Access

The application uses Oracle Database. You can access and query the database using:

### Oracle SQL Developer
1. Download Oracle SQL Developer (free)
2. Create a connection with:
   - Connection Name: Bank App
   - Username: `bankuser`
   - Password: `bankpass`
   - Hostname: `localhost`
   - Port: `1521`
   - Service name: `XE`

### SQL*Plus Command Line
```bash
sqlplus bankuser/bankpass@localhost:1521:XE
```

### Sample Queries
```sql
-- View all accounts
SELECT * FROM accounts;

-- View transaction history
SELECT * FROM transactions ORDER BY transaction_date DESC;

-- Check account balance
SELECT account_number, account_holder_name, balance 
FROM accounts WHERE account_number = 'ACC001';
```

## Key Features

### Transaction Management
- All financial operations are transactional
- Account balances are updated atomically
- Transaction history is maintained for audit purposes

### Data Validation
- Prevents negative balances
- Validates transfer amounts and account existence
- Ensures data integrity with database constraints

### Error Handling
- Comprehensive error messages for invalid operations
- Graceful handling of insufficient funds
- User-friendly error display in CLI

## Testing

Run the tests with:

```bash
mvn test
```

## Configuration

Key configuration properties in `application.properties`:

- Database URL: `spring.datasource.url=jdbc:oracle:thin:@localhost:1521:XE`
- Database User: `spring.datasource.username=bankuser`
- Hibernate Dialect: `spring.jpa.database-platform=org.hibernate.dialect.Oracle12cDialect`
- SQL Logging: `spring.jpa.show-sql=true`

## Architecture

The application follows a layered architecture:

1. **Presentation Layer**: CLI Controller handles user interaction
2. **Service Layer**: Business logic and transaction management
3. **Repository Layer**: JDBC-based data access
4. **Entity Layer**: JPA entities representing database tables

## Future Enhancements

Potential improvements could include:
- REST API endpoints
- Web-based interface
- User authentication and authorization
- Account types and interest calculation
- Transaction limits and daily limits
- Export transaction history to files
- Integration with external banking APIs