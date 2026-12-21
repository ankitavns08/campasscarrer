package com.careercompass.ui;

import com.careercompass.model.Career;
import com.careercompass.model.Skill;
import com.careercompass.model.Student;
import com.careercompass.service.SkillGapService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

public class SkillGapPanel extends JPanel {
    private static final Color PAGE_COLOR = AppTheme.PAGE;
    private static final Color TEXT_COLOR = AppTheme.TEXT;
    private static final Color MUTED_COLOR = AppTheme.MUTED;
    private static final Color ACCENT_COLOR = AppTheme.ACCENT;

    public SkillGapPanel(Student student) {
        SkillGapService.Analysis analysis = new SkillGapService().analyze(student);
        setLayout(new BorderLayout(0, 20));
        setBackground(PAGE_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
        add(createHeading(analysis.getTargetCareer(), analysis.getMissingSkillCount()), BorderLayout.NORTH);

        JPanel sections = new JPanel(new GridLayout(1, 3, 14, 0));
        sections.setOpaque(false);
        sections.add(createSkillSection("Your Current Skills", analysis.getCurrentSkills(),
            "No skills have been added to your profile.", "\u2713 ", AppTheme.SUCCESS));
        sections.add(createSkillSection("Missing Skills", analysis.getMissingSkills(),
            analysis.getTargetCareer() == null
                ? "Complete an assessment to see missing skills."
                : "No required skills are missing.", "\u2717 ", AppTheme.ERROR));
        sections.add(createSkillSection("Recommended Skills to Learn Next", analysis.getRecommendedSkills(),
            analysis.getTargetCareer() == null
                ? "Complete an assessment to get recommendations."
                : "No additional skills to recommend.", "\u2192 ", ACCENT_COLOR));
        add(sections, BorderLayout.CENTER);
    }

    private JPanel createHeading(Career targetCareer, int missingSkillCount) {
        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 7));
        heading.setOpaque(false);
        JLabel title = new JLabel("Skill Gap Analysis");
        AppTheme.styleTitle(title);
        heading.add(title);

        String target = targetCareer == null
                ? "Complete a career assessment to choose your target career."
                : "Target Career: " + targetCareer.getTitle();
        JLabel careerLabel = new JLabel(target);
        AppTheme.styleSubtitle(careerLabel);
        heading.add(careerLabel);

        JLabel countLabel = new JLabel("Total missing skills: " + missingSkillCount);
        countLabel.setForeground(ACCENT_COLOR);
        countLabel.setFont(AppTheme.MEDIUM_FONT);
        heading.add(countLabel);
        return heading;
    }

    private JPanel createSkillSection(String title, ArrayList<Skill> skills, String emptyMessage,
                                      String marker, Color markerColor) {
        JPanel section = new JPanel(new BorderLayout(0, 12));
        section.setBackground(Color.WHITE);
        section.setBorder(AppTheme.cardBorder());

        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT_COLOR);
        heading.setFont(AppTheme.MEDIUM_FONT);
        section.add(heading, BorderLayout.NORTH);

        DefaultListModel<String> model = new DefaultListModel<>();
        for (Skill skill : skills) {
            if (skill != null && skill.getName() != null && !skill.getName().isBlank()) {
                model.addElement(marker + skill.getName());
            }
        }

        if (model.isEmpty()) {
            JLabel emptyLabel = new JLabel("<html><div style='text-align:center'>" + emptyMessage + "</div></html>");
            emptyLabel.setForeground(MUTED_COLOR);
            section.add(emptyLabel, BorderLayout.CENTER);
        } else {
            JList<String> list = new JList<>(model);
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            list.setFont(AppTheme.BODY_FONT);
            list.setBackground(AppTheme.SURFACE);
            list.setForeground(markerColor);
            list.setSelectionBackground(AppTheme.SELECTED);
            list.setSelectionForeground(TEXT_COLOR);
            list.setFixedCellHeight(34);
            JScrollPane scrollPane = new JScrollPane(list);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getViewport().setBackground(Color.WHITE);
            section.add(scrollPane, BorderLayout.CENTER);
        }
        return section;
    }
}
