
package com.careercompass.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseTest {

    public static void main(String[] args) {

        System.out.println("Connecting to Supabase...");

        try (Connection con = DatabaseConnection.getConnection()) {

            System.out.println("SUCCESS! Supabase connected.");
            System.out.println("Connection is valid: " + con.isValid(5));

            String sql =
                    "SELECT current_database(), current_user";

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println(
                            "Database: " + rs.getString(1)
                    );

                    System.out.println(
                            "Database user: " + rs.getString(2)
                    );
                }
            }

            // Check whether the students table is accessible
            String tableSql =
                    "SELECT COUNT(*) FROM public.students";

            try (PreparedStatement ps =
                         con.prepareStatement(tableSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println(
                            "Students records: " + rs.getInt(1)
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println("CONNECTION FAILED!");
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
