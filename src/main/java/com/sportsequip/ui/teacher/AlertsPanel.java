package com.sportsequip.ui.teacher;

import com.sportsequip.model.Alert;
import com.sportsequip.service.AlertManager;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class AlertsPanel extends JPanel {

    private final AlertManager alertManager = new AlertManager();
    private final JPanel listPanel = new JPanel();
    private final JLabel badgeLabel = new JLabel();

    public AlertsPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Alerts");

        badgeLabel.setFont(UiTheme.LABEL_FONT);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBackground(UiTheme.CONTENT_BG);
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        top.add(badgeLabel);
        top.add(refreshBtn);
        wrapper.add(top, BorderLayout.CENTER);

        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(UiTheme.CONTENT_BG);
        JScrollPane scrollPane = new JScrollPane(listPanel);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.CONTENT_BG);
        content.add(wrapper, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            List<Alert> alerts = alertManager.getAlerts();
            listPanel.removeAll();

            if (alerts.isEmpty()) {
                badgeLabel.setText("No alerts");
                JLabel none = new JLabel("Everything looks good. No low-stock or damaged equipment right now.");
                none.setBorder(BorderFactory.createEmptyBorder(10, 4, 10, 4));
                listPanel.add(none);
            } else {
                badgeLabel.setText(alerts.size() + " alert(s)");
                for (Alert alert : alerts) {
                    listPanel.add(buildAlertRow(alert));
                }
            }

            listPanel.revalidate();
            listPanel.repaint();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load alerts: " + e.getMessage());
        }
    }

    private JPanel buildAlertRow(Alert alert) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        row.setBackground(alert.getType() == Alert.Type.LOW_STOCK
                ? new Color(255, 244, 214)
                : new Color(255, 224, 224));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        JLabel tag = new JLabel(alert.getType() == Alert.Type.LOW_STOCK ? "LOW STOCK" : "DAMAGED");
        tag.setForeground(alert.getType() == Alert.Type.LOW_STOCK ? UiTheme.WARNING : UiTheme.DANGER);
        tag.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel message = new JLabel(alert.getMessage());
        message.setFont(UiTheme.LABEL_FONT);
        message.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));

        row.add(tag, BorderLayout.WEST);
        row.add(message, BorderLayout.CENTER);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiTheme.CONTENT_BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        wrapper.add(row, BorderLayout.CENTER);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrapper;
    }
}
