package com.sportsequip.ui.student;

import com.sportsequip.dao.RequestDAO;
import com.sportsequip.model.EquipmentRequest;
import com.sportsequip.model.User;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class StudentHomePanel extends JPanel {

    private final User student;
    private final JLabel issuedCountLabel = new JLabel("0");
    private final JLabel totalCountLabel = new JLabel("0");
    private final RequestDAO requestDAO = new RequestDAO();

    public StudentHomePanel(User student) {
        this.student = student;
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Sports equipment");

        JPanel stats = new JPanel(new GridLayout(1, 2, 20, 0));
        stats.setBackground(UiTheme.CONTENT_BG);
        stats.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        stats.add(statCard("Items currently issued", issuedCountLabel));
        stats.add(statCard("Total items borrowed", totalCountLabel));

        JLabel info = new JLabel("Welcome " + student.getFullName() + ". Use the sidebar to request equipment or view your history.");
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
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    public void refresh() {
        try {
            List<EquipmentRequest> requests = requestDAO.getRequestsByStudent(student.getUserId());
            long issued = requests.stream().filter(r -> r.getStatus().equals("Issued")).count();
            issuedCountLabel.setText(String.valueOf(issued));
            totalCountLabel.setText(String.valueOf(requests.size()));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load dashboard: " + e.getMessage());
        }
    }
}
