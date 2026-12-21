package com.careercompass.ui;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;

public class MainFrame extends JFrame {
    public MainFrame() {
        super("CareerCompass - Personalized Student Career Roadmap");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(createContent());
        pack();
        setMinimumSize(new Dimension(640, 400));
        setLocationRelativeTo(null);
    }

    private JPanel createContent() {
        JPanel content = new JPanel(new BorderLayout());
        JLabel welcomeLabel = new JLabel("Welcome to CareerCompass", SwingConstants.CENTER);
        content.add(welcomeLabel, BorderLayout.CENTER);
        return content;
    }
}