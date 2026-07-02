package com.sportsequip.ui.teacher;

import com.sportsequip.service.ReportGenerator;
import com.sportsequip.ui.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;

public class ReportsPanel extends JPanel {

    private final ReportGenerator reportGenerator = new ReportGenerator();
    private final JComboBox<String> reportTypeCombo = new JComboBox<>(
            new String[]{"Inventory Summary", "Usage by Sport", "Low-Stock Alert"});
    private final DefaultTableModel model = new DefaultTableModel();
    private final JTable table = new JTable(model);

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.CONTENT_BG);

        JPanel wrapper = UiTheme.titledPanel("Reports");

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.setBackground(UiTheme.CONTENT_BG);
        JButton generateBtn = new JButton("Generate report");
        JButton exportBtn = new JButton("Export as CSV");
        toolbar.add(new JLabel("Report type:"));
        toolbar.add(reportTypeCombo);
        toolbar.add(generateBtn);
        toolbar.add(exportBtn);
        wrapper.add(toolbar, BorderLayout.CENTER);

        table.setRowHeight(24);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(UiTheme.CONTENT_BG);
        content.add(wrapper, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        generateBtn.addActionListener(e -> generateReport());
        exportBtn.addActionListener(e -> exportReport());
    }

    private void generateReport() {
        try {
            ReportGenerator.Report report;
            switch ((String) reportTypeCombo.getSelectedItem()) {
                case "Usage by Sport":
                    report = reportGenerator.usageBySport();
                    break;
                case "Low-Stock Alert":
                    report = reportGenerator.lowStockAlert();
                    break;
                default:
                    report = reportGenerator.inventorySummary();
            }

            model.setDataVector(new Object[report.rows.size()][], report.columns);
            model.setRowCount(0);
            for (Object[] row : report.rows) {
                model.addRow(row);
            }
            if (report.rows.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No data available for this report yet");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Could not generate report: " + e.getMessage());
        }
    }

    private void exportReport() {
        if (model.getColumnCount() == 0) {
            JOptionPane.showMessageDialog(this, "Generate a report first");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(reportTypeCombo.getSelectedItem() + ".csv"));
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        try {
            reportGenerator.exportTableToCsv(table, chooser.getSelectedFile().getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Report exported successfully");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export report: " + e.getMessage());
        }
    }
}
