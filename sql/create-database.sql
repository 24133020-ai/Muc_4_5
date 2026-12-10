-- Chạy 1 lần trong SSMS / Azure Data Studio (SQL Server không tự tạo database)
IF DB_ID(N'cosmetic_api') IS NULL
    CREATE DATABASE cosmetic_api COLLATE Vietnamese_CI_AS;
GO
-- Các bảng Categories, Products do Hibernate tự tạo khi chạy ứng dụng (ddl-auto=update).
