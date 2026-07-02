package com.sportsequip.ui.student;

import com.sportsequip.dao.InventoryDAO;
import com.sportsequip.dao.RequestDAO;
import com.sportsequip.dao.SportDAO;
import com.sportsequip.model.InventoryItem;
import com.sportsequip.model.Sport;
import com.sportsequip.model.User;
import com.sportsequip.util.Validator;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class RequestEquipmentPanel extends JPanel {

    private final User student;
    private final Runnable onRequestMade;

    private final SportDAO sportDAO = new SportDAO();
    private final InventoryDAO inventoryDAO = new InventoryDAO();
    private final RequestDAO requestDAO = new RequestDAO();

    private final JComboBox<Sport> sportCombo = new JComboBox<>();
    private final JComboBox<InventoryItem> itemCombo = new JComboBox<>();
    private final JTextField quantityField = new JTextField(6);
    private final JLabel messageLabel = new JLabel(" ");

    public RequestEquipmentPanel(User student, Runnable onRequestMade) {
        this.student = student;
        this.onRequestMade = onRequestMade;

        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Request equipment");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.CONTENT_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Sport"), gbc);
        gbc.gridx = 1;
        form.add(sportCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Equipment"), gbc);
        gbc.gridx = 1;
        form.add(itemCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Quantity"), gbc);
        gbc.gridx = 1;
        form.add(quantityField, gbc);

        messageLabel.setForeground(UiTheme.DANGER);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(messageLabel, gbc);

        JButton submitBtn = new JButton("Submit request");
        gbc.gridy = 4;
        form.add(submitBtn, gbc);

        sportCombo.addActionListener(e -> loadItemsForSelectedSport());
        submitBtn.addActionListener(e -> submitRequest());

        wrapper.add(form, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        loadSports();
    }

    private void loadSports() {
        try {
            sportCombo.removeAllItems();
            List<Sport> sports = sportDAO.getAllSports();
            for (Sport sport : sports) {
                sportCombo.addItem(sport);
            }
            loadItemsForSelectedSport();
        } catch (SQLException e) {
            messageLabel.setText("Could not load sports: " + e.getMessage());
        }
    }

    private void loadItemsForSelectedSport() {
        itemCombo.removeAllItems();
        Sport selected = (Sport) sportCombo.getSelectedItem();
        if (selected == null) return;
        try {
            List<InventoryItem> items = inventoryDAO.search(null, selected.getSportId(), null);
            for (InventoryItem item : items) {
                if (item.getQuantity() > 0) {
                    itemCombo.addItem(item);
                }
            }
            if (itemCombo.getItemCount() == 0) {
                messageLabel.setForeground(UiTheme.WARNING);
                messageLabel.setText("No equipment currently available for this sport");
            } else {
                messageLabel.setText(" ");
            }
        } catch (SQLException e) {
            messageLabel.setText("Could not load equipment: " + e.getMessage());
        }
    }

    private void submitRequest() {
        messageLabel.setForeground(UiTheme.DANGER);

        InventoryItem item = (InventoryItem) itemCombo.getSelectedItem();
        if (item == null) {
            messageLabel.setText("Select an item to request");
            return;
        }

        var check = Validator.checkPositiveInteger(quantityField.getText(), "Quantity");
        if (!check.isSuccess()) {
            messageLabel.setText(check.getMessage());
            return;
        }
        int quantity = Integer.parseInt(quantityField.getText().trim());

        if (quantity > item.getQuantity()) {
            messageLabel.setText("Insufficient stock available (" + item.getQuantity() + " left)");
            return;
        }

        try {
            if (requestDAO.hasActiveRequest(student.getUserId(), item.getItemId())) {
                messageLabel.setText("You already have an active request for this item");
                return;
            }

            int requestId = requestDAO.createRequest(student.getUserId(), item.getItemId(), quantity);

            quantityField.setText("");
            loadSports();
            onRequestMade.run();

            JOptionPane.showMessageDialog(this,
                    "Request submitted successfully.\nYour request ID is #" + requestId,
                    "Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not submit request:\n" + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refresh() {
        loadSports();
    }
}
