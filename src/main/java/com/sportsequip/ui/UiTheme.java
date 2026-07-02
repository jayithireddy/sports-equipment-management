package com.sportsequip.ui;

import javax.swing.*;
import java.awt.*;

/**
 * A handful of shared colours/fonts so every screen looks like it belongs
 * to the same app, without pulling in any UI library.
 */
public class UiTheme {

    public static final Color SIDEBAR_BG = new Color(37, 41, 51);
    public static final Color SIDEBAR_TEXT = new Color(230, 230, 230);
    public static final Color SIDEBAR_SELECTED = new Color(60, 65, 80);
    public static final Color CONTENT_BG = Color.WHITE;
    public static final Color ACCENT = new Color(66, 133, 244);
    public static final Color DANGER = new Color(200, 60, 60);
    public static final Color WARNING = new Color(200, 150, 20);
    public static final Color SUCCESS = new Color(50, 150, 80);

    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 20);
    public static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 13);

    public static JButton sidebarButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setBackground(SIDEBAR_BG);
        button.setForeground(SIDEBAR_TEXT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(LABEL_FONT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.getModel().addChangeListener(e -> {
            if (button.getModel().isRollover()) {
                button.setBackground(SIDEBAR_SELECTED);
            } else {
                button.setBackground(SIDEBAR_BG);
            }
        });
        return button;
    }

    public static JPanel titledPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CONTENT_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel label = new JLabel(title);
        label.setFont(TITLE_FONT);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }
}
