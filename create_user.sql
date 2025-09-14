-- Create bankuser and grant privileges
CREATE USER bankuser IDENTIFIED BY bankpass;
GRANT CONNECT, RESOURCE, DBA TO bankuser;
GRANT CREATE SESSION TO bankuser;
GRANT CREATE TABLE TO bankuser;
GRANT CREATE SEQUENCE TO bankuser;
GRANT CREATE VIEW TO bankuser;
GRANT CREATE PROCEDURE TO bankuser;
GRANT CREATE TRIGGER TO bankuser;
GRANT UNLIMITED TABLESPACE TO bankuser;

-- Verify user creation
SELECT username FROM all_users WHERE username = 'BANKUSER';

EXIT;