package com.sportsequip.dao;

import com.sportsequip.db.Database;
import com.sportsequip.model.InventoryItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventoryDAO {

    private static final String BASE_SELECT =
            "SELECT i.item_id, i.item_name, i.sport_id, s.sport_name, i.quantity, " +
            "i.condition_status, i.low_stock_threshold " +
            "FROM inventory i JOIN sports s ON i.sport_id = s.sport_id ";

    public List<InventoryItem> getAllItems() throws SQLException {
        return search(null, null, null);
    }

    /**
     * Search/filter used by the inventory panel. Any parameter can be null
     * or blank to mean "don't filter on this".
     */
    public List<InventoryItem> search(String keyword, Integer sportId, String condition) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND i.item_name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        if (sportId != null) {
            sql.append("AND i.sport_id = ? ");
            params.add(sportId);
        }
        if (condition != null && !condition.trim().isEmpty()) {
            sql.append("AND i.condition_status = ? ");
            params.add(condition);
        }
        sql.append("ORDER BY i.item_name");

        List<InventoryItem> items = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    public boolean itemNameExists(String itemName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inventory WHERE item_name = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemName);
            try (ResultSet rs = pst.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void addItem(String itemName, int sportId, int quantity, int lowStockThreshold) throws SQLException {
        String sql = "INSERT INTO inventory (item_name, sport_id, quantity, condition_status, low_stock_threshold) " +
                     "VALUES (?, ?, ?, 'Good', ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemName);
            pst.setInt(2, sportId);
            pst.setInt(3, quantity);
            pst.setInt(4, lowStockThreshold);
            pst.executeUpdate();
        }
    }

    public void updateItem(int itemId, String itemName, int sportId, int quantity, int lowStockThreshold) throws SQLException {
        String sql = "UPDATE inventory SET item_name = ?, sport_id = ?, quantity = ?, low_stock_threshold = ? " +
                     "WHERE item_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, itemName);
            pst.setInt(2, sportId);
            pst.setInt(3, quantity);
            pst.setInt(4, lowStockThreshold);
            pst.setInt(5, itemId);
            pst.executeUpdate();
        }
    }

    public void deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM inventory WHERE item_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, itemId);
            pst.executeUpdate();
        }
    }

    public boolean isItemCurrentlyIssued(int itemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM requests WHERE item_id = ? AND status = 'Issued'";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, itemId);
            try (ResultSet rs = pst.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public List<InventoryItem> getLowStockOrDamagedItems() throws SQLException {
        String sql = BASE_SELECT + "WHERE i.quantity <= i.low_stock_threshold " +
                     "OR i.condition_status IN ('Damaged','Lost') ORDER BY i.item_name";
        List<InventoryItem> items = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        }
        return items;
    }

    private InventoryItem mapRow(ResultSet rs) throws SQLException {
        return new InventoryItem(
                rs.getInt("item_id"),
                rs.getString("item_name"),
                rs.getInt("sport_id"),
                rs.getString("sport_name"),
                rs.getInt("quantity"),
                rs.getString("condition_status"),
                rs.getInt("low_stock_threshold")
        );
    }
}
