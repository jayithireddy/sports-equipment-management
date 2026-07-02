package com.sportsequip.ui;

import com.sportsequip.model.User;
import com.sportsequip.ui.student.MyRequestsPanel;
import com.sportsequip.ui.student.RequestEquipmentPanel;
import com.sportsequip.ui.student.StudentHomePanel;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final StudentHomePanel homePanel;
    private final RequestEquipmentPanel requestPanel;
    private final MyRequestsPanel myRequestsPanel;

    public StudentDashboard(User student) {
        setTitle("Student Portal - " + student.getFullName());
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        homePanel = new StudentHomePanel(student);
        requestPanel = new RequestEquipmentPanel(student, this::refreshAll);
        myRequestsPanel = new MyRequestsPanel(student);

        content.add(homePanel, "HOME");
        content.add(requestPanel, "REQUEST");
        content.add(myRequestsPanel, "HISTORY");

        add(buildSidebar(student), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel buildSidebar(User student) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton homeBtn = UiTheme.sidebarButton("Dashboard");
        JButton requestBtn = UiTheme.sidebarButton("Request Equipment");
        JButton historyBtn = UiTheme.sidebarButton("My Requests");
        JButton logoutBtn = UiTheme.sidebarButton("Logout");

        homeBtn.addActionListener(e -> { cardLayout.show(content, "HOME"); refreshAll(); });
        requestBtn.addActionListener(e -> { cardLayout.show(content, "REQUEST"); requestPanel.refresh(); });
        historyBtn.addActionListener(e -> { cardLayout.show(content, "HISTORY"); myRequestsPanel.refresh(); });
        logoutBtn.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });

        sidebar.add(homeBtn);
        sidebar.add(requestBtn);
        sidebar.add(historyBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private void refreshAll() {
        homePanel.refresh();
        myRequestsPanel.refresh();
    }
}
