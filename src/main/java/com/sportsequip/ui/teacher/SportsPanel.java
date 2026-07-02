package com.sportsequip.ui.teacher;

import com.sportsequip.dao.SportDAO;
import com.sportsequip.model.Sport;
import com.sportsequip.ui.UiTheme;
import com.sportsequip.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SportsPanel extends JPanel {

    private final SportDAO sportDAO = new SportDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Sport", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public SportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Sports / categories");

        JButton addBtn = new JButton("Add sport");
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(UiTheme.CONTENT_BG);
        toolbar.add(addBtn);
        wrapper.add(toolbar, BorderLayout.CENTER);

        JTable table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.CONTENT_BG);
        content.add(wrapper, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        addBtn.addActionListener(e -> openAddForm());
    }

    private void openAddForm() {
        JTextField nameField = new JTextField(16);
        JTextField descField = new JTextField(16);
        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Sport name")); form.add(nameField);
        form.add(new JLabel("Description")); form.add(descField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add sport",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        var check = Validator.checkNotEmpty(name, "Sport name");
        if (!check.isSuccess()) {
            JOptionPane.showMessageDialog(this, check.getMessage());
            return;
        }
        check = Validator.checkStringLength(name, "Sport name", 50);
        if (!check.isSuccess()) {
            JOptionPane.showMessageDialog(this, check.getMessage());
            return;
        }

        try {
            if (sportDAO.sportNameExists(name)) {
                JOptionPane.showMessageDialog(this, "This sport already exists");
                return;
            }
            sportDAO.addSport(name, descField.getText().trim());
            refresh();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not add sport: " + e.getMessage());
        }
    }

    public void refresh() {
        try {
            model.setRowCount(0);
            List<Sport> sports = sportDAO.getAllSports();
            for (Sport sport : sports) {
                model.addRow(new Object[]{sport.getSportId(), sport.getSportName(), sport.getDescription()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load sports: " + e.getMessage());
        }
    }
}
