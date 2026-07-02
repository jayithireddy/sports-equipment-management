package com.sportsequip.ui.student;

import com.sportsequip.dao.RequestDAO;
import com.sportsequip.model.EquipmentRequest;
import com.sportsequip.model.User;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MyRequestsPanel extends JPanel {

    private final User student;
    private final RequestDAO requestDAO = new RequestDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Request ID", "Equipment", "Quantity", "Status", "Requested on", "Returned on"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public MyRequestsPanel(User student) {
        this.student = student;
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("My requests");

        JTable table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.setBackground(UiTheme.CONTENT_BG);
        top.add(refreshBtn);

        wrapper.add(top, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.CONTENT_BG);
        content.add(wrapper, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    public void refresh() {
        try {
            model.setRowCount(0);
            List<EquipmentRequest> requests = requestDAO.getRequestsByStudent(student.getUserId());
            if (requests.isEmpty()) {
                model.addRow(new Object[]{"", "No request history available", "", "", "", ""});
                return;
            }
            for (EquipmentRequest r : requests) {
                model.addRow(new Object[]{
                        r.getRequestId(), r.getItemName(), r.getQuantityRequested(),
                        r.getStatus(), r.getRequestDate(), r.getReturnDate()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load request history: " + e.getMessage());
        }
    }
}
