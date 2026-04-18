package com.labtrack.gui;

import com.labtrack.dao.LocationDAO;
import com.labtrack.model.Location;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class LocationPanel extends JPanel {

    private final LocationDAO        dao   = new LocationDAO();
    private final DefaultTableModel  model;
    private final JTable             table;

    private static final String[] COLS = {"ID", "Lab Name"};

    public LocationPanel() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Locations");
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

        btnAdd.addActionListener(e -> addLocation());
        btnEdit.addActionListener(e -> editLocation());
        btnDelete.addActionListener(e -> deleteLocation());
        btnRefresh.addActionListener(e -> refresh());

        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        try {
            for (Location loc : dao.getAll())
                model.addRow(new Object[]{loc.getLocationId(), loc.getLabName()});
        } catch (SQLException e) {
            error("load locations", e);
        }
    }

    private void addLocation() {
        String name = JOptionPane.showInputDialog(this, "Lab name:", "Add Location", JOptionPane.PLAIN_MESSAGE);
        if (name == null || name.trim().isEmpty()) return;
        try {
            dao.create(new Location(name.trim()));
            refresh();
        } catch (SQLException e) { error("add location", e); }
    }

    private void editLocation() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a location first."); return; }
        int    id      = (int)    model.getValueAt(row, 0);
        String current = (String) model.getValueAt(row, 1);
        String name = (String) JOptionPane.showInputDialog(
            this, "Lab name:", "Edit Location",
            JOptionPane.PLAIN_MESSAGE, null, null, current);
        if (name == null || name.trim().isEmpty()) return;
        try {
            dao.update(new Location(id, name.trim()));
            refresh();
        } catch (SQLException e) { error("update location", e); }
    }

    private void deleteLocation() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a location first."); return; }
        int    id   = (int)    model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        int ok = JOptionPane.showConfirmDialog(this,
            "Delete location: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            if (!dao.delete(id))
                JOptionPane.showMessageDialog(this, "Delete failed — location may still have equipment assigned.");
            else refresh();
        } catch (SQLException e) { error("delete location", e); }
    }

    private void error(String action, SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Error trying to " + action + ":\n" + e.getMessage(),
            "Database Error", JOptionPane.ERROR_MESSAGE);
    }
}
