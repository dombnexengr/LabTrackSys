package com.labtrack.gui;

import com.labtrack.dao.UserDAO;
import com.labtrack.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class UserPanel extends JPanel {

    private final UserDAO           dao   = new UserDAO();
    private final DefaultTableModel model;
    private final JTable            table;

    private static final String[] COLS  = {"ID", "Name", "Role"};
    private static final String[] ROLES = {"Student", "Researcher", "Faculty", "Staff"};

    public UserPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Users");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnAdd    = new JButton("Add");
        JButton btnEdit   = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh= new JButton("Refresh");

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        bar.add(btnAdd); bar.add(btnEdit); bar.add(btnDelete); bar.add(btnRefresh);
        add(bar, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addUser());
        btnEdit.addActionListener(e -> editUser());
        btnDelete.addActionListener(e -> deleteUser());
        btnRefresh.addActionListener(e -> refresh());

        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (User u : dao.getAll())
                model.addRow(new Object[]{u.getUserId(), u.getName(), u.getRole()});
        } catch (SQLException e) { error("load users", e); }
    }

    private void addUser() {
        UserDialog dlg = new UserDialog(SwingUtilities.getWindowAncestor(this), null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try { dao.create(dlg.getUser()); refresh(); }
            catch (SQLException e) { error("add user", e); }
        }
    }

    private void editUser() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int id = (int) model.getValueAt(row, 0);
        try {
            User u = dao.getById(id);
            UserDialog dlg = new UserDialog(SwingUtilities.getWindowAncestor(this), u);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) { dao.update(dlg.getUser()); refresh(); }
        } catch (SQLException e) { error("edit user", e); }
    }

    private void deleteUser() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int    id   = (int)    model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete user: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (!dao.delete(id))
                JOptionPane.showMessageDialog(this, "Delete failed — user may still have loan records.");
            else refresh();
        } catch (SQLException e) { error("delete user", e); }
    }

    private void error(String action, SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Error trying to " + action + ":\n" + e.getMessage(),
            "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
