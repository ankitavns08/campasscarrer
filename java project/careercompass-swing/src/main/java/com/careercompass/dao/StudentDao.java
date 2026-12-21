package com.careercompass.dao;

import com.careercompass.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class StudentDao {
    public Student findByCredentials(String email, String password) throws SQLException {
        String sql = "SELECT student_id, name, email, password, degree "
                + "FROM public.students "
                + "WHERE LOWER(email) = LOWER(?) AND password = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, password);

            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }

                Student student = new Student();
                student.setId(Long.toString(results.getLong("student_id")));
                student.setName(results.getString("name"));
                student.setEmail(results.getString("email"));
                student.setPassword(results.getString("password"));
                student.setDegree(results.getString("degree"));
                student.setSemester(1);
                student.setSkills(new ArrayList<>());
                student.setInterests(new ArrayList<>());
                return student;
            }
        }
    }
}
