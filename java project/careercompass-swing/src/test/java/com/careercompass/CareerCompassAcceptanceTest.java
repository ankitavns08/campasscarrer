package com.careercompass;

import com.careercompass.data.AppData;
import com.careercompass.model.AssessmentResult;
import com.careercompass.model.Career;
import com.careercompass.model.Skill;
import com.careercompass.model.Student;
import com.careercompass.service.RoadmapService;
import com.careercompass.service.SkillGapService;
import com.careercompass.ui.AppTheme;
import com.careercompass.ui.AssessmentPanel;
import com.careercompass.ui.DashboardFrame;
import com.careercompass.ui.LoginFrame;
import com.careercompass.ui.ProfilePanel;
import com.careercompass.ui.RegisterFrame;
import com.careercompass.ui.RoadmapPanel;
import com.careercompass.ui.SkillGapPanel;

import javax.swing.AbstractButton;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

public final class CareerCompassAcceptanceTest {
    private static final String TEST_EMAIL = "mina.park@example.edu";
    private static final String TEST_PASSWORD = "CompassTest42";

    private CareerCompassAcceptanceTest() {
    }

    public static void main(String[] args) throws Exception {
        require(!GraphicsEnvironment.isHeadless(), "A desktop session is required for Swing acceptance tests.");
        AppTheme.install();
        require(AppData.getRegisteredStudents().isEmpty(), "Acceptance test expects a fresh in-memory student list.");
        AtomicReference<Throwable> failure = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                System.out.println("TEST registration and login navigation");
                testRegistrationAndLoginNavigation();
                System.out.println("TEST login and dashboard");
                testLoginAndDashboard();
                System.out.println("TEST profile module");
                testProfileModule();
                System.out.println("TEST career assessment");
                testAssessmentModule();
                System.out.println("TEST recommendation, gap, roadmap, progress");
                testRecommendationSkillGapRoadmapAndProgress();
                System.out.println("TEST logout");
                testLogout();
            } catch (Throwable throwable) {
                failure.set(throwable);
            } finally {
                for (Window window : Window.getWindows()) {
                    window.dispose();
                }
            }
        });
        if (failure.get() != null) {
            throw new AssertionError("CareerCompass acceptance flow failed", failure.get());
        }
        System.out.println("PASS: CareerCompass end-to-end acceptance flow");
    }

    private static void testRegistrationAndLoginNavigation() throws Exception {
        AtomicReference<LoginFrame> loginReference = new AtomicReference<>();
        onEdt(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
            loginReference.set(login);
            assertButtonContrast(login);
        });
        LoginFrame login = loginReference.get();

        runWithDialog(() -> click(login, "Login"), null);
        require(AppData.getCurrentUser() == null, "Empty login must not establish a session.");
        click(login, "Register");
        RegisterFrame registration = visibleWindow(RegisterFrame.class);
        require(registration != null, "Register button must open RegisterFrame.");
        assertButtonContrast(registration);

        runWithDialog(() -> click(registration, "Register"), null);
        require(AppData.getRegisteredStudents().isEmpty(), "Empty registration must not add a student.");

        fillRegistration(registration, "not-an-email", TEST_PASSWORD, TEST_PASSWORD);
        runWithDialog(() -> click(registration, "Register"), null);
        require(AppData.getRegisteredStudents().isEmpty(), "Invalid email must not add a student.");

        fillRegistration(registration, TEST_EMAIL, TEST_PASSWORD, "DifferentPassword42");
        runWithDialog(() -> click(registration, "Register"), null);
        require(AppData.getRegisteredStudents().isEmpty(), "Mismatched passwords must not add a student.");

        fillRegistration(registration, TEST_EMAIL, TEST_PASSWORD, TEST_PASSWORD);
        runWithDialog(() -> click(registration, "Register"), null);
        require(AppData.getRegisteredStudents().size() == 1, "Valid registration must create one student.");
        Student student = AppData.getRegisteredStudents().get(0);
        require(TEST_EMAIL.equals(student.getEmail()), "Registration must store the email.");
        require(TEST_PASSWORD.equals(student.getPassword()), "Registration must store the password.");

        fillRegistration(registration, TEST_EMAIL.toUpperCase(), TEST_PASSWORD, TEST_PASSWORD);
        runWithDialog(() -> click(registration, "Register"), null);
        require(AppData.getRegisteredStudents().size() == 1, "Duplicate email check must ignore case.");

        click(registration, "Clear");
        require(field(registration, "nameField", JTextField.class).getText().isEmpty(),
                "Clear button must empty registration fields.");
        click(registration, "Back to Login");
        require(visibleWindow(LoginFrame.class) != null, "Back to Login must open LoginFrame.");
    }

    private static void testLoginAndDashboard() throws Exception {
        LoginFrame login = visibleWindow(LoginFrame.class);
        require(login != null, "LoginFrame must be visible after registration.");
        field(login, "emailField", JTextField.class).setText(TEST_EMAIL);
        field(login, "passwordField", JTextField.class).setText("incorrect");
        runWithDialog(() -> click(login, "Login"), null);
        require(AppData.getCurrentUser() == null, "Invalid credentials must not establish a session.");

        field(login, "passwordField", JTextField.class).setText(TEST_PASSWORD);
        click(login, "Login");
        DashboardFrame dashboard = visibleWindow(DashboardFrame.class);
        require(dashboard != null, "Valid login must open DashboardFrame.");
        require(AppData.getCurrentUser() == AppData.getRegisteredStudents().get(0),
                "Login must set the current student.");
        require(containsLabel(dashboard, "Welcome, Mina Park"), "Dashboard must show the logged-in student.");
        assertButtonContrast(dashboard);

        navigateAndAssert(dashboard, "Dashboard", JPanelName.DASHBOARD);
        navigateAndAssert(dashboard, "My Profile", ProfilePanel.class.getSimpleName());
        navigateAndAssert(dashboard, "Career Assessment", AssessmentPanel.class.getSimpleName());
        navigateAndAssert(dashboard, "Career Recommendation", JPanelName.RECOMMENDATION);
        navigateAndAssert(dashboard, "Skill Gap", SkillGapPanel.class.getSimpleName());
        navigateAndAssert(dashboard, "Career Roadmap", RoadmapPanel.class.getSimpleName());
        navigateAndAssert(dashboard, "Progress Tracker", JPanelName.PROGRESS);
    }

    private static void testProfileModule() throws Exception {
        DashboardFrame dashboard = visibleWindow(DashboardFrame.class);
        click(dashboard, "My Profile");
        ProfilePanel profile = activeComponent(dashboard, ProfilePanel.class);
        require(profile != null, "My Profile navigation must display ProfilePanel.");

        field(profile, "nameField", JTextField.class).setText("Mina Park");
        field(profile, "emailField", JTextField.class).setText(TEST_EMAIL);
        field(profile, "degreeField", JTextField.class).setText("BSc Computer Science");
        field(profile, "semesterBox", JComboBox.class).setSelectedItem("4");
        runWithDialog(() -> click(profile, "Update Profile"), null);
        Student student = AppData.getCurrentUser();
        require("BSc Computer Science".equals(student.getDegree()), "Profile update must change the Student object.");
        require(student.getSemester() == 4, "Profile update must save the selected semester.");

        field(profile, "newSkillField", JTextField.class).setText("Java");
        click(profile, "Add Skill");
        require(hasSkill(student, "Java"), "Adding a skill must update the current student.");
        runWithDialog(() -> click(profile, "Add Skill"), null);
        require(student.getSkills().size() == 1, "Duplicate skill should not be added twice.");

        @SuppressWarnings("unchecked")
        javax.swing.JList<String> skills = field(profile, "skillsList", javax.swing.JList.class);
        skills.setSelectedIndex(0);
        click(profile, "Remove Selected");
        require(!hasSkill(student, "Java"), "Removing a skill must update the current student.");
        field(profile, "newSkillField", JTextField.class).setText("Java");
        click(profile, "Add Skill");

        @SuppressWarnings("unchecked")
        JComboBox<String> interests = field(profile, "interestChoices", JComboBox.class);
        interests.getEditor().setItem("Systems Design");
        click(profile, "Add Interest");
        require(student.getInterests().contains("Systems Design"), "Adding an interest must update the Student object.");
        javax.swing.JList<?> interestList = field(profile, "interestsList", javax.swing.JList.class);
        interestList.setSelectedIndex(0);
        List<AbstractButton> removeButtons = buttons(profile, "Remove Selected");
        require(removeButtons.size() == 2, "Profile must expose separate skill and interest remove buttons.");
        clickButton(removeButtons.get(1));
        require(!student.getInterests().contains("Systems Design"), "Removing an interest must update the Student object.");

        click(dashboard, "Dashboard");
        require(containsLabel(dashboard, "Welcome, Mina Park"), "Dashboard must remain synchronized with profile data.");
    }

    private static void testAssessmentModule() throws Exception {
        DashboardFrame dashboard = visibleWindow(DashboardFrame.class);
        click(dashboard, "Career Assessment");
        AssessmentPanel assessment = activeComponent(dashboard, AssessmentPanel.class);
        require(assessment != null, "Assessment navigation must display AssessmentPanel.");
        require(AppData.getAssessmentQuestions().size() >= 10 && AppData.getAssessmentQuestions().size() <= 15,
                "Assessment must show between 10 and 15 questions.");
        for (var question : AppData.getAssessmentQuestions()) {
            require(question.getOptions().size() == 4, "Each assessment question must contain four options.");
        }

        Student student = AppData.getCurrentUser();
        runWithDialog(() -> click(assessment, "Submit Assessment"), null);
        require(student.getAssessmentResult() == null, "Incomplete assessment must not store a result.");

        @SuppressWarnings("unchecked")
        Map<String, ButtonGroup> groups = field(assessment, "answerGroups", Map.class);
        require(groups.size() == AppData.getAssessmentQuestions().size(), "Every question must have an answer group.");
        for (ButtonGroup group : groups.values()) {
            require(group.getButtonCount() == 4, "Each question must have four radio buttons.");
            group.getElements().nextElement().doClick(0);
        }
        runWithDialog(() -> click(assessment, "Submit Assessment"), null);

        AssessmentResult result = student.getAssessmentResult();
        require(result != null, "Complete assessment must store its result on the student.");
        require(result.getAnswers().size() == AppData.getAssessmentQuestions().size(),
                "Assessment result must store every answer.");
        require(result.getCareerScores().size() == 5, "Assessment must score all five careers.");
        require(result.getRecommendedCareer() == student.getRecommendedCareer(),
                "Assessment and Student must share the recommended career.");
        require(result.getCareerMatchPercentage() == student.getCareerMatchPercentage(),
                "Assessment and Student must share the career match percentage.");
    }

    private static void testRecommendationSkillGapRoadmapAndProgress() throws Exception {
        DashboardFrame dashboard = visibleWindow(DashboardFrame.class);
        Student student = AppData.getCurrentUser();
        Career career = student.getAssessmentResult().getRecommendedCareer();
        require(career != null, "Recommendation must exist after assessment.");

        click(dashboard, "Career Recommendation");
        require(activeComponent(dashboard, JPanel.class) != null, "Recommendation panel must be navigable.");

        SkillGapService.Analysis analysis = new SkillGapService().analyze(student);
        require(analysis.getTargetCareer() == career, "Skill gap must use the assessment career.");
        require(analysis.getMissingSkillCount() == career.getRequiredSkills().size() - analysis.getCurrentSkills().size(),
                "Skill gap missing count must match current required skills.");
        click(dashboard, "Skill Gap");
        require(activeComponent(dashboard, SkillGapPanel.class) != null, "Skill Gap navigation must display its panel.");

        click(dashboard, "Career Roadmap");
        RoadmapPanel roadmapPanel = activeComponent(dashboard, RoadmapPanel.class);
        require(roadmapPanel != null, "Roadmap navigation must display RoadmapPanel.");
        JTable roadmapTable = findComponent(roadmapPanel, JTable.class);
        require(roadmapTable != null && roadmapTable.getRowCount() == 14,
                "Recommended career roadmap must display all 14 milestones.");
        require("Sequence".equals(roadmapTable.getColumnName(0))
                        && "Level".equals(roadmapTable.getColumnName(1))
                        && "Skill".equals(roadmapTable.getColumnName(2))
                        && "Status".equals(roadmapTable.getColumnName(3)),
                "Roadmap must display sequence, level, skill, and status columns.");

        roadmapTable.getModel().setValueAt("Completed", 0, 3);
        flushEdt();
        RoadmapService roadmapService = new RoadmapService();
        require(roadmapService.getCompletedCount(student) == 1, "Roadmap status must update student progress.");
        require(Math.abs(roadmapService.getCompletionPercentage(student) - 100.0 / 14.0) < 0.001,
                "Progress percentage must be completed milestones divided by total milestones.");

        click(dashboard, "Progress Tracker");
        JProgressBar progressBar = activeComponent(dashboard, JProgressBar.class);
        require(progressBar != null && progressBar.getValue() == 7,
                "Progress Tracker must display the current rounded completion percentage.");

        click(dashboard, "Dashboard");
        require(containsLabel(dashboard, "7%"), "Dashboard progress must update after a roadmap change.");
        require(containsLabel(dashboard, "1 / " + career.getRequiredSkills().size()),
                "Dashboard skill count must reflect current student skills.");
    }

    private static void testLogout() throws Exception {
        DashboardFrame dashboard = visibleWindow(DashboardFrame.class);
        runWithDialog(() -> click(dashboard, "Logout"), "Yes");
        require(AppData.getCurrentUser() == null, "Logout must clear the current student session.");
        require(visibleWindow(LoginFrame.class) != null, "Logout must return to LoginFrame.");
    }

    private static void fillRegistration(RegisterFrame frame, String email, String password, String confirmation) throws Exception {
        field(frame, "nameField", JTextField.class).setText("Mina Park");
        field(frame, "emailField", JTextField.class).setText(email);
        field(frame, "passwordField", JTextField.class).setText(password);
        field(frame, "confirmPasswordField", JTextField.class).setText(confirmation);
        field(frame, "degreeField", JTextField.class).setText("BSc Computing");
        field(frame, "semesterBox", JComboBox.class).setSelectedItem("3");
    }

    private static boolean hasSkill(Student student, String name) {
        return student.getSkills().stream().anyMatch(skill -> name.equalsIgnoreCase(skill.getName()));
    }

    private static void navigateAndAssert(DashboardFrame dashboard, String button, String expectedClass) throws Exception {
        click(dashboard, button);
        Component active = activeComponent(dashboard, Component.class);
        require(active != null, "Navigation must display a panel for " + button + ".");
        if (!"JPanel".equals(expectedClass)) {
            require(expectedClass.equals(active.getClass().getSimpleName()),
                    button + " must display " + expectedClass + " but displayed " + active.getClass().getSimpleName() + ".");
        }
    }

    private static final class JPanelName {
        private static final String DASHBOARD = "JPanel";
        private static final String RECOMMENDATION = "JPanel";
        private static final String PROGRESS = "JPanel";
    }

    private static void runWithDialog(Runnable action, String buttonText) throws Exception {
        onEdt(() -> {
            Timer timer = new Timer(75, event -> {
                for (Window window : Window.getWindows()) {
                    if (window instanceof JDialog dialog && dialog.isShowing()) {
                        if (buttonText == null) {
                            dialog.dispose();
                        } else {
                            AbstractButton modalButton = findButton(dialog, buttonText);
                            if (modalButton == null) {
                                continue;
                            }
                            modalButton.doClick(0);
                        }
                        ((Timer) event.getSource()).stop();
                        return;
                    }
                }
            });
            timer.start();
            action.run();
            timer.stop();
        });
    }

    private static void click(Container root, String buttonText) {
        AbstractButton button = findButton(root, buttonText);
        require(button != null, "Button not found: " + buttonText);
        button.doClick(0);
    }

    private static void clickButton(AbstractButton button) throws Exception {
        onEdt(() -> button.doClick(0));
    }

    private static AbstractButton findButton(Container root, String text) {
        for (Component component : root.getComponents()) {
            if (component instanceof AbstractButton button && text.equals(button.getText())) {
                return button;
            }
            if (component instanceof Container child) {
                AbstractButton found = findButton(child, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static List<AbstractButton> buttons(Container root, String text) {
        ArrayList<AbstractButton> found = new ArrayList<>();
        for (Component component : root.getComponents()) {
            if (component instanceof AbstractButton button && text.equals(button.getText())) {
                found.add(button);
            }
            if (component instanceof Container child) {
                found.addAll(buttons(child, text));
            }
        }
        return found;
    }

    private static boolean containsLabel(Container root, String text) {
        for (Component component : root.getComponents()) {
            if (component instanceof JLabel label && text.equals(label.getText())) {
                return true;
            }
            if (component instanceof Container child && containsLabel(child, text)) {
                return true;
            }
        }
        return false;
    }

    private static void assertButtonContrast(Container root) {
        for (Component component : root.getComponents()) {
            if (component instanceof JButton button) {
                require(AppTheme.BUTTON_TEXT.equals(button.getForeground()),
                        "Button text must be black: " + button.getText());
                require(luminance(button.getBackground()) >= 0.72,
                        "Button background must remain light: " + button.getText());
                require(button.getFont().getSize() >= 14,
                        "Button text must remain readable: " + button.getText());
            }
            if (component instanceof Container child) {
                assertButtonContrast(child);
            }
        }
    }

    private static double luminance(Color color) {
        return (0.2126 * color.getRed() + 0.7152 * color.getGreen() + 0.0722 * color.getBlue()) / 255.0;
    }

    private static <T extends Component> T findComponent(Container root, Class<T> type) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component)) {
                return type.cast(component);
            }
            if (component instanceof Container child) {
                T found = findComponent(child, type);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T extends Component> T activeComponent(DashboardFrame dashboard, Class<T> type) throws Exception {
        JPanel views = field(dashboard, "views", JPanel.class);
        for (Component component : views.getComponents()) {
            if (component.isVisible()) {
                if (type.isInstance(component)) {
                    return type.cast(component);
                }
                if (component instanceof Container container) {
                    T found = findComponent(container, type);
                    if (found != null) {
                        return found;
                    }
                }
            }
        }
        return null;
    }

    private static <T> T field(Object target, String name, Class<T> type) throws Exception {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return type.cast(field.get(target));
    }

    private static <T extends JFrame> T visibleWindow(Class<T> type) {
        for (Window window : Window.getWindows()) {
            if (type.isInstance(window) && window.isShowing()) {
                return type.cast(window);
            }
        }
        return null;
    }

    private static void disposeAllWindows() throws Exception {
        onEdt(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
    }

    private static void flushEdt() throws Exception {
        onEdt(() -> { });
    }

    private static void onEdt(Runnable operation) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            operation.run();
        } else {
            SwingUtilities.invokeAndWait(operation);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
