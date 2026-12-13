-- Chạy trên SQL Server phục vụ học tập tại máy.
IF DB_ID(N'CunCungDB') IS NULL
    EXEC(N'CREATE DATABASE [CunCungDB]');
GO
USE [CunCungDB];
GO
