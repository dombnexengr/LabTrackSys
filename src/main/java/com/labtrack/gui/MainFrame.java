package com.labtrack.gui;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final EquipmentPanel equipmentPanel;
    private final LoanPanel      loanPanel;

    public MainFrame() {
        setTitle("Laboratory Equipment Tracking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 650);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);

        // Build panels — LoanPanel gets a reference to EquipmentPanel so it can
        // trigger a refresh after borrow / return changes equipment status.
        equipmentPanel = new EquipmentPanel();
        loanPanel      = new LoanPanel(equipmentPanel);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Equipment",  equipmentPanel);
        tabs.addTab("Locations",  new LocationPanel());
        tabs.addTab("Users",      new UserPanel());
        tabs.addTab("Loans",      loanPanel);
        tabs.addTab("Reports",    new ReportPanel());

        add(tabs, BorderLayout.CENTER);

        // Status bar
        JLabel status = new JLabel("  Ready — database loaded from labtrackdb.mv.db");
        status.setBorder(BorderFactory.createEtchedBorder());
        add(status, BorderLayout.SOUTH);
    }
}
