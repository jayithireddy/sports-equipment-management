package com.sportsequip.dao;

import com.sportsequip.db.Database;
import com.sportsequip.model.EquipmentRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {

    private static final String BASE_SELECT =
            "SELECT r.request_id, r.student_id, u.full_name AS student_name, r.item_id, " +
            "i.item_name, r.quantity_requested, r.status, r.request_date, r.return_date " +
            "FROM requests r " +
            "JOIN users u ON r.student_id = u.user_id " +
            "JOIN inventory i ON r.item_id = i.item_id ";

    public boolean hasActiveRequest(int studentId, int itemId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM requests WHERE student_id = ? AND item_id = ? AND status = 'Issued'";
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, studentId);
            pst.setInt(2, itemId);
            try (ResultSet rs = pst.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Creates the request and reduces the inventory quantity in one
     * transaction, so the two changes either both happen or neither does.
     */
    public int createRequest(int studentId, int itemId, int quantity) throws SQLException {
        String insertSql = "INSERT INTO requests (student_id, item_id, quantity_requested, status, request_date) " +
                            "VALUES (?, ?, ?, 'Issued', NOW())";
        String updateSql = "UPDATE inventory SET quantity = quantity - ? WHERE item_id = ? AND quantity >= ?";

        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false);

            int newRequestId;
            try (PreparedStatement pst = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                pst.setInt(1, studentId);
                pst.setInt(2, itemId);
                pst.setInt(3, quantity);
                pst.executeUpdate();
                try (ResultSet keys = pst.getGeneratedKeys()) {
                    keys.next();
                    newRequestId = keys.getInt(1);
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(updateSql)) {
                pst.setInt(1, quantity);
                pst.setInt(2, itemId);
                pst.setInt(3, quantity);
                int rowsUpdated = pst.executeUpdate();
                if (rowsUpdated == 0) {
                    conn.rollback();
                    throw new SQLException("Not enough stock available for this request");
                }
            }

            conn.commit();
            return newRequestId;

        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Processes a return. If the condition is "Good" the stock quantity goes
     * back up; otherwise the item's condition flag is set instead so it no
     * longer counts as available stock.
     */
    public void processReturn(int requestId, int itemId, int quantity, String condition, String notes) throws SQLException {
        String updateRequestSql = "UPDATE requests SET status = 'Returned', return_date = NOW() WHERE request_id = ?";
        String logSql = "INSERT INTO damage_log (request_id, item_id, condition_on_return, notes, logged_at) " +
                        "VALUES (?, ?, ?, ?, NOW())";

        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false);

            if ("Good".equals(condition)) {
                String updateInventorySql = "UPDATE inventory SET quantity = quantity + ? WHERE item_id = ?";
                try (PreparedStatement pst = conn.prepareStatement(updateInventorySql)) {
                    pst.setInt(1, quantity);
                    pst.setInt(2, itemId);
                    pst.executeUpdate();
                }
            } else {
                String updateConditionSql = "UPDATE inventory SET condition_status = ? WHERE item_id = ?";
                try (PreparedStatement pst = conn.prepareStatement(updateConditionSql)) {
                    pst.setString(1, condition);
                    pst.setInt(2, itemId);
                    pst.executeUpdate();
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(logSql)) {
                pst.setInt(1, requestId);
                pst.setInt(2, itemId);
                pst.setString(3, condition);
                pst.setString(4, notes);
                pst.executeUpdate();
            }

            try (PreparedStatement pst = conn.prepareStatement(updateRequestSql)) {
                pst.setInt(1, requestId);
                pst.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<EquipmentRequest> getRequestsByStudent(int studentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE r.student_id = ? ORDER BY r.request_date DESC";
        List<EquipmentRequest> requests = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, studentId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRow(rs));
                }
            }
        }
        return requests;
    }

    public List<EquipmentRequest> getIssuedRequests() throws SQLException {
        String sql = BASE_SELECT + "WHERE r.status = 'Issued' ORDER BY r.request_date";
        List<EquipmentRequest> requests = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                requests.add(mapRow(rs));
            }
        }
        return requests;
    }

    public List<EquipmentRequest> searchRequests(String keyword, String status) throws SQLException {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (u.full_name LIKE ? OR i.item_name LIKE ?) ");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append("AND r.status = ? ");
            params.add(status);
        }
        sql.append("ORDER BY r.request_date DESC");

        List<EquipmentRequest> requests = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pst.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    requests.add(mapRow(rs));
                }
            }
        }
        return requests;
    }

    private EquipmentRequest mapRow(ResultSet rs) throws SQLException {
        Timestamp returnTs = rs.getTimestamp("return_date");
        return new EquipmentRequest(
                rs.getInt("request_id"),
                rs.getInt("student_id"),
                rs.getString("student_name"),
                rs.getInt("item_id"),
                rs.getString("item_name"),
                rs.getInt("quantity_requested"),
                rs.getString("status"),
                rs.getTimestamp("request_date").toString(),
                returnTs == null ? "-" : returnTs.toString()
        );
    }
}
