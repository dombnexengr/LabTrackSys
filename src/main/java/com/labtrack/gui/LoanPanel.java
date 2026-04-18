package com.labtrack.gui;

import com.labtrack.dao.EquipmentDAO;
import com.labtrack.dao.LoanDAO;
import com.labtrack.model.Loan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class LoanPanel extends JPanel {

    private final LoanDAO           dao;
    private final EquipmentDAO      eqDao    = new EquipmentDAO();
    private final EquipmentPanel    eqPanel;   // refreshed after borrow/return
    private final DefaultTableModel model;
    private final JTable            table;
    private final JCheckBox         chkActive = new JCheckBox("Show active loans only", false);

    private static final String[] COLS =
        {"Loan ID", "Equipment", "Borrower", "Borrowed", "Returned", "Status"};

    public LoanPanel(EquipmentPanel equipmentPanel) {
        this.eqPanel = equipmentPanel;
        this.dao     = new LoanDAO();

        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top bar: title + filter checkbox
        JLabel title = new JLabel("Loans");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(chkActive, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(5).setMaxWidth(90);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnBorrow  = new JButton("Borrow");
        JButton btnReturn  = new JButton("Return");
        JButton btnDelete  = new JButton("Delete Record");
        JButton btnRefresh = new JButton("Refresh");

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        bar.add(btnBorrow); bar.add(btnReturn); bar.add(btnDelete); bar.add(btnRefresh);
        add(bar, BorderLayout.SOUTH);

        btnBorrow.addActionListener(e -> borrowEquipment());
        btnReturn.addActionListener(e -> returnEquipment());
        btnDelete.addActionListener(e -> deleteLoan());
        btnRefresh.addActionListener(e -> refresh());
        chkActive.addActionListener(e -> refresh());

        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Loan loan : dao.getAll()) {
                if (chkActive.isSelected() && !loan.isActive()) continue;
                model.addRow(new Object[]{
                    loan.getLoanId(),
                    loan.getEquipmentName(),
                    loan.getUserName(),
                    loan.getBorrowDate(),
                    loan.getReturnDate() != null ? loan.getReturnDate().toString() : "",
                    loan.isActive() ? "Active" : "Returned"
                });
            }
        } catch (SQLException e) { error("load loans", e); }
    }

    private void borrowEquipment() {
        BorrowDialog dlg = new BorrowDialog(SwingUtilities.getWindowAncestor(this));
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try {
                dao.create(dlg.getLoan());
                // mark equipment On Loan
                var eq = eqDao.getById(dlg.getLoan().getEquipmentId());
                if (eq != null) { eq.setStatus("On Loan"); eqDao.update(eq); }
                refresh();
                eqPanel.refresh();
            } catch (SQLException e) { error("create loan", e); }
        }
    }

    private void returnEquipment() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan record first."); return; }
        String status = (String) model.getValueAt(row, 5);
        if ("Returned".equals(status)) {
            JOptionPane.showMessageDialog(this, "This loan is already closed.");
            return;
        }
        int loanId = (int) model.getValueAt(row, 0);
        String input = (String) JOptionPane.showInputDialog(this,
            "Return date (YYYY-MM-DD):", "Return Equipment",
            JOptionPane.PLAIN_MESSAGE, null, null,
            LocalDate.now().toString());
        if (input == null || input.trim().isEmpty()) return;
        try {
            LocalDate.parse(input.trim()); // validate format
            if (dao.returnEquipment(loanId, Date.valueOf(input.trim()))) {
                refresh();
                eqPanel.refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Return failed.");
            }
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.");
        } catch (SQLException e) { error("return equipment", e); }
    }

    private void deleteLoan() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a loan record first."); return; }
        int loanId = (int) model.getValueAt(row, 0);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete loan record #" + loanId + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (!dao.delete(loanId))
                JOptionPane.showMessageDialog(this, "Delete failed.");
            else { refresh(); eqPanel.refresh(); }
        } catch (SQLException e) { error("delete loan", e); }
    }

    private void error(String action, SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Error trying to " + action + ":\n" + e.getMessage(),
            "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
