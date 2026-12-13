package org.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Reusable database connection method
    public static Connection getConnection() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/resume_analyzer";
        String username = "root";
        String password = System.getenv("MYSQL_PASSWORD");

        if (password == null || password.isEmpty()) {
            throw new SQLException("MySQL password is not configured!");
        }

        return DriverManager.getConnection(url, username, password);
    }

    // Test database connection
    public static void main(String[] args) {

        try {
            Connection con = getConnection();

            System.out.println("Database Connected Successfully!");

            con.close();

        } catch (SQLException e) {
            System.out.println("Connection Failed!");
            System.out.println(e.getMessage());
        }
    }
}
