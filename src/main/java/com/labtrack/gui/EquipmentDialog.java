package com.labtrack.gui;

import com.labtrack.dao.LocationDAO;
import com.labtrack.model.Equipment;
import com.labtrack.model.Location;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/** Modal dialog for adding or editing an Equipment record. */
public class EquipmentDialog extends JDialog {

    private boolean   confirmed = false;
    private Equipment equipment;

    private final JTextField      txtName     = new JTextField(22);
    private final JTextField      txtCategory = new JTextField(22);
    private final JComboBox<String> cmbStatus = new JComboBox<>(
        new String[]{"Available", "On Loan", "Under Maintenance"});
    private final JComboBox<String> cmbLocation = new JComboBox<>();
    private List<Location> locations;

    public EquipmentDialog(Window parent, Equipment existing) {
        super(parent,
              existing == null ? "Add Equipment" : "Edit Equipment",
              ModalityType.APPLICATION_MODAL);
        this.equipment = existing;

        // Load locations into combo
        try {
            locations = new LocationDAO().getAll();
            for (Location loc : locations)
                cmbLocation.addItem(loc.getLabName());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Could not load locations:\n" + e.getMessage());
        }

        // Pre-fill when editing
        if (existing != null) {
            txtName.setText(existing.getName());
            txtCategory.setText(existing.getCategory());
            cmbStatus.setSelectedItem(existing.getStatus());
            if (locations != null) {
                for (int i = 0; i < locations.size(); i++) {
                    if (locations.get(i).getLocationId() == existing.getLocationId()) {
                        cmbLocation.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }

        // Form layout
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(5, 5, 5, 5);
        gbc.anchor  = GridBagConstraints.WEST;
        gbc.fill    = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Name *",     txtName);
        addRow(form, gbc, 1, "Category *", txtCategory);
        addRow(form, gbc, 2, "Status",     cmbStatus);
        addRow(form, gbc, 3, "Location *", cmbLocation);

        // Buttons
        JButton btnSave   = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        JPanel  btnBar    = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        btnBar.add(btnSave);
        btnBar.add(btnCancel);

        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSave);

        setLayout(new BorderLayout());
        add(form,   BorderLayout.CENTER);
        add(btnBar, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void save() {
        String name     = txtName.getText().trim();
        String category = txtCategory.getText().trim();
        if (name.isEmpty())     { JOptionPane.showMessageDialog(this, "Name is required.");     return; }
        if (category.isEmpty()) { JOptionPane.showMessageDialog(this, "Category is required."); return; }
        if (cmbLocation.getSelectedIndex() < 0 || locations == null || locations.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please add a location first, then try again.");
            return;
        }

        String status = (String) cmbStatus.getSelectedItem();
        int    locId  = locations.get(cmbLocation.getSelectedIndex()).getLocationId();

        if (equipment == null) {
            equipment = new Equipment(name, category, status, locId);
        } else {
            equipment.setName(name);
            equipment.setCategory(category);
            equipment.setStatus(status);
            equipment.setLocationId(locId);
        }
        confirmed = true;
        dispose();
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row,
                        String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        p.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(field, gbc);
    }

    public boolean   isConfirmed() { return confirmed; }
    public Equipment getEquipment(){ return equipment;  }
}
