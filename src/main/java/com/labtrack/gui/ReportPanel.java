package com.labtrack.gui;

import com.labtrack.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ReportPanel extends JPanel {

    private final DefaultTableModel model  = new DefaultTableModel();
    private final JTable            table  = new JTable(model);
    private final JComboBox<String> cmbReport;

    private static final String[] REPORT_NAMES = {
        "1 — Most Borrowed Equipment",
        "2 — Equipment Currently On Loan",
        "3 — Loans Per User",
        "4 — Inventory by Location (Bonus)"
    };

    public ReportPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top controls
        cmbReport = new JComboBox<>(REPORT_NAMES);
        JButton btnRun = new JButton("Run Report");
        btnRun.setFont(btnRun.getFont().deriveFont(Font.BOLD));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        top.add(new JLabel("Select Report:"));
        top.add(cmbReport);
        top.add(btnRun);
        add(top, BorderLayout.NORTH);

        // Results table
        table.setRowHeight(24);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Hint label
        JLabel hint = new JLabel("  Select a report above and click Run Report.");
        hint.setForeground(Color.GRAY);
        add(hint, BorderLayout.SOUTH);

        btnRun.addActionListener(e -> runReport(cmbReport.getSelectedIndex()));
    }

    private void runReport(int index) {
        String sql = switch (index) {
            case 0 -> """
                SELECT e.equipment_id AS "ID",
                       e.name         AS "Equipment Name",
                       e.category     AS "Category",
                       COUNT(l.loan_id) AS "Total Borrows"
                FROM Equipment e
                LEFT JOIN Loans l ON e.equipment_id = l.equipment_id
                GROUP BY e.equipment_id, e.name, e.category
                ORDER BY "Total Borrows" DESC
                """;
            case 1 -> """
                SELECT l.loan_id      AS "Loan ID",
                       e.name         AS "Equipment",
                       u.name         AS "Borrower",
                       u.role         AS "Role",
                       l.borrow_date  AS "Borrowed On",
                       DATEDIFF('DAY', l.borrow_date, CURRENT_DATE) AS "Days Out"
                FROM Loans l
                JOIN Equipment e ON l.equipment_id = e.equipment_id
                JOIN Users     u ON l.user_id      = u.user_id
                WHERE l.return_date IS NULL
                ORDER BY l.borrow_date
                """;
            case 2 -> """
                SELECT u.user_id   AS "User ID",
                       u.name      AS "Name",
                       u.role      AS "Role",
                       COUNT(l.loan_id) AS "Total Loans",
                       SUM(CASE WHEN l.return_date IS NULL THEN 1 ELSE 0 END) AS "Active Loans"
                FROM Users u
                LEFT JOIN Loans l ON u.user_id = l.user_id
                GROUP BY u.user_id, u.name, u.role
                ORDER BY "Total Loans" DESC
                """;
            case 3 -> """
                SELECT loc.lab_name AS "Lab",
                       COUNT(e.equipment_id) AS "Total",
                       SUM(CASE WHEN e.status = 'Available'         THEN 1 ELSE 0 END) AS "Available",
                       SUM(CASE WHEN e.status = 'On Loan'           THEN 1 ELSE 0 END) AS "On Loan",
                       SUM(CASE WHEN e.status = 'Under Maintenance' THEN 1 ELSE 0 END) AS "Maintenance"
                FROM Locations loc
                LEFT JOIN Equipment e ON loc.location_id = e.location_id
                GROUP BY loc.location_id, loc.lab_name
                ORDER BY loc.lab_name
                """;
            default -> null;
        };
        if (sql == null) return;

        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet  rs = st.executeQuery(sql)) {

            ResultSetMetaData meta = rs.getMetaData();
            int cols = meta.getColumnCount();

            // Rebuild table model with new columns
            model.setRowCount(0);
            model.setColumnCount(0);
            for (int i = 1; i <= cols; i++)
                model.addColumn(meta.getColumnLabel(i));

            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) row[i] = rs.getObject(i + 1);
                model.addRow(row);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Report error:\n" + e.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
