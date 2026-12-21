package com.careercompass.ui;

import com.careercompass.data.AppData;
import com.careercompass.model.Student;
import com.careercompass.service.SupabaseService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.UUID;
import java.util.regex.Pattern;

public class RegisterFrame extends JFrame {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private final JTextField nameField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JPasswordField confirmPasswordField = new JPasswordField(24);
    private final JTextField degreeField = new JTextField(24);
    private final JComboBox<String> semesterBox = new JComboBox<>();

    public RegisterFrame() {
        super("Create Account - CareerCompass");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(createContent());
        pack();
        setMinimumSize(new Dimension(580, 650));
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBorder(BorderFactory.createEmptyBorder(32, 38, 28, 38));
        content.setBackground(AppTheme.PAGE);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Create your account");
        AppTheme.styleTitle(title);
        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        JLabel subtitle = new JLabel("Set up your student profile to get started");
        AppTheme.styleSubtitle(subtitle);
        heading.add(subtitle);
        content.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppTheme.SURFACE);
        form.setBorder(AppTheme.cardBorder());
        AppTheme.styleInput(nameField);
        AppTheme.styleInput(emailField);
        AppTheme.styleInput(passwordField);
        AppTheme.styleInput(confirmPasswordField);
        AppTheme.styleInput(degreeField);
        AppTheme.styleInput(semesterBox);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 7, 8, 7);
        constraints.anchor = GridBagConstraints.WEST;

        addFormRow(form, constraints, 0, "Full Name", nameField);
        addFormRow(form, constraints, 1, "Email", emailField);
        addFormRow(form, constraints, 2, "Password", passwordField);
        addFormRow(form, constraints, 3, "Confirm Password", confirmPasswordField);
        addFormRow(form, constraints, 4, "Degree", degreeField);

        semesterBox.addItem("Select semester");
        for (int semester = 1; semester <= 12; semester++) {
            semesterBox.addItem(Integer.toString(semester));
        }
        addFormRow(form, constraints, 5, "Semester", semesterBox);
        content.add(form, BorderLayout.CENTER);

        JButton registerButton = new JButton("Register");
        JButton clearButton = new JButton("Clear");
        JButton backButton = new JButton("Back to Login");
        registerButton.addActionListener(event -> registerStudent());
        clearButton.addActionListener(event -> clearForm());
        backButton.addActionListener(event -> openLogin());

        JPanel actions = new JPanel(new GridLayout(1, 3, 10, 0));
        actions.setOpaque(false);
        AppTheme.stylePrimaryButton(registerButton);
        AppTheme.styleSecondaryButton(clearButton);
        AppTheme.styleSecondaryButton(backButton);
        actions.add(registerButton);
        actions.add(clearButton);
        actions.add(backButton);
        content.add(actions, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(registerButton);
        return content;
    }

    private void addFormRow(JPanel form, GridBagConstraints constraints, int row,
                            String labelText, java.awt.Component field) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        JLabel label = new JLabel(labelText);
        AppTheme.styleFormLabel(label);
        label.setPreferredSize(new Dimension(145, label.getPreferredSize().height));
        form.add(label, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, constraints);
    }

    private void registerStudent() {
        char[] password = passwordField.getPassword();
        char[] confirmation = confirmPasswordField.getPassword();
        try {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String degree = degreeField.getText().trim();
            String selectedSemester = (String) semesterBox.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || password.length == 0
                    || confirmation.length == 0 || degree.isEmpty()
                    || selectedSemester == null || "Select semester".equals(selectedSemester)) {
                showError("Please complete every field.");
                return;
            }

            if (!EMAIL_PATTERN.matcher(email).matches()) {
                showError("Please enter a valid email address.");
                return;
            }

            if (!Arrays.equals(password, confirmation)) {
                showError("Password and confirmation do not match.");
                return;
            }

                Student student;
                if (SupabaseService.isConfigured()) {
                student = SupabaseService.getInstance().register(
                    name, email, new String(password), degree, Integer.parseInt(selectedSemester));
                } else {
                boolean emailExists = AppData.getRegisteredStudents().stream()
                    .anyMatch(registered -> registered.getEmail().equalsIgnoreCase(email));
                if (emailExists) {
                    showError("An account with this email is already registered.");
                    return;
                }
                student = new Student(
                    UUID.randomUUID().toString(),
                    name,
                    email,
                    new String(password),
                    degree,
                    Integer.parseInt(selectedSemester),
                    new ArrayList<>(),
                    new ArrayList<>(),
                    null,
                    0.0
                );
                AppData.getRegisteredStudents().add(student);
                }
            JOptionPane.showMessageDialog(
                    this,
                    SupabaseService.isConfigured()
                        ? "Your account was created. Check your email if confirmation is enabled."
                        : "Your account has been registered successfully.",
                    "Registration Complete",
                    JOptionPane.INFORMATION_MESSAGE
            );
            clearForm();
            } catch (java.io.IOException exception) {
                showError(exception.getMessage());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                showError("Registration was interrupted. Please try again.");
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Registration Error", JOptionPane.ERROR_MESSAGE);
    }

    private void clearForm() {
        nameField.setText("");
        emailField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        degreeField.setText("");
        semesterBox.setSelectedIndex(0);
        nameField.requestFocusInWindow();
    }

    private void openLogin() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}