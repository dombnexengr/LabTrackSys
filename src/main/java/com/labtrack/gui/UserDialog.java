package com.labtrack.gui;

import com.labtrack.model.User;

import javax.swing.*;
import java.awt.*;

/** Modal dialog for adding or editing a User record. */
public class UserDialog extends JDialog {

    private boolean confirmed = false;
    private User    user;

    private final JTextField        txtName = new JTextField(22);
    private final JComboBox<String> cmbRole = new JComboBox<>(
        new String[]{"Student", "Researcher", "Faculty", "Staff"});

    public UserDialog(Window parent, User existing) {
        super(parent,
              existing == null ? "Add User" : "Edit User",
              ModalityType.APPLICATION_MODAL);
        this.user = existing;

        if (existing != null) {
            txtName.setText(existing.getName());
            cmbRole.setSelectedItem(existing.getRole());
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; form.add(new JLabel("Name *"), gbc);
        gbc.gridx = 1;               gbc.weightx = 1; form.add(txtName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(new JLabel("Role"),   gbc);
        gbc.gridx = 1;               gbc.weightx = 1; form.add(cmbRole, gbc);

        JButton btnSave   = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        JPanel  btnBar    = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        btnBar.add(btnSave);
        btnBar.add(btnCancel);

        btnSave.addActionListener(e -> {
            String name = txtName.getText().trim();
            if (name.isEmpty()) { JOptionPane.showMessageDialog(this, "Name is required."); return; }
            if (user == null)
                user = new User(name, (String) cmbRole.getSelectedItem());
            else {
                user.setName(name);
                user.setRole((String) cmbRole.getSelectedItem());
            }
            confirmed = true;
            dispose();
        });
        btnCancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnSave);

        setLayout(new BorderLayout());
        add(form,   BorderLayout.CENTER);
        add(btnBar, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public boolean isConfirmed() { return confirmed; }
    public User    getUser()     { return user; }
}
