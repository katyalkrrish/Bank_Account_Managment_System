# Bank Account Management System - Complete Solution with Oracle Database

## Project Overview

This is a complete Bank Account Management System built with Spring Boot, Hibernate, and JDBC, using **Oracle Database** for data persistence. The system provides a command-line interface for managing bank accounts and performing financial transactions.

## Complete Project Structure

```
Bank_Account_Management_System/
├── pom.xml                           # Maven configuration with all dependencies
├── README.md                         # Comprehensive documentation
├── ORACLE_SETUP.md                  # Detailed Oracle database setup guide
├── run.bat                          # Windows batch script to run the app
├── run.ps1                          # PowerShell script to run the app
├── src/
│   ├── main/
│   │   ├── java/com/example/
│   │   │   ├── App.java                    # Main Spring Boot application
│   │   │   ├── controller/
│   │   │   │   └── BankCLIController.java  # CLI interface with menu system
│   │   │   ├── entity/
│   │   │   │   ├── Account.java            # JPA Account entity
│   │   │   │   ├── Transaction.java        # JPA Transaction entity  
│   │   │   │   └── TransactionType.java    # Enum for transaction types
│   │   │   ├── repository/
│   │   │   │   ├── AccountRepository.java  # JDBC-based repository
│   │   │   │   └── TransactionRepository.java # JDBC-based repository
│   │   │   └── service/
│   │   │       └── AccountService.java     # Business logic service
│   │   └── resources/
│   │       ├── application.properties      # Spring Boot configuration
│   │       ├── schema.sql                  # Database table creation
│   │       └── data.sql                   # Sample data insertion
│   └── test/
│       └── java/com/example/
│           ├── AppTest.java               # Basic Spring context test
│           └── service/
│               └── AccountServiceTest.java # Service layer tests
└── target/                               # Maven build directory
```

## Features Implemented

### ✅ Core Banking Operations
1. **Account Creation** - Create new accounts with unique account numbers
2. **Deposit** - Add money to accounts with transaction recording
3. **Withdraw** - Remove money with balance validation
4. **Transfer** - Move money between accounts atomically
5. **Transaction History** - View complete transaction history per account
6. **Balance Inquiry** - Check current account balance
7. **Account Listing** - View all accounts in the system

### ✅ Technical Implementation
- **Spring Boot** framework for dependency injection and configuration
- **Hibernate/JPA** for ORM with entity relationships
- **JDBC** repositories for direct database access
- **Oracle Database** for enterprise-grade data persistence
- **Transactional** operations ensuring data consistency
- **Command Line Interface** for user interaction
- **Maven** for dependency management and build process

### ✅ Data Management
- **Entity Relationships** - Proper mapping between Account and Transaction
- **Oracle Database Schema** - Well-designed tables with sequences and triggers
- **Sample Data** - Pre-loaded test accounts and transactions
- **Oracle SQL Scripts** - Automated database initialization with Oracle-specific syntax
- **Data Validation** - Input validation and business rule enforcement

### ✅ Error Handling & Validation
- Insufficient funds validation
- Account existence verification
- Negative amount prevention
- Duplicate account number prevention
- Comprehensive error messages
- Transaction rollback on failures

## How to Use

### Prerequisites
- Java 21 LTS or higher
- Maven 3.6 or higher
- Oracle Database (12c or higher) or Oracle XE
- Oracle Database user with appropriate privileges

### Database Setup First!
**Important**: Set up Oracle Database before running the application.

See [ORACLE_SETUP.md](ORACLE_SETUP.md) for detailed instructions, or quick setup:

1. Install Oracle XE
2. Create user: `CREATE USER bankuser IDENTIFIED BY bankpass;`
3. Grant privileges: `GRANT CONNECT, RESOURCE TO bankuser;`

### Running the Application

#### Option 1: Using provided scripts (Windows)
```bash
# For Command Prompt
run.bat

# For PowerShell
.\run.ps1
```

#### Option 2: Manual Maven commands
```bash
# Build the project
mvn clean compile

# Run the application
mvn spring-boot:run
```

#### Option 3: JAR execution
```bash
# Package the application
mvn clean package

# Run the JAR
java -jar target/Bank_Account_Management_System-1.0-SNAPSHOT.jar
```

### Sample Usage Flow

1. **Start the application** - You'll see the main menu
2. **List accounts** (Option 7) - See pre-loaded sample accounts:
   - ACC001 (John Doe) - $1,300.00
   - ACC002 (Jane Smith) - $2,400.50
   - ACC003 (Bob Johnson) - $950.25
   - ACC004 (Alice Brown) - $5,000.00

3. **Test operations**:
   - Check balance: Option 6 → Enter "ACC001"
   - Make deposit: Option 2 → Account "ACC001" → Amount "500"
   - Transfer money: Option 4 → From "ACC001" → To "ACC002" → Amount "100"
   - View history: Option 5 → Account "ACC001"

### Menu Options
```
=== Bank Account Management System ===
1. Create Account        - Create new bank account
2. Deposit              - Add money to account
3. Withdraw             - Remove money from account  
4. Transfer             - Move money between accounts
5. View Transaction History - See all transactions
6. Check Balance        - View current balance
7. List All Accounts    - See all accounts
8. Exit                 - Quit application
```

## Database Access (Development)

The H2 console is available at: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bankdb`
- Username: `sa`
- Password: (empty)

## Architecture Highlights

### Layered Architecture
1. **Presentation Layer** - CLI Controller handles user interaction
2. **Service Layer** - Business logic and transaction management  
3. **Repository Layer** - JDBC-based data access with custom queries
4. **Entity Layer** - JPA entities with proper relationships

### Key Design Patterns
- **Dependency Injection** - Spring manages object dependencies
- **Repository Pattern** - Abstracts data access logic
- **Service Pattern** - Encapsulates business rules
- **Command Pattern** - CLI menu system

### Transaction Management
- **@Transactional** annotations ensure data consistency
- **Atomic operations** for transfers and balance updates
- **Rollback capabilities** on operation failures

## Testing

The project includes comprehensive tests:
- **Unit Tests** for service layer operations
- **Integration Tests** with Spring Boot context
- **Test Coverage** for all major banking operations

Run tests with: `mvn test`

## Configuration

Key configuration in `application.properties`:
- Database: H2 in-memory with auto-initialization
- JPA: Hibernate with SQL logging enabled
- Logging: Debug level for development
- Banner: Disabled for cleaner CLI output

This complete solution provides a production-ready bank account management system with all requested features: CLI interface, Maven build, Spring framework, Hibernate ORM, JDBC repositories, and comprehensive banking operations (deposit, withdraw, transfer, history).