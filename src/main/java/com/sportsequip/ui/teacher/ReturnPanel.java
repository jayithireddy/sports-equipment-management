package com.sportsequip.ui.teacher;

import com.sportsequip.dao.RequestDAO;
import com.sportsequip.model.EquipmentRequest;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ReturnPanel extends JPanel {

    private final RequestDAO requestDAO = new RequestDAO();
    private final Runnable onChange;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Request ID", "Student", "Equipment", "Quantity", "Status", "Requested on"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"", "Issued", "Returned"});

    public ReturnPanel(Runnable onChange) {
        this.onChange = onChange;
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Issue / return equipment");

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(UiTheme.CONTENT_BG);
        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(new JLabel("Status:"));
        toolbar.add(statusFilter);
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear filters");
        JButton returnBtn = new JButton("Process return");
        toolbar.add(searchBtn);
        toolbar.add(clearBtn);
        toolbar.add(returnBtn);

        wrapper.add(toolbar, BorderLayout.CENTER);

        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.CONTENT_BG);
        content.add(wrapper, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> runSearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); statusFilter.setSelectedIndex(0); refresh(); });
        returnBtn.addActionListener(e -> processReturn());
    }

    private void runSearch() {
        try {
            List<EquipmentRequest> requests = requestDAO.searchRequests(searchField.getText(), (String) statusFilter.getSelectedItem());
            fillTable(requests);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search failed: " + e.getMessage());
        }
    }

    private void fillTable(List<EquipmentRequest> requests) {
        model.setRowCount(0);
        if (requests.isEmpty()) {
            model.addRow(new Object[]{"", "No records found", "", "", "", ""});
            return;
        }
        for (EquipmentRequest r : requests) {
            model.addRow(new Object[]{
                    r.getRequestId(), r.getStudentName(), r.getItemName(),
                    r.getQuantityRequested(), r.getStatus(), r.getRequestDate()
            });
        }
    }

    private void processReturn() {
        int row = table.getSelectedRow();
        if (row == -1 || model.getValueAt(row, 0).equals("")) {
            JOptionPane.showMessageDialog(this, "Select a request first");
            return;
        }
        int requestId = (int) model.getValueAt(row, 0);
        String status = (String) model.getValueAt(row, 4);
        if (!"Issued".equals(status)) {
            JOptionPane.showMessageDialog(this, "No active issue record found for this request");
            return;
        }

        try {
            EquipmentRequest request = requestDAO.getIssuedRequests().stream()
                    .filter(r -> r.getRequestId() == requestId).findFirst().orElse(null);
            if (request == null) {
                JOptionPane.showMessageDialog(this, "No active issue record found");
                return;
            }

            String[] conditions = {"Good", "Damaged", "Lost"};
            JComboBox<String> conditionCombo = new JComboBox<>(conditions);
            JTextField notesField = new JTextField(20);
            JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
            form.add(new JLabel("Condition on return")); form.add(conditionCombo);
            form.add(new JLabel("Notes (optional)")); form.add(notesField);

            int result = JOptionPane.showConfirmDialog(this, form, "Return equipment",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String condition = (String) conditionCombo.getSelectedItem();
            requestDAO.processReturn(request.getRequestId(), request.getItemId(),
                    request.getQuantityRequested(), condition, notesField.getText().trim());

            refresh();
            onChange.run();
            JOptionPane.showMessageDialog(this, "Return recorded as \"" + condition + "\"");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not process return: " + e.getMessage());
        }
    }

    public void refresh() {
        try {
            fillTable(requestDAO.searchRequests(null, null));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load requests: " + e.getMessage());
        }
    }
}
