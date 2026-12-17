USE master;
GO
CREATE LOGIN phones_user WITH PASSWORD = 'Phones123!', CHECK_POLICY = OFF;
GO

USE ZADANIE;
GO
CREATE USER phones_user FOR LOGIN phones_user;
ALTER ROLE db_owner ADD MEMBER phones_user;
GO