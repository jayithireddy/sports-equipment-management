package com.sportsequip.service;

import com.sportsequip.db.Database;

import javax.swing.JTable;
import javax.swing.table.TableModel;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds the three report tables the teacher can see on the dashboard, and
 * exports whichever one is on screen to a CSV file.
 */
public class ReportGenerator {

    public static class Report {
        public final String[] columns;
        public final List<Object[]> rows;

        public Report(String[] columns, List<Object[]> rows) {
            this.columns = columns;
            this.rows = rows;
        }
    }

    public Report inventorySummary() throws SQLException {
        String sql = "SELECT i.item_name, s.sport_name, i.quantity, i.condition_status, " +
                     "IF(i.quantity <= i.low_stock_threshold, 'LOW', 'OK') AS stock_status " +
                     "FROM inventory i JOIN sports s ON i.sport_id = s.sport_id ORDER BY i.item_name";
        String[] columns = {"Item", "Sport", "Quantity", "Condition", "Stock status"};
        return runQuery(sql, columns);
    }

    public Report usageBySport() throws SQLException {
        String sql = "SELECT s.sport_name, COUNT(r.request_id) AS times_requested, " +
                     "COALESCE(SUM(r.quantity_requested), 0) AS total_units_borrowed " +
                     "FROM sports s " +
                     "LEFT JOIN inventory i ON i.sport_id = s.sport_id " +
                     "LEFT JOIN requests r ON r.item_id = i.item_id " +
                     "GROUP BY s.sport_name ORDER BY times_requested DESC";
        String[] columns = {"Sport", "Times requested", "Total units borrowed"};
        return runQuery(sql, columns);
    }

    public Report lowStockAlert() throws SQLException {
        String sql = "SELECT i.item_name, s.sport_name, i.quantity, i.low_stock_threshold, i.condition_status " +
                     "FROM inventory i JOIN sports s ON i.sport_id = s.sport_id " +
                     "WHERE i.quantity <= i.low_stock_threshold OR i.condition_status IN ('Damaged','Lost') " +
                     "ORDER BY i.item_name";
        String[] columns = {"Item", "Sport", "Quantity", "Threshold", "Condition"};
        return runQuery(sql, columns);
    }

    private Report runQuery(String sql, String[] columns) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                rows.add(row);
            }
        }
        return new Report(columns, rows);
    }

    public void exportTableToCsv(JTable table, String filePath) throws IOException {
        TableModel model = table.getModel();
        try (FileWriter writer = new FileWriter(filePath)) {
            for (int col = 0; col < model.getColumnCount(); col++) {
                writer.append(model.getColumnName(col));
                if (col < model.getColumnCount() - 1) writer.append(",");
            }
            writer.append("\n");

            for (int row = 0; row < model.getRowCount(); row++) {
                for (int col = 0; col < model.getColumnCount(); col++) {
                    Object value = model.getValueAt(row, col);
                    writer.append(value == null ? "" : value.toString());
                    if (col < model.getColumnCount() - 1) writer.append(",");
                }
                writer.append("\n");
            }
        }
    }
}
