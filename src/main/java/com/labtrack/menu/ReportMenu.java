package com.labtrack.menu;

import com.labtrack.dao.ReportDAO;

import java.sql.SQLException;
import java.util.Scanner;

/** Console menu for the three analytical reports plus a bonus. */
public class ReportMenu {

    private final ReportDAO dao   = new ReportDAO();
    private final Scanner   input;

    public ReportMenu(Scanner input) { this.input = input; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- REPORTS MENU ---");
            System.out.println("1. Most borrowed equipment");
            System.out.println("2. Equipment currently on loan");
            System.out.println("3. Number of loans per user");
            System.out.println("4. Inventory summary by location (bonus)");
            System.out.println("5. Run all reports");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (input.nextLine().trim()) {
                case "1" -> run(dao::reportMostBorrowed);
                case "2" -> run(dao::reportCurrentlyOnLoan);
                case "3" -> run(dao::reportLoansPerUser);
                case "4" -> run(dao::reportInventoryByLocation);
                case "5" -> {
                    run(dao::reportMostBorrowed);
                    run(dao::reportCurrentlyOnLoan);
                    run(dao::reportLoansPerUser);
                    run(dao::reportInventoryByLocation);
                }
                case "0" -> running = false;
                default  -> System.out.println("Invalid option.");
            }
        }
    }

    @FunctionalInterface
    private interface SqlRunnable { void run() throws SQLException; }

    private void run(SqlRunnable r) {
        try { r.run(); }
        catch (SQLException e) { System.err.println("Report error: " + e.getMessage()); }
    }
}
