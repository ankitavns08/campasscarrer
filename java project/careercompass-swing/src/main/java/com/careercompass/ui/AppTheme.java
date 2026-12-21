package com.careercompass.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

public final class AppTheme {
    private static final String NORMAL_BACKGROUND = "careercompass.normalBackground";
    private static final String HOVER_BACKGROUND = "careercompass.hoverBackground";
    private static final String PRESSED_BACKGROUND = "careercompass.pressedBackground";
    private static final String HOVER_STATES_INSTALLED = "careercompass.hoverStatesInstalled";
    private static final String INPUT_FOCUS_INSTALLED = "careercompass.inputFocusInstalled";
    private static final String INPUT_NORMAL_BORDER = "careercompass.inputNormalBorder";

    public static final Color PAGE = new Color(243, 247, 245);
    public static final Color SURFACE = Color.WHITE;
    public static final Color SIDEBAR = new Color(235, 241, 238);
    public static final Color SIDEBAR_HOVER = new Color(223, 233, 228);
    public static final Color ACCENT = new Color(20, 125, 105);
    public static final Color ACCENT_HOVER = new Color(15, 101, 85);
    public static final Color TEXT = new Color(18, 24, 23);
    public static final Color BUTTON_TEXT = Color.BLACK;
    public static final Color MUTED = new Color(63, 74, 71);
    public static final Color BORDER = new Color(218, 229, 225);
    public static final Color SELECTED = new Color(223, 241, 235);
    public static final Color ERROR = new Color(166, 59, 54);
    public static final Color SUCCESS = new Color(35, 119, 81);

    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font MEDIUM_FONT = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 25);

    private AppTheme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("Panel.background", PAGE);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", MEDIUM_FONT);
        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.foreground", BUTTON_TEXT);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.caretForeground", ACCENT);
        UIManager.put("PasswordField.font", BODY_FONT);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("List.font", BODY_FONT);
        UIManager.put("List.foreground", TEXT);
        UIManager.put("List.background", SURFACE);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.selectionBackground", SELECTED);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.font", MEDIUM_FONT);
        UIManager.put("TableHeader.background", PAGE);
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("ProgressBar.foreground", ACCENT);
        UIManager.put("ProgressBar.selectionForeground", Color.WHITE);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.foreground", TEXT);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("OptionPane.buttonFont", MEDIUM_FONT);
        UIManager.put("OptionPane.buttonBackground", SURFACE);
        UIManager.put("OptionPane.buttonForeground", BUTTON_TEXT);
        UIManager.put("OptionPane.border", BorderFactory.createCompoundBorder(
            new LineBorder(BORDER, 1), BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        UIManager.put("ToolTip.background", TEXT);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("ToolTip.font", BODY_FONT);
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );
    }

    public static void styleInput(JComponent input) {
        input.setFont(BODY_FONT);
        input.setForeground(TEXT);
        input.setBackground(SURFACE);
        Border normalBorder = BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );
        input.setBorder(normalBorder);
        input.putClientProperty(INPUT_NORMAL_BORDER, normalBorder);
        if (!Boolean.TRUE.equals(input.getClientProperty(INPUT_FOCUS_INSTALLED))) {
            input.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent event) {
                    input.setBorder(BorderFactory.createCompoundBorder(
                            new LineBorder(ACCENT, 1),
                            BorderFactory.createEmptyBorder(8, 10, 8, 10)
                    ));
                }

                @Override
                public void focusLost(FocusEvent event) {
                    Border border = (Border) input.getClientProperty(INPUT_NORMAL_BORDER);
                    input.setBorder(border);
                }
            });
            input.putClientProperty(INPUT_FOCUS_INSTALLED, Boolean.TRUE);
        }
    }

    public static void styleTitle(JLabel label) {
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT);
    }

    public static void styleSectionTitle(JLabel label) {
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT);
    }

    public static void styleSubtitle(JLabel label) {
        label.setFont(BODY_FONT);
        label.setForeground(MUTED);
    }

    public static void styleFormLabel(JLabel label) {
        label.setFont(MEDIUM_FONT);
        label.setForeground(TEXT);
    }

    public static void stylePrimaryButton(JButton button) {
        button.setFont(MEDIUM_FONT);
        button.setForeground(BUTTON_TEXT);
        button.setBackground(new Color(222, 239, 231));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 17, 10, 17));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setButtonStates(button, new Color(222, 239, 231), new Color(209, 231, 221), new Color(196, 221, 209));
    }

    public static void styleSecondaryButton(JButton button) {
        button.setFont(MEDIUM_FONT);
        button.setForeground(BUTTON_TEXT);
        button.setBackground(SURFACE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(9, 15, 9, 15)
        ));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setButtonStates(button, SURFACE, PAGE, new Color(230, 238, 235));
    }

    public static void styleSidebarButton(JButton button, boolean selected) {
        button.setFont(BODY_FONT);
        button.setForeground(BUTTON_TEXT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(11, 13, 11, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setButtonStates(button,
            selected ? new Color(211, 233, 222) : Color.WHITE,
            selected ? new Color(197, 224, 210) : SIDEBAR_HOVER,
            selected ? new Color(183, 215, 198) : new Color(214, 227, 221));
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setForeground(TEXT);
        table.setBackground(SURFACE);
        table.setRowHeight(40);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(MEDIUM_FONT);
        table.getTableHeader().setBackground(PAGE);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 44));
        table.setRowMargin(1);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
    }

    private static void setButtonStates(JButton button, Color normal, Color hover, Color pressed) {
        button.putClientProperty(NORMAL_BACKGROUND, normal);
        button.putClientProperty(HOVER_BACKGROUND, hover);
        button.putClientProperty(PRESSED_BACKGROUND, pressed);
        button.setBackground(normal);
        if (!Boolean.TRUE.equals(button.getClientProperty(HOVER_STATES_INSTALLED))) {
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent event) {
                    if (button.isEnabled()) {
                        button.setBackground((Color) button.getClientProperty(HOVER_BACKGROUND));
                    }
                }

                @Override
                public void mouseExited(MouseEvent event) {
                    button.setBackground((Color) button.getClientProperty(NORMAL_BACKGROUND));
                }

                @Override
                public void mousePressed(MouseEvent event) {
                    if (button.isEnabled()) {
                        button.setBackground((Color) button.getClientProperty(PRESSED_BACKGROUND));
                    }
                }

                @Override
                public void mouseReleased(MouseEvent event) {
                    if (button.isEnabled()) {
                        boolean inside = button.contains(event.getPoint());
                        button.setBackground((Color) button.getClientProperty(
                                inside ? HOVER_BACKGROUND : NORMAL_BACKGROUND
                        ));
                    }
                }
            });
            button.putClientProperty(HOVER_STATES_INSTALLED, Boolean.TRUE);
        }
    }
}
