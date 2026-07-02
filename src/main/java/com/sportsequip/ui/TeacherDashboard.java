package com.sportsequip.ui;

import com.sportsequip.model.User;
import com.sportsequip.ui.teacher.*;

import javax.swing.*;
import java.awt.*;

public class TeacherDashboard extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);

    private final TeacherHomePanel homePanel;
    private final InventoryPanel inventoryPanel;
    private final SportsPanel sportsPanel;
    private final ReturnPanel returnPanel;
    private final AlertsPanel alertsPanel;
    private final ReportsPanel reportsPanel;

    public TeacherDashboard(User teacher) {
        setTitle("Teacher Dashboard - " + teacher.getFullName());
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        Runnable refreshAll = this::refreshAll;

        homePanel = new TeacherHomePanel();
        inventoryPanel = new InventoryPanel(refreshAll);
        sportsPanel = new SportsPanel();
        returnPanel = new ReturnPanel(refreshAll);
        alertsPanel = new AlertsPanel();
        reportsPanel = new ReportsPanel();

        content.add(homePanel, "HOME");
        content.add(inventoryPanel, "INVENTORY");
        content.add(sportsPanel, "SPORTS");
        content.add(returnPanel, "RETURNS");
        content.add(alertsPanel, "ALERTS");
        content.add(reportsPanel, "REPORTS");

        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        refreshAll();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(190, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JButton homeBtn = UiTheme.sidebarButton("Dashboard");
        JButton inventoryBtn = UiTheme.sidebarButton("Inventory");
        JButton sportsBtn = UiTheme.sidebarButton("Sports");
        JButton returnsBtn = UiTheme.sidebarButton("Issue / Return");
        JButton alertsBtn = UiTheme.sidebarButton("Alerts");
        JButton reportsBtn = UiTheme.sidebarButton("Reports");
        JButton logoutBtn = UiTheme.sidebarButton("Logout");

        homeBtn.addActionListener(e -> { cardLayout.show(content, "HOME"); homePanel.refresh(); });
        inventoryBtn.addActionListener(e -> { cardLayout.show(content, "INVENTORY"); inventoryPanel.refresh(); });
        sportsBtn.addActionListener(e -> { cardLayout.show(content, "SPORTS"); sportsPanel.refresh(); });
        returnsBtn.addActionListener(e -> { cardLayout.show(content, "RETURNS"); returnPanel.refresh(); });
        alertsBtn.addActionListener(e -> { cardLayout.show(content, "ALERTS"); alertsPanel.refresh(); });
        reportsBtn.addActionListener(e -> cardLayout.show(content, "REPORTS"));
        logoutBtn.addActionListener(e -> {
            new WelcomeFrame().setVisible(true);
            dispose();
        });

        sidebar.add(homeBtn);
        sidebar.add(inventoryBtn);
        sidebar.add(sportsBtn);
        sidebar.add(returnsBtn);
        sidebar.add(alertsBtn);
        sidebar.add(reportsBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutBtn);

        return sidebar;
    }

    private void refreshAll() {
        homePanel.refresh();
        alertsPanel.refresh();
    }
}
