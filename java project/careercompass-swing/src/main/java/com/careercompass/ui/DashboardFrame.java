
package com.careercompass.ui;

import com.careercompass.data.AppData;
import com.careercompass.model.AssessmentQuestion;
import com.careercompass.model.Career;
import com.careercompass.model.Progress;
import com.careercompass.model.RoadmapItem;
import com.careercompass.model.Skill;
import com.careercompass.model.Student;
import com.careercompass.service.RoadmapService;
import com.careercompass.service.SkillGapService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class DashboardFrame extends JFrame {

    private static final String[] VIEWS = {
            "Dashboard",
            "My Profile",
            "Career Assessment",
            "Career Recommendation",
            "Skill Gap",
            "Career Roadmap",
            "Progress Tracker"
    };

    private static final Color SIDEBAR = AppTheme.SIDEBAR;
    private static final Color ACCENT = AppTheme.ACCENT;
    private static final Color PAGE = AppTheme.PAGE;
    private static final Color TEXT = AppTheme.TEXT;
    private static final Color MUTED = AppTheme.MUTED;

    private final Student student;
    private final CardLayout cards = new CardLayout();
    private final JPanel views = new JPanel(cards);
    private final ArrayList<JButton> navigationButtons = new ArrayList<>();

    private JPanel dashboardView;
    private JPanel recommendationView;
    private JPanel skillGapView;
    private JPanel roadmapView;
    private JPanel progressView;
    private boolean recommendationLoaded;
    private boolean skillGapLoaded;
    private boolean roadmapLoaded;
    private boolean progressLoaded;

    private final RoadmapService roadmapService = new RoadmapService();

    public DashboardFrame() {
        this(AppData.getCurrentUser());
    }

    public DashboardFrame(Student student) {
        super("CareerCompass - Student Dashboard");

        this.student = student;
        AppData.setCurrentUser(student);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1180, 760);
        setContentPane(createContent());
        setLocationRelativeTo(null);
    }

    private JPanel createContent() {
        JPanel root = new JPanel(new BorderLayout());

        root.add(createSidebar(), BorderLayout.WEST);
        views.setBackground(PAGE);

        dashboardView = createDashboard();
        views.add(dashboardView, VIEWS[0]);

        views.add(createProfile(), VIEWS[1]);
        views.add(createAssessment(), VIEWS[2]);

        recommendationView = createDeferredView();
        views.add(recommendationView, VIEWS[3]);

        skillGapView = createDeferredView();
        views.add(skillGapView, VIEWS[4]);

        roadmapView = createDeferredView();
        views.add(roadmapView, VIEWS[5]);

        progressView = createDeferredView();
        views.add(progressView, VIEWS[6]);

        root.add(views, BorderLayout.CENTER);
        return root;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR);
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(24, 14, 20, 14));
        sidebar.setPreferredSize(new Dimension(230, 0));

        JLabel brand = new JLabel("CareerCompass");
        brand.setForeground(AppTheme.TEXT);
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 21f));
        brand.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 28, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);

        for (int index = 0; index < VIEWS.length; index++) {
            String view = VIEWS[index];
            JButton button = navigationButton(view);

            AppTheme.styleSidebarButton(button, index == 0);
            button.addActionListener(
                    event -> selectView(view, button));

            navigationButtons.add(button);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(6));
        }

        sidebar.add(Box.createVerticalGlue());

        JButton logout = navigationButton("Logout");
        logout.addActionListener(event -> logOut());
        sidebar.add(logout);

        return sidebar;
    }

    private JButton navigationButton(String title) {
        JButton button = new JButton(title);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        AppTheme.styleSidebarButton(button, false);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    private void selectView(String view, JButton selected) {
        if (VIEWS[3].equals(view) && !recommendationLoaded) {
            views.remove(recommendationView);
            recommendationView = createRecommendation();
            views.add(recommendationView, VIEWS[3]);
            recommendationLoaded = true;
        }

        if (VIEWS[4].equals(view) && !skillGapLoaded) {
            views.remove(skillGapView);
            skillGapView = createSkillGap();
            views.add(skillGapView, VIEWS[4]);
            skillGapLoaded = true;
        }

        if (VIEWS[5].equals(view) && !roadmapLoaded) {
            views.remove(roadmapView);
            roadmapView = createRoadmap();
            views.add(roadmapView, VIEWS[5]);
            roadmapLoaded = true;
        }

        if (VIEWS[6].equals(view) && !progressLoaded) {
            refreshProgressView();
        }

        cards.show(views, view);

        for (JButton button : navigationButtons) {
            AppTheme.styleSidebarButton(button, button == selected);
        }
    }

    private JPanel createDashboard() {
        JPanel page = createPage(
                "Welcome, " + studentName(),
                "Your career journey at a glance");

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);

        Career career = getAssessedCareer();

        JPanel careerCard = whitePanel(new BorderLayout(16, 8));
        JPanel careerInfo = new JPanel();
        careerInfo.setOpaque(false);
        careerInfo.setLayout(new BoxLayout(
                careerInfo, BoxLayout.Y_AXIS));

        careerInfo.add(eyebrow("RECOMMENDED CAREER"));
        careerInfo.add(Box.createVerticalStrut(7));
        careerInfo.add(value(
                career == null ? "Not assessed yet" : career.getTitle(), 22));
        careerInfo.add(Box.createVerticalStrut(5));
        careerInfo.add(muted(
                career == null
                        ? "Complete the career assessment or save a recommendation first."
                        : career.getDescription()));

        careerCard.add(careerInfo, BorderLayout.CENTER);

        JPanel match = new JPanel();
        match.setOpaque(false);
        match.setLayout(new BoxLayout(match, BoxLayout.Y_AXIS));
        match.add(eyebrow("CAREER MATCH"));

        JLabel matchValue = value(
                career == null ? "Not assessed" :
                        formatPercentage(getCareerMatch()), 25);
        matchValue.setForeground(ACCENT);

        match.add(Box.createVerticalStrut(8));
        match.add(matchValue);
        careerCard.add(match, BorderLayout.EAST);

        body.add(careerCard, BorderLayout.NORTH);

        Progress progress = roadmapService.getProgress(student);
        ArrayList<RoadmapItem> roadmap = progress.getRoadmapItems();

        int totalMilestones = roadmap.size();
        int completedMilestones = countCompleted(roadmap);
        int completionPercentage =
                (int) Math.round(progress.getCompletionPercentage());

        int totalSkills = career == null
                ? 0 : career.getRequiredSkills().size();

        int completedSkills = career == null
                ? 0 : getCompletedCareerSkillCount(career);

        SkillGapService.Analysis analysis =
                new SkillGapService().analyze(student);

        String nextSkill = analysis.getRecommendedSkills().isEmpty()
                ? (career == null
                    ? "Complete assessment first"
                    : "No skills remaining")
                : analysis.getRecommendedSkills().get(0).getName();

        JPanel metrics = new JPanel(new GridLayout(1, 3, 14, 0));
        metrics.setOpaque(false);

        metrics.add(metric(
                "SKILLS COMPLETED",
                completedSkills + " / " + totalSkills,
                "Required career skills"));

        metrics.add(metric(
                "OVERALL PROGRESS",
                completionPercentage + "%",
                completedMilestones + " of "
                        + totalMilestones + " roadmap milestones"));

        metrics.add(metric(
                "NEXT RECOMMENDED SKILL",
                nextSkill,
                "Based on your career"));

        body.add(metrics, BorderLayout.CENTER);

        JPanel nextStep = whitePanel(new BorderLayout(12, 8));
        nextStep.add(value("Keep your momentum", 18),
                BorderLayout.NORTH);
        nextStep.add(muted(
                "Strengthen core problem-solving skills and add another milestone to your roadmap."),
                BorderLayout.CENTER);

        JButton roadmapButton = new JButton("View Career Roadmap");
        AppTheme.styleSecondaryButton(roadmapButton);
        roadmapButton.addActionListener(event ->
                selectView(VIEWS[5], navigationButtons.get(5)));

        nextStep.add(roadmapButton, BorderLayout.EAST);
        body.add(nextStep, BorderLayout.SOUTH);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createProfile() {
        return new ProfilePanel(student);
    }

    private JPanel createAssessment() {
        return new AssessmentPanel(student, this::refreshCareerViews);
    }

    private JPanel createRecommendation() {
        JPanel page = createPage(
                "Career Recommendation",
                "A career aligned with your profile");

        Career career = getAssessedCareer();

        if (career == null) {
            page.add(muted(
                    "No recommendation found. Complete the assessment or save a recommendation in the database."),
                    BorderLayout.CENTER);
            return page;
        }

        JPanel details = whitePanel(new GridLayout(0, 2, 14, 0));

        detail(details, "CAREER", career.getTitle());
        detail(details, "MATCH", formatPercentage(getCareerMatch()));
        detail(details, "OVERVIEW", career.getDescription());

        String interests = String.join(
                ", ", career.getRelatedInterests());

        detail(details, "RELATED INTERESTS", interests);

        page.add(details, BorderLayout.NORTH);

        JPanel list = listPanel();

        for (Skill skill : career.getRequiredSkills()) {
            addListItem(
                    list, "RECOMMENDED SKILL", skill.getName());
        }

        page.add(new JScrollPane(list), BorderLayout.CENTER);
        return page;
    }

    private JPanel createSkillGap() {
        return new SkillGapPanel(student);
    }

    private JPanel createRoadmap() {
        return new RoadmapPanel(
                student, this::refreshProgressViews);
    }

    private JPanel createProgress() {
        JPanel page = createPage(
                "Progress Tracker",
                "Track your progress toward your career goals");

        Progress progressData = roadmapService.getProgress(student);
        ArrayList<RoadmapItem> roadmap = progressData.getRoadmapItems();
        int completedCount = countCompleted(roadmap);

        int totalCount = roadmap.size();

        int percentage =
                (int) Math.round(progressData.getCompletionPercentage());

        JPanel progress = whitePanel(new BorderLayout(10, 14));
        progress.add(value("Overall Progress", 19),
                BorderLayout.NORTH);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue(percentage);
        bar.setString(percentage + "%");
        bar.setStringPainted(true);
        bar.setForeground(ACCENT);
        bar.setBorderPainted(false);

        progress.add(bar, BorderLayout.CENTER);
        progress.add(muted(
                completedCount + " of " + totalCount
                        + " roadmap milestones completed"),
                BorderLayout.SOUTH);

        page.add(progress, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Sequence", "Level", "Skill", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0
                        ? Integer.class : String.class;
            }
        };

        for (int index = 0; index < roadmap.size(); index++) {
            RoadmapItem item = roadmap.get(index);

            model.addRow(new Object[]{
                    index + 1,
                    item.getCategory(),
                    item.getTitle(),
                    item.isCompleted() ? "Completed" : "Not Started"
            });
        }

        JTable table = new JTable(model);
        AppTheme.styleTable(table);
        table.setAutoCreateRowSorter(true);

        page.add(new JScrollPane(table), BorderLayout.CENTER);
        return page;
    }

    private void refreshDashboardView() {
        views.remove(dashboardView);
        dashboardView = createDashboard();
        views.add(dashboardView, VIEWS[0]);
        views.revalidate();
        views.repaint();
    }

    private void refreshProgressView() {
        views.remove(progressView);
        progressView = createProgress();
        views.add(progressView, VIEWS[6]);
        progressLoaded = true;
        views.revalidate();
        views.repaint();
    }

    private void refreshProgressViews() {
        refreshDashboardView();
        refreshProgressView();
    }

    private void refreshCareerViews() {
        refreshDashboardView();

        views.remove(recommendationView);
        views.remove(skillGapView);
        views.remove(roadmapView);
        views.remove(progressView);
        recommendationLoaded = false;
        skillGapLoaded = false;
        roadmapLoaded = false;
        progressLoaded = false;
        recommendationView = createDeferredView();
        skillGapView = createDeferredView();
        roadmapView = createDeferredView();
        progressView = createDeferredView();
        views.add(recommendationView, VIEWS[3]);
        views.add(skillGapView, VIEWS[4]);
        views.add(roadmapView, VIEWS[5]);
        views.add(progressView, VIEWS[6]);

        views.revalidate();
        views.repaint();

        selectView(VIEWS[3], navigationButtons.get(3));
    }

    private JPanel createPage(String title, String subtitle) {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBorder(
                BorderFactory.createEmptyBorder(30, 34, 30, 34));
        page.setBackground(PAGE);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(
                heading, BoxLayout.Y_AXIS));

        heading.add(value(title, 24));
        heading.add(Box.createVerticalStrut(6));
        heading.add(muted(subtitle));

        page.add(heading, BorderLayout.NORTH);
        return page;
    }

    private JPanel createDeferredView() {
        JPanel panel = new JPanel();
        panel.setBackground(PAGE);
        return panel;
    }

    private int countCompleted(ArrayList<RoadmapItem> roadmap) {
        int completed = 0;
        for (RoadmapItem item : roadmap) {
            if (item.isCompleted()) {
                completed++;
            }
        }
        return completed;
    }

    private JPanel metric(String title, String amount, String note) {
        JPanel panel = whitePanel(new BorderLayout());
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        panel.add(eyebrow(title));
        panel.add(Box.createVerticalStrut(12));

        JLabel amountLabel = value(
                amount, amount.length() > 18 ? 17 : 25);
        panel.add(amountLabel);

        panel.add(Box.createVerticalStrut(8));
        panel.add(muted(note));

        return panel;
    }

    private JPanel listPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(PAGE);
        panel.setLayout(new BoxLayout(
                panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private void addListItem(
            JPanel list, String category, String text) {

        JPanel item = whitePanel(new BorderLayout(8, 5));
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        item.add(eyebrow(category.toUpperCase(Locale.ROOT)),
                BorderLayout.NORTH);
        item.add(muted("<html>" + text + "</html>"),
                BorderLayout.CENTER);

        list.add(item);
        list.add(Box.createVerticalStrut(8));
    }

    private JPanel whitePanel(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        panel.setBorder(AppTheme.cardBorder());
        return panel;
    }

    private void detail(
            JPanel panel, String title, String content) {

        JLabel key = eyebrow(title);

        JLabel detailValue = muted(
                content == null || content.isBlank()
                        ? "Not provided" : content);

        key.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0));
        detailValue.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panel.add(key);
        panel.add(detailValue);
    }

    private JLabel value(String text, float size) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font(
                AppTheme.TITLE_FONT.getName(),
                Font.BOLD,
                Math.round(size)));
        return label;
    }

    private JLabel eyebrow(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font(
                AppTheme.BODY_FONT.getName(),
                Font.BOLD, 11));
        return label;
    }

    private JLabel muted(String text) {
        JLabel label = new JLabel(text);
        AppTheme.styleSubtitle(label);
        return label;
    }

    /*
     * Load the recommended career through RoadmapService.
     * RoadmapService first checks Supabase recommendations,
     * then falls back to the student's assessment result.
     */
    private Career getAssessedCareer() {
        if (student == null) {
            return null;
        }

        return roadmapService.getRecommendedCareer(student);
    }

    private int getCompletedCareerSkillCount(Career career) {
        Set<String> currentSkillNames = new HashSet<>();

        if (student != null && student.getSkills() != null) {
            for (Skill skill : student.getSkills()) {
                if (skill.getName() != null) {
                    currentSkillNames.add(
                            skill.getName().trim()
                                    .toLowerCase(Locale.ROOT));
                }
            }
        }

        int count = 0;

        for (Skill requiredSkill : career.getRequiredSkills()) {
            if (requiredSkill.getName() != null
                    && currentSkillNames.contains(
                            requiredSkill.getName().trim()
                                    .toLowerCase(Locale.ROOT))) {
                count++;
            }
        }

        return count;
    }

    private String studentName() {
        return student == null || student.getName() == null
                ? "Student" : student.getName();
    }

    private double getCareerMatch() {
        if (student == null) {
            return 0.0;
        }

        if (student.getAssessmentResult() != null) {
            return student.getAssessmentResult()
                    .getCareerMatchPercentage();
        }

        return 0.0;
    }

    private String formatPercentage(double percentage) {
        return String.format(Locale.ROOT, "%.0f%%", percentage);
    }

    private void logOut() {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Do you want to log out?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            AppData.setCurrentUser(null);
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
