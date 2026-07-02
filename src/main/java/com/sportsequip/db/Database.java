package com.sportsequip.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Single place that knows how to talk to the MySQL database.
 * Change DB_URL / DB_USER / DB_PASSWORD here if your MySQL setup is different.
 */
public class Database {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/sports_equipment";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
