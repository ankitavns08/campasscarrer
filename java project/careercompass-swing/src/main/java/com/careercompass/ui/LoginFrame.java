
package com.careercompass.ui;

import com.careercompass.dao.DatabaseConnection;
import com.careercompass.data.AppData;
import com.careercompass.model.Student;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private final JTextField emailField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);

    public LoginFrame() {
        super("Login - CareerCompass");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(createContent());
        setSize(540, 370);
        setMinimumSize(new Dimension(540, 370));
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel createContent() {

        JPanel content = new JPanel(new BorderLayout(0, 22));
        content.setBorder(
                new EmptyBorder(36, 42, 32, 42)
        );
        content.setBackground(AppTheme.PAGE);

        // Heading
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("CareerCompass");
        AppTheme.styleTitle(title);

        JLabel subtitle = new JLabel(
                "Sign in to continue your career journey"
        );
        AppTheme.styleSubtitle(subtitle);

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(subtitle);

        content.add(heading, BorderLayout.NORTH);

        // Login form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.SURFACE);
        form.setBorder(AppTheme.cardBorder());

        AppTheme.styleInput(emailField);
        AppTheme.styleInput(passwordField);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 10, 12, 10);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel emailLabel = new JLabel("Email");
        AppTheme.styleFormLabel(emailLabel);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        form.add(emailLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(emailField, gbc);

        JLabel passwordLabel = new JLabel("Password");
        AppTheme.styleFormLabel(passwordLabel);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0;
        form.add(passwordLabel, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(passwordField, gbc);

        content.add(form, BorderLayout.CENTER);

        // Buttons
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register");
        JButton exitButton = new JButton("Exit");

        AppTheme.stylePrimaryButton(loginButton);
        AppTheme.styleSecondaryButton(registerButton);
        AppTheme.styleSecondaryButton(exitButton);

        loginButton.addActionListener(event -> login());

        registerButton.addActionListener(
                event -> openRegistration()
        );

        exitButton.addActionListener(event -> dispose());

        JPanel actions = new JPanel(
                new GridLayout(1, 3, 10, 0)
        );
        actions.setOpaque(false);

        actions.add(loginButton);
        actions.add(registerButton);
        actions.add(exitButton);

        content.add(actions, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(loginButton);

        return content;
    }

    private void login() {

        String email = emailField.getText().trim();
        char[] passwordChars = passwordField.getPassword();

        try {

            // Validate empty fields
            if (email.isEmpty() || passwordChars.length == 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please enter your email and password.",
                        "Login Error",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            String password = new String(passwordChars);

            // Query the Supabase PostgreSQL database
            String sql =
                    "SELECT student_id, name, email, password, degree " +
                    "FROM public.students " +
                    "WHERE LOWER(email) = LOWER(?) " +
                    "AND password = ?";

            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);
                ps.setString(2, password);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        // Create Student object
                        Student student = new Student();

                        student.setId(
                                String.valueOf(rs.getInt("student_id"))
                        );

                        student.setName(rs.getString("name"));
                        student.setEmail(rs.getString("email"));
                        student.setPassword(rs.getString("password"));
                        student.setDegree(rs.getString("degree"));

                        // Save current user
                        AppData.setCurrentUser(student);

                        JOptionPane.showMessageDialog(
                                this,
                                "Login successful! Welcome, "
                                        + student.getName(),
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        // Open dashboard
                        new DashboardFrame(student).setVisible(true);

                        dispose();

                    } else {

                        JOptionPane.showMessageDialog(
                                this,
                                "Email or password is incorrect.",
                                "Login Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Database connection or query failed:\n"
                            + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } catch (Exception ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "An error occurred:\n" + ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );

        } finally {

            Arrays.fill(passwordChars, '\0');
        }
    }

    private void openRegistration() {

        new RegisterFrame().setVisible(true);
        dispose();
    }
}
