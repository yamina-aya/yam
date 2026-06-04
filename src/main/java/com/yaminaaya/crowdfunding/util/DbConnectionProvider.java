package com.yaminaaya.crowdfunding.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbConnectionProvider {

    private static final String URL = "jdbc:mysql://localhost:3306/crowdfundingv4";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "root123";

    static {
        try {
            // Explicitly load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC Driver not found");
        }
    }

    private DbConnectionProvider() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
