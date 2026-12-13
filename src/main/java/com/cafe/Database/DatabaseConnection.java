package com.cafe.Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=AASTCafe;integratedSecurity=true;encrypt=true;trustServerCertificate=true";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }


}
