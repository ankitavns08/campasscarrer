package com.careercompass.ui;

import com.careercompass.data.AppData;
import com.careercompass.model.Skill;
import com.careercompass.model.Student;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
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

public class ProfilePanel extends JPanel {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    private static final Color PAGE_COLOR = AppTheme.PAGE;
    private static final Color TEXT_COLOR = AppTheme.TEXT;
    private static final Color MUTED_COLOR = AppTheme.MUTED;

    private final Student student;
    private final JTextField nameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField degreeField = new JTextField(20);
    private final JComboBox<String> semesterBox = new JComboBox<>();
    private final JTextField newSkillField = new JTextField(14);
    private final JComboBox<String> interestChoices = new JComboBox<>();
    private final DefaultListModel<String> skillsModel = new DefaultListModel<>();
    private final DefaultListModel<String> interestsModel = new DefaultListModel<>();
    private final JList<String> skillsList = new JList<>(skillsModel);
    private final JList<String> interestsList = new JList<>(interestsModel);
    private final JPanel skillsListArea = new JPanel(new CardLayout());
    private final JPanel interestsListArea = new JPanel(new CardLayout());

    public ProfilePanel(Student student) {
        this.student = student;
        setLayout(new BorderLayout(18, 18));
        setBackground(PAGE_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
        add(createHeading(), BorderLayout.NORTH);
        add(createBody(), BorderLayout.CENTER);
        loadStudentData();
    }

    private JPanel createHeading() {
        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 6));
        heading.setOpaque(false);
        JLabel title = new JLabel("My Profile");
        AppTheme.styleTitle(title);
        heading.add(title);
        JLabel subtitle = new JLabel("Manage your student information, skills, and interests");
        AppTheme.styleSubtitle(subtitle);
        heading.add(subtitle);
        return heading;
    }

    private JPanel createBody() {
        JPanel body = new JPanel(new GridLayout(1, 2, 16, 0));
        body.setOpaque(false);
        body.add(createInformationSection());

        JPanel collections = new JPanel(new GridLayout(2, 1, 0, 14));
        collections.setOpaque(false);
        collections.add(createSkillsSection());
        collections.add(createInterestsSection());
        body.add(collections);
        return body;
    }

    private JPanel createInformationSection() {
        JPanel section = createSection("Student Information");
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        AppTheme.styleInput(nameField);
        AppTheme.styleInput(emailField);
        AppTheme.styleInput(degreeField);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(9, 4, 9, 4);
        constraints.anchor = GridBagConstraints.WEST;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        addField(fields, constraints, 0, "Student Name", nameField);
        addField(fields, constraints, 1, "Email", emailField);
        addField(fields, constraints, 2, "Degree", degreeField);

        for (int semester = 1; semester <= 12; semester++) {
            semesterBox.addItem(Integer.toString(semester));
        }
        AppTheme.styleInput(semesterBox);
        addField(fields, constraints, 3, "Semester", semesterBox);
        section.add(fields, BorderLayout.CENTER);

        JButton updateButton = new JButton("Update Profile");
        AppTheme.stylePrimaryButton(updateButton);
        updateButton.addActionListener(event -> updateProfile());
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        actions.add(updateButton, BorderLayout.EAST);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    private JPanel createSkillsSection() {
        JPanel section = createSection("Current Skills");
        AppTheme.styleInput(newSkillField);
        styleList(skillsList);
        skillsList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        skillsListArea.setOpaque(false);
        skillsListArea.add(createListScrollPane(skillsList), "list");
        skillsListArea.add(createEmptyListMessage("No skills yet. Add your first skill below."), "empty");
        section.add(skillsListArea, BorderLayout.CENTER);

        JPanel actions = new JPanel(new BorderLayout(8, 8));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        actions.add(newSkillField, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        JButton addButton = new JButton("Add Skill");
        JButton removeButton = new JButton("Remove Selected");
        AppTheme.stylePrimaryButton(addButton);
        AppTheme.styleSecondaryButton(removeButton);
        addButton.addActionListener(event -> addSkill());
        removeButton.addActionListener(event -> removeSkills());
        buttons.add(addButton);
        buttons.add(removeButton);
        actions.add(buttons, BorderLayout.SOUTH);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    private JPanel createInterestsSection() {
        JPanel section = createSection("Interests");
        styleList(interestsList);
        interestsList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        interestsListArea.setOpaque(false);
        interestsListArea.add(createListScrollPane(interestsList), "list");
        interestsListArea.add(createEmptyListMessage("No interests yet. Choose or enter one below."), "empty");
        section.add(interestsListArea, BorderLayout.CENTER);

        interestChoices.setEditable(true);
        interestChoices.addItem("Software development");
        interestChoices.addItem("Data analysis");
        interestChoices.addItem("Artificial intelligence");
        interestChoices.addItem("Web design");
        interestChoices.addItem("Cybersecurity");
        interestChoices.addItem("Problem solving");
        AppTheme.styleInput(interestChoices);

        JPanel actions = new JPanel(new BorderLayout(8, 8));
        actions.setOpaque(false);
        actions.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        actions.add(interestChoices, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new GridLayout(1, 2, 8, 0));
        buttons.setOpaque(false);
        JButton addButton = new JButton("Add Interest");
        JButton removeButton = new JButton("Remove Selected");
        AppTheme.stylePrimaryButton(addButton);
        AppTheme.styleSecondaryButton(removeButton);
        addButton.addActionListener(event -> addInterest());
        removeButton.addActionListener(event -> removeInterests());
        buttons.add(addButton);
        buttons.add(removeButton);
        actions.add(buttons, BorderLayout.SOUTH);
        section.add(actions, BorderLayout.SOUTH);
        return section;
    }

    private JPanel createSection(String title) {
        JPanel section = new JPanel(new BorderLayout(10, 12));
        section.setBackground(Color.WHITE);
        section.setBorder(AppTheme.cardBorder());
        JLabel heading = new JLabel(title);
        AppTheme.styleSectionTitle(heading);
        section.add(heading, BorderLayout.NORTH);
        return section;
    }

    private void addField(JPanel panel, GridBagConstraints constraints, int row,
                          String label, java.awt.Component field) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        JLabel labelComponent = new JLabel(label);
        AppTheme.styleFormLabel(labelComponent);
        panel.add(labelComponent, constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, constraints);
    }

    private void loadStudentData() {
        if (student == null) {
            setFieldsEnabled(false);
            return;
        }

        nameField.setText(valueOrEmpty(student.getName()));
        emailField.setText(valueOrEmpty(student.getEmail()));
        degreeField.setText(valueOrEmpty(student.getDegree()));
        String semester = Integer.toString(student.getSemester());
        if (((javax.swing.DefaultComboBoxModel<String>) semesterBox.getModel()).getIndexOf(semester) < 0) {
            semesterBox.addItem(semester);
        }
        semesterBox.setSelectedItem(semester);

        skillsModel.clear();
        for (Skill skill : student.getSkills()) {
            skillsModel.addElement(valueOrEmpty(skill.getName()));
        }
        interestsModel.clear();
        for (String interest : student.getInterests()) {
            interestsModel.addElement(interest);
        }
        showCollectionState(skillsListArea, skillsModel);
        showCollectionState(interestsListArea, interestsModel);
    }

    private void styleList(JList<String> list) {
        list.setFont(AppTheme.BODY_FONT);
        list.setForeground(TEXT_COLOR);
        list.setBackground(AppTheme.SURFACE);
        list.setSelectionBackground(AppTheme.SELECTED);
        list.setSelectionForeground(TEXT_COLOR);
        list.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
    }

    private JScrollPane createListScrollPane(JList<String> list) {
        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        return scrollPane;
    }

    private JLabel createEmptyListMessage(String message) {
        JLabel label = new JLabel(message, JLabel.CENTER);
        AppTheme.styleSubtitle(label);
        return label;
    }

    private void showCollectionState(JPanel area, DefaultListModel<String> model) {
        ((CardLayout) area.getLayout()).show(area, model.isEmpty() ? "empty" : "list");
    }

    private void setFieldsEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        emailField.setEnabled(enabled);
        degreeField.setEnabled(enabled);
        semesterBox.setEnabled(enabled);
        newSkillField.setEnabled(enabled);
        interestChoices.setEnabled(enabled);
        skillsList.setEnabled(enabled);
        interestsList.setEnabled(enabled);
    }

    private void updateProfile() {
        if (student == null) {
            showError("No student is currently signed in.");
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String degree = degreeField.getText().trim();
        Object selectedSemester = semesterBox.getSelectedItem();
        if (name.isEmpty() || email.isEmpty() || degree.isEmpty() || selectedSemester == null) {
            showError("Please complete every profile field.");
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError("Please enter a valid email address.");
            return;
        }
        boolean duplicateEmail = AppData.getRegisteredStudents().stream()
                .anyMatch(registered -> registered != student
                        && registered.getEmail() != null
                        && registered.getEmail().equalsIgnoreCase(email));
        if (duplicateEmail) {
            showError("Another student is already registered with this email.");
            return;
        }

        student.setName(name);
        student.setEmail(email);
        student.setDegree(degree);
        student.setSemester(Integer.parseInt(selectedSemester.toString()));
        JOptionPane.showMessageDialog(this, "Your profile has been updated.",
                "Profile Updated", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addSkill() {
        if (!requireStudent()) {
            return;
        }
        String skillName = newSkillField.getText().trim();
        if (skillName.isEmpty()) {
            showError("Enter a skill name before adding it.");
            return;
        }
        boolean alreadyAdded = student.getSkills().stream()
                .anyMatch(skill -> skill.getName() != null && skill.getName().equalsIgnoreCase(skillName));
        if (alreadyAdded) {
            showError("That skill is already in your profile.");
            return;
        }

        student.getSkills().add(new Skill(
                UUID.randomUUID().toString(), skillName, "Added to student profile", "Personal", 1
        ));
        skillsModel.addElement(skillName);
        showCollectionState(skillsListArea, skillsModel);
        newSkillField.setText("");
    }

    private void removeSkills() {
        if (!requireStudent()) {
            return;
        }
        int[] selectedIndices = skillsList.getSelectedIndices();
        if (selectedIndices.length == 0) {
            showError("Select at least one skill to remove.");
            return;
        }
        Arrays.sort(selectedIndices);
        for (int index = selectedIndices.length - 1; index >= 0; index--) {
            student.getSkills().remove(selectedIndices[index]);
            skillsModel.remove(selectedIndices[index]);
        }
        showCollectionState(skillsListArea, skillsModel);
    }

    private void addInterest() {
        if (!requireStudent()) {
            return;
        }
        Object selected = interestChoices.getEditor().getItem();
        String interest = selected == null ? "" : selected.toString().trim();
        if (interest.isEmpty()) {
            showError("Choose or enter an interest before adding it.");
            return;
        }
        boolean alreadyAdded = student.getInterests().stream()
                .anyMatch(existing -> existing.equalsIgnoreCase(interest));
        if (alreadyAdded) {
            showError("That interest is already in your profile.");
            return;
        }
        student.getInterests().add(interest);
        interestsModel.addElement(interest);
        showCollectionState(interestsListArea, interestsModel);
        interestChoices.setSelectedIndex(-1);
        interestChoices.getEditor().setItem("");
    }

    private void removeInterests() {
        if (!requireStudent()) {
            return;
        }
        int[] selectedIndices = interestsList.getSelectedIndices();
        if (selectedIndices.length == 0) {
            showError("Select at least one interest to remove.");
            return;
        }
        Arrays.sort(selectedIndices);
        for (int index = selectedIndices.length - 1; index >= 0; index--) {
            student.getInterests().remove(selectedIndices[index]);
            interestsModel.remove(selectedIndices[index]);
        }
        showCollectionState(interestsListArea, interestsModel);
    }

    private boolean requireStudent() {
        if (student != null) {
            return true;
        }
        showError("No student is currently signed in.");
        return false;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Profile Error", JOptionPane.ERROR_MESSAGE);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
