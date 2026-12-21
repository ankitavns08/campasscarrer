package com.careercompass.ui;

import com.careercompass.data.AppData;
import com.careercompass.model.AssessmentQuestion;
import com.careercompass.model.AssessmentResult;
import com.careercompass.model.Career;
import com.careercompass.model.Student;
import com.careercompass.service.CareerRecommendationService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class AssessmentPanel extends JPanel {
    private static final Color PAGE_COLOR = AppTheme.PAGE;
    private static final Color TEXT_COLOR = AppTheme.TEXT;
    private static final Color MUTED_COLOR = AppTheme.MUTED;

    private final Student student;
    private final Runnable onComplete;
    private final List<AssessmentQuestion> questions;
    private final Map<String, ButtonGroup> answerGroups = new LinkedHashMap<>();
    private final Map<String, JPanel> questionCards = new HashMap<>();
    private final CareerRecommendationService recommendationService = new CareerRecommendationService();
    private final JPanel questionList = new JPanel();
    private final JScrollPane questionScrollPane;

    public AssessmentPanel(Student student) {
        this(student, () -> { });
    }

    public AssessmentPanel(Student student, Runnable onComplete) {
        this.student = student;
        this.onComplete = onComplete == null ? () -> { } : onComplete;
        this.questions = new ArrayList<>(AppData.getAssessmentQuestions());
        setLayout(new BorderLayout(0, 14));
        setBackground(PAGE_COLOR);
        setBorder(BorderFactory.createEmptyBorder(24, 30, 22, 30));

        add(createHeader(), BorderLayout.NORTH);
        questionList.setLayout(new BoxLayout(questionList, BoxLayout.Y_AXIS));
        questionList.setBackground(PAGE_COLOR);
        questionList.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        createQuestionCards();
        questionScrollPane = new JScrollPane(questionList);
        questionScrollPane.setBorder(BorderFactory.createEmptyBorder());
        questionScrollPane.getViewport().setBackground(PAGE_COLOR);
        add(questionScrollPane, BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 6));
        header.setOpaque(false);
        JLabel title = new JLabel("Career Assessment");
        AppTheme.styleTitle(title);
        header.add(title);
        JLabel description = new JLabel(
                questions.size() + " questions - select one answer for each before submitting"
        );
        AppTheme.styleSubtitle(description);
        header.add(description);
        return header;
    }

    private void createQuestionCards() {
        for (int index = 0; index < questions.size(); index++) {
            AssessmentQuestion question = questions.get(index);
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(Color.WHITE);
                card.setBorder(AppTheme.cardBorder());

            JLabel heading = new JLabel(String.format(
                    Locale.ROOT, "%02d. %s", index + 1, question.getQuestionText()
            ));
            heading.setFont(AppTheme.MEDIUM_FONT);
            heading.setForeground(TEXT_COLOR);
            heading.setAlignmentX(LEFT_ALIGNMENT);
            card.add(heading);
            card.add(Box.createVerticalStrut(8));

            ButtonGroup group = new ButtonGroup();
            for (String option : question.getOptions()) {
                JRadioButton radioButton = new JRadioButton(option);
                radioButton.setActionCommand(option);
                radioButton.setOpaque(false);
                radioButton.setForeground(TEXT_COLOR);
                radioButton.setFont(AppTheme.BODY_FONT);
                radioButton.setAlignmentX(LEFT_ALIGNMENT);
                group.add(radioButton);
                card.add(radioButton);
            }
            answerGroups.put(question.getId(), group);
            questionCards.put(question.getId(), card);
            questionList.add(card);
            questionList.add(Box.createVerticalStrut(10));
        }
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton submitButton = new JButton("Submit Assessment");
        AppTheme.stylePrimaryButton(submitButton);
        submitButton.addActionListener(event -> submitAssessment());
        footer.add(submitButton);
        return footer;
    }

    private void submitAssessment() {
        if (student == null) {
            showError("No student is currently signed in.");
            return;
        }

        LinkedHashMap<String, String> answers = new LinkedHashMap<>();
        for (int index = 0; index < questions.size(); index++) {
            AssessmentQuestion question = questions.get(index);
            ButtonGroup group = answerGroups.get(question.getId());
            if (group == null || group.getSelection() == null) {
                JPanel unansweredCard = questionCards.get(question.getId());
                if (unansweredCard != null) {
                    questionScrollPane.getViewport().scrollRectToVisible(unansweredCard.getBounds());
                }
                showError("Please answer question " + (index + 1) + " before submitting.");
                return;
            }
            answers.put(question.getId(), group.getSelection().getActionCommand());
        }

        LinkedHashMap<String, Integer> careerScores = recommendationService.calculateCareerScores(questions, answers);
        Career recommendedCareer = recommendationService.recommendCareer(careerScores);
        if (recommendedCareer == null) {
            showError("A career recommendation could not be generated. Please try again.");
            return;
        }

        double matchPercentage = recommendationService.calculateMatchPercentage(careerScores, questions.size());
        AssessmentResult result = new AssessmentResult(
                UUID.randomUUID().toString(),
                student,
                recommendedCareer,
                new HashMap<>(answers),
                recommendationService.calculateTotalScore(careerScores),
                matchPercentage
        );
        result.setCareerScores(careerScores);
        student.setAssessmentResult(result);
        student.setRecommendedCareer(recommendedCareer);
        student.setCareerMatchPercentage(matchPercentage);

        JOptionPane.showMessageDialog(
                this,
                "Your assessment is complete.\nRecommended career: " + recommendedCareer.getTitle()
                        + " (" + String.format(Locale.ROOT, "%.0f%%", matchPercentage) + " match)",
                "Assessment Complete",
                JOptionPane.INFORMATION_MESSAGE
        );
        onComplete.run();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Assessment Incomplete", JOptionPane.ERROR_MESSAGE);
    }
}
