package com.sportsequip.service;

import com.sportsequip.dao.InventoryDAO;
import com.sportsequip.model.Alert;
import com.sportsequip.model.InventoryItem;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Looks at the inventory and works out which items need the teacher's
 * attention: low stock, or reported damaged/lost. Called on dashboard load
 * and again after every inventory or return update.
 */
public class AlertManager {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    public List<Alert> getAlerts() throws SQLException {
        List<Alert> alerts = new ArrayList<>();

        for (InventoryItem item : inventoryDAO.getLowStockOrDamagedItems()) {
            if (item.isLowStock()) {
                alerts.add(new Alert(Alert.Type.LOW_STOCK,
                        item.getItemName() + " is low on stock (" + item.getQuantity() + " left)"));
            }
            if (!"Good".equals(item.getConditionStatus())) {
                alerts.add(new Alert(Alert.Type.DAMAGED,
                        item.getItemName() + " is marked " + item.getConditionStatus()));
            }
        }
        return alerts;
    }
}
