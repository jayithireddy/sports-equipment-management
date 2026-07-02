package com.sportsequip.ui.teacher;

import com.sportsequip.dao.InventoryDAO;
import com.sportsequip.dao.SportDAO;
import com.sportsequip.model.InventoryItem;
import com.sportsequip.model.Sport;
import com.sportsequip.ui.UiTheme;
import com.sportsequip.util.Validator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class InventoryPanel extends JPanel {

    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final SportDAO sportDAO = new SportDAO();
    private final Runnable onChange;

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Item", "Sport", "Quantity", "Condition", "Low stock at"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> sportFilter = new JComboBox<>();
    private final JComboBox<String> conditionFilter = new JComboBox<>(new String[]{"", "Good", "Damaged", "Lost"});

    public InventoryPanel(Runnable onChange) {
        this.onChange = onChange;
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Inventory");

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(UiTheme.CONTENT_BG);
        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(new JLabel("Sport:"));
        toolbar.add(sportFilter);
        toolbar.add(new JLabel("Condition:"));
        toolbar.add(conditionFilter);
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear filters");
        toolbar.add(searchBtn);
        toolbar.add(clearBtn);

        JButton addBtn = new JButton("Add item");
        JButton updateBtn = new JButton("Update selected");
        JButton deleteBtn = new JButton("Delete selected");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(UiTheme.CONTENT_BG);
        actions.add(addBtn);
        actions.add(updateBtn);
        actions.add(deleteBtn);

        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setBackground(UiTheme.CONTENT_BG);
        north.add(toolbar);
        north.add(actions);

        wrapper.add(north, BorderLayout.CENTER);

        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.CONTENT_BG);
        content.add(wrapper, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        searchBtn.addActionListener(e -> runSearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); sportFilter.setSelectedIndex(0); conditionFilter.setSelectedIndex(0); refresh(); });
        addBtn.addActionListener(e -> openItemForm(null));
        updateBtn.addActionListener(e -> {
            InventoryItem selected = getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Select an item first");
                return;
            }
            openItemForm(selected);
        });
        deleteBtn.addActionListener(e -> deleteSelected());
    }

    private InventoryItem getSelectedItem() {
        int row = table.getSelectedRow();
        if (row == -1) return null;
        int itemId = (int) model.getValueAt(row, 0);
        try {
            return inventoryDAO.getAllItems().stream()
                    .filter(i -> i.getItemId() == itemId).findFirst().orElse(null);
        } catch (SQLException e) {
            return null;
        }
    }

    private void loadSportFilterOptions() {
        try {
            sportFilter.removeAllItems();
            sportFilter.addItem("");
            for (Sport sport : sportDAO.getAllSports()) {
                sportFilter.addItem(sport.getSportName());
            }
        } catch (SQLException ignored) {
        }
    }

    private void runSearch() {
        try {
            String keyword = searchField.getText();
            String sportName = (String) sportFilter.getSelectedItem();
            String condition = (String) conditionFilter.getSelectedItem();

            Integer sportId = null;
            if (sportName != null && !sportName.isEmpty()) {
                for (Sport sport : sportDAO.getAllSports()) {
                    if (sport.getSportName().equals(sportName)) {
                        sportId = sport.getSportId();
                        break;
                    }
                }
            }

            List<InventoryItem> items = inventoryDAO.search(keyword, sportId, condition);
            fillTable(items);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Search failed: " + e.getMessage());
        }
    }

    private void fillTable(List<InventoryItem> items) {
        model.setRowCount(0);
        if (items.isEmpty()) {
            model.addRow(new Object[]{"", "No records found", "", "", "", ""});
            return;
        }
        for (InventoryItem item : items) {
            model.addRow(new Object[]{
                    item.getItemId(), item.getItemName(), item.getSportName(),
                    item.getQuantity(), item.getConditionStatus(), item.getLowStockThreshold()
            });
        }
    }

    private void openItemForm(InventoryItem existing) {
        try {
            List<Sport> sports = sportDAO.getAllSports();
            if (sports.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Add a sport first before adding equipment");
                return;
            }

            JTextField nameField = new JTextField(existing == null ? "" : existing.getItemName(), 16);
            JComboBox<Sport> sportCombo = new JComboBox<>(sports.toArray(new Sport[0]));
            if (existing != null) {
                for (int i = 0; i < sportCombo.getItemCount(); i++) {
                    if (sportCombo.getItemAt(i).getSportId() == existing.getSportId()) {
                        sportCombo.setSelectedIndex(i);
                    }
                }
            }
            JTextField quantityField = new JTextField(existing == null ? "" : String.valueOf(existing.getQuantity()), 6);
            JTextField thresholdField = new JTextField(existing == null ? "3" : String.valueOf(existing.getLowStockThreshold()), 6);

            JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
            form.add(new JLabel("Equipment name")); form.add(nameField);
            form.add(new JLabel("Sport")); form.add(sportCombo);
            form.add(new JLabel("Quantity")); form.add(quantityField);
            form.add(new JLabel("Low stock threshold")); form.add(thresholdField);

            int result = JOptionPane.showConfirmDialog(this, form,
                    existing == null ? "Add equipment" : "Update equipment",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION) return;

            String name = nameField.getText().trim();
            var check = Validator.checkNotEmpty(name, "Equipment name");
            if (!check.isSuccess()) {
                JOptionPane.showMessageDialog(this, check.getMessage());
                return;
            }
            check = Validator.checkStringLength(name, "Equipment name", 100);
            if (!check.isSuccess()) {
                JOptionPane.showMessageDialog(this, check.getMessage());
                return;
            }

            String quantityText = quantityField.getText().trim();
            if (!quantityText.matches("\\d+")) {
                JOptionPane.showMessageDialog(this, "Quantity must be zero or a positive whole number");
                return;
            }
            String thresholdText = thresholdField.getText().trim();
            check = Validator.checkPositiveInteger(thresholdText, "Low stock threshold");
            if (!check.isSuccess()) {
                JOptionPane.showMessageDialog(this, check.getMessage());
                return;
            }

            int quantity = Integer.parseInt(quantityText);
            int threshold = Integer.parseInt(thresholdText);
            Sport sport = (Sport) sportCombo.getSelectedItem();

            boolean nameTaken = inventoryDAO.itemNameExists(name)
                    && (existing == null || !existing.getItemName().equalsIgnoreCase(name));
            if (nameTaken) {
                JOptionPane.showMessageDialog(this, "An equipment item with this name already exists");
                return;
            }

            if (existing == null) {
                inventoryDAO.addItem(name, sport.getSportId(), quantity, threshold);
            } else {
                inventoryDAO.updateItem(existing.getItemId(), name, sport.getSportId(), quantity, threshold);
            }

            refresh();
            onChange.run();
            JOptionPane.showMessageDialog(this, "Saved successfully");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not save equipment: " + e.getMessage());
        }
    }

    private void deleteSelected() {
        InventoryItem selected = getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select an item first");
            return;
        }
        try {
            if (inventoryDAO.isItemCurrentlyIssued(selected.getItemId())) {
                JOptionPane.showMessageDialog(this, "This equipment is currently issued to a student and cannot be deleted");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete \"" + selected.getItemName() + "\"? This cannot be undone.",
                    "Confirm delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                inventoryDAO.deleteItem(selected.getItemId());
                refresh();
                onChange.run();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not delete equipment: " + e.getMessage());
        }
    }

    public void refresh() {
        loadSportFilterOptions();
        try {
            fillTable(inventoryDAO.getAllItems());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not load inventory: " + e.getMessage());
        }
    }
}
