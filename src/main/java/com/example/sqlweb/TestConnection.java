package com.example.sqlweb;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestConnection {
    public static void main(String[] args) {
        // Ép thời gian chờ tối đa 5 giây (loginTimeout=5)
        String url = "jdbc:sqlserver://localhost:1433;databaseName=QuanLyCoffee;encrypt=true;trustServerCertificate=true;loginTimeout=5;";
        String user = "sa";
        String pass = "1234"; // MẠNH NHỚ ĐỔI LẠI MẬT KHẨU Ở ĐÂY NHÉ

        System.out.println("⏳ Bắt đầu gõ cửa SQL Server...");
        
        try {
            Connection conn = DriverManager.getConnection(url, user, pass);
            System.out.println("✅ KẾT NỐI THÀNH CÔNG RỰC RỠ!");
            conn.close();
        } catch (Exception e) {
            System.out.println("❌ TÓM ĐƯỢC LỖI RỒI:");
            e.printStackTrace(); // Lệnh này sẽ in ra nguyên nhân gốc rễ
        }
    }
}