package com.labtrack.gui;

import com.labtrack.dao.EquipmentDAO;
import com.labtrack.dao.UserDAO;
import com.labtrack.model.Equipment;
import com.labtrack.model.Loan;
import com.labtrack.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Modal dialog for creating a new Loan (borrowing equipment). */
public class BorrowDialog extends JDialog {

    private boolean confirmed = false;
    private Loan    loan;

    private final JComboBox<String> cmbEquipment = new JComboBox<>();
    private final JComboBox<String> cmbUser      = new JComboBox<>();
    private final JTextField        txtDate      = new JTextField(12);

    private List<Equipment> equipmentList;
    private List<User>      userList;

    public BorrowDialog(Window parent) {
        super(parent, "Borrow Equipment", ModalityType.APPLICATION_MODAL);

        // Load available equipment and all users
        try {
            equipmentList = new EquipmentDAO().getAll().stream()
                .filter(e -> "Available".equals(e.getStatus()))
                .toList();
            userList = new UserDAO().getAll();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Could not load data:\n" + e.getMessage());
        }

        if (equipmentList != null)
            for (Equipment eq : equipmentList)
                cmbEquipment.addItem(eq.getName() + "  [" + eq.getCategory() + "]");

        if (userList != null)
            for (User u : userList)
                cmbUser.addItem(u.getName() + "  (" + u.getRole() + ")");

        txtDate.setText(LocalDate.now().toString());
        txtDate.setToolTipText("Format: YYYY-MM-DD");

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 16, 4, 16));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill   = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        form.add(new JLabel("Equipment *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cmbEquipment, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        form.add(new JLabel("Borrower *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(cmbUser, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        form.add(new JLabel("Borrow Date"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        form.add(txtDate, gbc);

        JLabel hint = new JLabel("Only 'Available' equipment is shown.");
        hint.setForeground(Color.GRAY);
        hint.setFont(hint.getFont().deriveFont(11f));
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        form.add(hint, gbc);

        JButton btnSave   = new JButton("Borrow");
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
        setMinimumSize(new Dimension(380, getHeight()));
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    private void save() {
        if (equipmentList == null || equipmentList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No available equipment to borrow.");
            return;
        }
        if (userList == null || userList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No users found. Add a user first.");
            return;
        }
        int eqIdx   = cmbEquipment.getSelectedIndex();
        int userIdx = cmbUser.getSelectedIndex();
        if (eqIdx < 0 || userIdx < 0) {
            JOptionPane.showMessageDialog(this, "Please select both equipment and borrower.");
            return;
        }
        Date borrowDate;
        try {
            borrowDate = Date.valueOf(LocalDate.parse(txtDate.getText().trim()));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD format.");
            return;
        }
        loan = new Loan(
            equipmentList.get(eqIdx).getEquipmentId(),
            userList.get(userIdx).getUserId(),
            borrowDate
        );
        confirmed = true;
        dispose();
    }

    public boolean isConfirmed() { return confirmed; }
    public Loan    getLoan()     { return loan; }
}
