
package com.careercompass.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DB_URL =
        "jdbc:postgresql://aws-0-ap-southeast-1.pooler.supabase.com:5432/postgres?sslmode=require";

    private static final String DB_USER =
        "postgres.lvhkgkwbavvdgdouqfkl";

    private static final String DB_PASSWORD =
        System.getenv("Ankita@170805");

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {

        if (DB_PASSWORD == null || DB_PASSWORD.isBlank()) {
            throw new SQLException(
                "SUPABASE_DB_PASSWORD environment variable is missing."
            );
        }

        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "PostgreSQL JDBC Driver not found.", e
            );
        }

        return DriverManager.getConnection(
            DB_URL,
            DB_USER,
            DB_PASSWORD
        );
    }

    public static boolean testConnection() {

        try (Connection connection = getConnection()) {
            System.out.println("Supabase connected successfully!");
            return connection.isValid(5);

        } catch (SQLException e) {
            System.err.println(
                "Database connection failed: " + e.getMessage()
            );
            return false;
        }
    }

    public static void main(String[] args) {

        if (testConnection()) {
            System.out.println("Database is ready!");
        } else {
            System.out.println("Connection failed.");
        }
    }
}
