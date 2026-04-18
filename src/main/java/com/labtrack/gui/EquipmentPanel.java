package com.labtrack.gui;

import com.labtrack.dao.EquipmentDAO;
import com.labtrack.model.Equipment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class EquipmentPanel extends JPanel {

    private final EquipmentDAO      dao   = new EquipmentDAO();
    private final DefaultTableModel model;
    private final JTable            table;

    private static final String[] COLS =
        {"ID", "Name", "Category", "Status", "Location"};

    public EquipmentPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Equipment");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnAdd    = new JButton("Add");
        JButton btnEdit   = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh= new JButton("Refresh");

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        bar.add(btnAdd); bar.add(btnEdit); bar.add(btnDelete); bar.add(btnRefresh);
        add(bar, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addEquipment());
        btnEdit.addActionListener(e -> editEquipment());
        btnDelete.addActionListener(e -> deleteEquipment());
        btnRefresh.addActionListener(e -> refresh());

        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Equipment eq : dao.getAll())
                model.addRow(new Object[]{
                    eq.getEquipmentId(), eq.getName(),
                    eq.getCategory(), eq.getStatus(), eq.getLabName()
                });
        } catch (SQLException e) { error("load equipment", e); }
    }

    private void addEquipment() {
        EquipmentDialog dlg = new EquipmentDialog(
            SwingUtilities.getWindowAncestor(this), null);
        dlg.setVisible(true);
        if (dlg.isConfirmed()) {
            try { dao.create(dlg.getEquipment()); refresh(); }
            catch (SQLException e) { error("add equipment", e); }
        }
    }

    private void editEquipment() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an item first."); return; }
        int id = (int) model.getValueAt(row, 0);
        try {
            Equipment eq = dao.getById(id);
            EquipmentDialog dlg = new EquipmentDialog(
                SwingUtilities.getWindowAncestor(this), eq);
            dlg.setVisible(true);
            if (dlg.isConfirmed()) { dao.update(dlg.getEquipment()); refresh(); }
        } catch (SQLException e) { error("edit equipment", e); }
    }

    private void deleteEquipment() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an item first."); return; }
        int    id   = (int)    model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete equipment: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (!dao.delete(id))
                JOptionPane.showMessageDialog(this,
                    "Delete failed — item may still have loan records.");
            else refresh();
        } catch (SQLException e) { error("delete equipment", e); }
    }

    private void error(String action, SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Error trying to " + action + ":\n" + e.getMessage(),
            "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
