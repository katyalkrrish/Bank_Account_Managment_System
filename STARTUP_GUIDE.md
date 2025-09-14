# Bank Account Management System - Oracle Database Setup Guide

## Overview
Your Bank Account Management System is configured to work with Oracle Database exclusively. This provides enterprise-grade database capabilities for your banking application.

## Prerequisites

Before running the application, you need to set up Oracle Database:

### 1. Install Oracle Database
- **Oracle Database XE (Express Edition)** - Free version suitable for development
- **Oracle Database Standard/Enterprise** - Full version for production

### Download Links:
- Oracle XE: https://www.oracle.com/database/technologies/xe-downloads.html
- Oracle Standard: https://www.oracle.com/database/technologies/oracle-database-software-downloads.html

### 2. Oracle Database Setup

#### Option A: Oracle XE Installation (Recommended for Development)
1. Download Oracle Database XE
2. Run the installer as Administrator
3. Set a password for the SYS and SYSTEM users
4. Note the default connection details:
   - Host: localhost
   - Port: 1521
   - SID: XE

#### Option B: Oracle Standard/Enterprise Installation
1. Download Oracle Database installer
2. Follow the installation wizard
3. Create a database instance
4. Configure listener on port 1521

### 3. Create Database User and Schema

Connect to Oracle as SYSTEM user and run these commands:

```sql
-- Create user for the banking application
CREATE USER bankuser IDENTIFIED BY bankpass;

-- Grant necessary privileges
GRANT CONNECT, RESOURCE TO bankuser;
GRANT CREATE SESSION TO bankuser;
GRANT CREATE TABLE TO bankuser;
GRANT CREATE SEQUENCE TO bankuser;
GRANT CREATE TRIGGER TO bankuser;
GRANT CREATE VIEW TO bankuser;
GRANT CREATE PROCEDURE TO bankuser;

-- Grant tablespace quota
ALTER USER bankuser QUOTA UNLIMITED ON USERS;

-- Grant additional privileges for Spring Boot
GRANT SELECT ON ALL_TABLES TO bankuser;
GRANT SELECT ON ALL_TAB_COLUMNS TO bankuser;
GRANT SELECT ON ALL_SEQUENCES TO bankuser;
```

## Application Configuration

The application is pre-configured with these Oracle settings in `application.properties`:

```properties
# Oracle Database Configuration
spring.datasource.url=jdbc:oracle:thin:@localhost:1521:XE
spring.datasource.username=bankuser
spring.datasource.password=bankpass
spring.datasource.driverClassName=oracle.jdbc.OracleDriver
```

### If Your Oracle Setup is Different:
Update the `src/main/resources/application.properties` file with your Oracle connection details:

- **Different host**: Change `localhost` to your Oracle server IP
- **Different port**: Change `1521` to your Oracle port
- **Different SID**: Change `XE` to your database SID
- **Different credentials**: Update username/password

## Running the Application

### Command:
```bash
mvn spring-boot:run
```

### What Happens:
1. Application connects to Oracle Database
2. Creates tables automatically using `oracle-schema.sql`
3. Inserts sample data using `oracle-data.sql`
4. Starts the CLI interface

## Application Features

### Available Operations:
1. **Create Account** - Create new bank accounts
2. **Deposit** - Add money to accounts  
3. **Withdraw** - Remove money from accounts
4. **Transfer** - Move money between accounts
5. **View History** - See transaction history
6. **Check Balance** - View current account balance
7. **List All Accounts** - Display all accounts

### Java 21 Features Used:
- **Text Blocks** - For readable SQL queries in repositories
- **Switch Expressions** - For clean menu handling in CLI
- **Modern Java Syntax** - Enhanced code readability and maintainability

## Database Schema

The application automatically creates these Oracle tables:

### Tables:
- **ACCOUNTS** - Bank account information
- **TRANSACTIONS** - Transaction history and details

### Sequences:
- **ACCOUNT_SEQ** - Auto-generates account IDs
- **TRANSACTION_SEQ** - Auto-generates transaction IDs

### Triggers:
- **ACCOUNT_TRIGGER** - Auto-populates account IDs
- **TRANSACTION_TRIGGER** - Auto-populates transaction IDs

## Troubleshooting

### Common Oracle Connection Issues:

#### 1. "ORA-01017: invalid username/password"
**Solution:** 
```sql
-- Connect as SYSTEM and recreate user
DROP USER bankuser CASCADE;
CREATE USER bankuser IDENTIFIED BY bankpass;
GRANT CONNECT, RESOURCE TO bankuser;
ALTER USER bankuser QUOTA UNLIMITED ON USERS;
```

#### 2. "ORA-12541: TNS:no listener"
**Solution:**
- Start Oracle Listener: `lsnrctl start`
- Check Oracle services in Windows Services
- Verify Oracle XE service is running

#### 3. "Connection refused"
**Solution:**
- Verify Oracle Database is running
- Check if port 1521 is open
- Confirm Oracle listener is active

#### 4. "ORA-01034: ORACLE not available"
**Solution:**
```bash
# Start Oracle Database
sqlplus / as sysdba
SQL> startup
```

## Quick Start Steps

1. **Install Oracle Database XE**
2. **Create bankuser with required privileges**
3. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```
4. **Use the interactive CLI menu**

## File Structure
```
src/
├── main/
│   ├── java/com/example/
│   │   ├── entity/          # Account & Transaction entities
│   │   ├── repository/      # JDBC repositories with text blocks
│   │   ├── service/         # Business logic
│   │   └── controller/      # CLI interface
│   └── resources/
│       ├── application.properties    # Oracle configuration
│       ├── oracle-schema.sql        # Table creation scripts
│       └── oracle-data.sql          # Sample data
```

## Production Deployment

For production use:
1. Update Oracle connection details in `application.properties`
2. Use proper Oracle Database (not XE)
3. Configure connection pooling parameters
4. Set up Oracle RAC for high availability
5. Implement proper backup strategies

## Support

For Oracle-specific issues:
1. Check Oracle Database documentation
2. Verify Oracle services are running
3. Test connection with SQL*Plus first
4. Review Oracle listener configuration