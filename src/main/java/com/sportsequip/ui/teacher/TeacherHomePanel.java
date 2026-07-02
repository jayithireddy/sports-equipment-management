package com.sportsequip.ui.teacher;

import com.sportsequip.dao.InventoryDAO;
import com.sportsequip.dao.RequestDAO;
import com.sportsequip.model.Alert;
import com.sportsequip.service.AlertManager;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class TeacherHomePanel extends JPanel {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final RequestDAO requestDAO = new RequestDAO();
    private final AlertManager alertManager = new AlertManager();

    private final JLabel totalItemsLabel = new JLabel("0");
    private final JLabel issuedLabel = new JLabel("0");
    private final JLabel alertsLabel = new JLabel("0");

    public TeacherHomePanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Sports equipment");

        JPanel stats = new JPanel(new GridLayout(1, 3, 20, 0));
        stats.setBackground(UiTheme.CONTENT_BG);
        stats.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        stats.add(statCard("Total equipment types", totalItemsLabel));
        stats.add(statCard("Currently issued", issuedLabel));
        stats.add(statCard("Active alerts", alertsLabel));

        JLabel info = new JLabel("Welcome. Use the sidebar to manage inventory, sports, issues, returns, alerts and reports.");
        info.setFont(UiTheme.LABEL_FONT);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UiTheme.CONTENT_BG);
        body.add(stats, BorderLayout.NORTH);
        body.add(info, BorderLayout.SOUTH);

        wrapper.add(body, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);
    }

    private JPanel statCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiTheme.LABEL_FONT);
        titleLabel.setForeground(Color.GRAY);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(titleLabel);
        card.add(valueLabel);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        return card;
    }

    public void refresh() {
        try {
            totalItemsLabel.setText(String.valueOf(inventoryDAO.getAllItems().size()));
            issuedLabel.setText(String.valueOf(requestDAO.getIssuedRequests().size()));
            java.util.List<Alert> alerts = alertManager.getAlerts();
            alertsLabel.setText(String.valueOf(alerts.size()));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load dashboard: " + e.getMessage());
        }
    }
}
