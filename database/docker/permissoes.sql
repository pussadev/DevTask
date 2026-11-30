USE master;
GO

IF SUSER_ID(N'devtask_app') IS NULL
BEGIN
    CREATE LOGIN devtask_app
    WITH PASSWORD = '$(AppPassword)',
         CHECK_POLICY = ON,
         CHECK_EXPIRATION = OFF;
END
ELSE
BEGIN
    ALTER LOGIN devtask_app
    WITH PASSWORD = '$(AppPassword)';
END;
GO

USE DevTask;
GO

IF USER_ID(N'devtask_app') IS NULL
BEGIN
    CREATE USER devtask_app FOR LOGIN devtask_app;
END;
GO

IF IS_ROLEMEMBER('db_datareader', 'devtask_app') = 0
BEGIN
    ALTER ROLE db_datareader ADD MEMBER devtask_app;
END;
GO

IF IS_ROLEMEMBER('db_datawriter', 'devtask_app') = 0
BEGIN
    ALTER ROLE db_datawriter ADD MEMBER devtask_app;
END;
GO

GRANT EXECUTE ON dbo.sp_relatorio TO devtask_app;
GRANT EXECUTE ON dbo.fn_progresso TO devtask_app;
GO