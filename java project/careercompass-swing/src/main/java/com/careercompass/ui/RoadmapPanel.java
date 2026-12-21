package com.careercompass.ui;

import com.careercompass.model.Career;
import com.careercompass.model.RoadmapItem;
import com.careercompass.model.Student;
import com.careercompass.service.RoadmapService;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;

public class RoadmapPanel extends JPanel {
    private static final Color PAGE_COLOR = AppTheme.PAGE;
    private static final Color TEXT_COLOR = AppTheme.TEXT;
    private static final Color MUTED_COLOR = AppTheme.MUTED;
    private final Student student;
    private final Runnable onProgressChanged;

    public RoadmapPanel(Student student) {
        this(student, () -> { });
    }

    public RoadmapPanel(Student student, Runnable onProgressChanged) {
        this.student = student;
        this.onProgressChanged = onProgressChanged == null ? () -> { } : onProgressChanged;
        RoadmapService roadmapService = new RoadmapService();
        Career targetCareer = roadmapService.getRecommendedCareer(student);
        ArrayList<RoadmapItem> roadmap = roadmapService.getRoadmap(student);
        setLayout(new BorderLayout(0, 18));
        setBackground(PAGE_COLOR);
        setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
        add(createHeading(targetCareer, roadmap.size()), BorderLayout.NORTH);

        if (targetCareer == null) {
            JLabel emptyState = new JLabel("Complete your career assessment to build a personalized roadmap.",
                    SwingConstants.CENTER);
            AppTheme.styleSubtitle(emptyState);
            JPanel emptyPanel = new JPanel(new BorderLayout());
            emptyPanel.setBackground(AppTheme.SURFACE);
            emptyPanel.setBorder(AppTheme.cardBorder());
            emptyPanel.add(emptyState, BorderLayout.CENTER);
            add(emptyPanel, BorderLayout.CENTER);
        } else {
            JTable table = createRoadmapTable(roadmap);
            JScrollPane tableScrollPane = new JScrollPane(table);
            tableScrollPane.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
            add(tableScrollPane, BorderLayout.CENTER);
        }
    }

    private JPanel createHeading(Career targetCareer, int roadmapSize) {
        JPanel heading = new JPanel(new GridLayout(0, 1, 0, 7));
        heading.setOpaque(false);

        JLabel title = new JLabel("Career Roadmap");
        AppTheme.styleTitle(title);
        heading.add(title);

        String targetText = targetCareer == null
                ? "Complete a career assessment to see your personalized roadmap."
                : "Target Career: " + targetCareer.getTitle();
        JLabel target = new JLabel(targetText);
        AppTheme.styleSubtitle(target);
        heading.add(target);

        if (targetCareer != null) {
            JLabel summary = new JLabel(roadmapSize + " learning milestones");
            AppTheme.styleSubtitle(summary);
            heading.add(summary);
        }
        return heading;
    }

    private JTable createRoadmapTable(ArrayList<RoadmapItem> roadmap) {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Sequence", "Level", "Skill", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }

            @Override
            public void setValueAt(Object value, int row, int column) {
                if (column != 3 || row < 0 || row >= roadmap.size()) {
                    return;
                }
                boolean completed = "Completed".equals(value);
                RoadmapItem item = roadmap.get(row);
                item.setCompleted(completed);
                new RoadmapService().setItemCompleted(student, item.getId(), completed);
                super.setValueAt(completed ? "Completed" : "Not Started", row, column);
                SwingUtilities.invokeLater(onProgressChanged);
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
        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(340);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        JComboBox<String> statusChoices = new JComboBox<>(new String[]{"Not Started", "Completed"});
        AppTheme.styleInput(statusChoices);
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(statusChoices));
        return table;
    }
}
