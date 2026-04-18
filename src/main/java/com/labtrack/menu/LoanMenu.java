package com.labtrack.menu;

import com.labtrack.dao.EquipmentDAO;
import com.labtrack.dao.LoanDAO;
import com.labtrack.dao.UserDAO;
import com.labtrack.model.Equipment;
import com.labtrack.model.Loan;
import com.labtrack.model.User;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Console menu for Loan CRUD plus the Return Equipment action. */
public class LoanMenu {

    private final LoanDAO      dao   = new LoanDAO();
    private final EquipmentDAO eqDao = new EquipmentDAO();
    private final UserDAO      uDao  = new UserDAO();
    private final Scanner      input;

    public LoanMenu(Scanner input) { this.input = input; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- LOANS MENU ---");
            System.out.println("1. List all loans");
            System.out.println("2. View loan by ID");
            System.out.println("3. Borrow equipment (new loan)");
            System.out.println("4. Return equipment");
            System.out.println("5. Update loan record");
            System.out.println("6. Delete loan record");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (input.nextLine().trim()) {
                case "1" -> listAll();
                case "2" -> viewById();
                case "3" -> borrow();
                case "4" -> returnEquipment();
                case "5" -> update();
                case "6" -> delete();
                case "0" -> running = false;
                default  -> System.out.println("Invalid option.");
            }
        }
    }

    // ------------------------------------------------------------------

    private void listAll() {
        try {
            List<Loan> loans = dao.getAll();
            if (loans.isEmpty()) { System.out.println("No loan records found."); return; }
            System.out.println();
            loans.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void viewById() {
        System.out.print("Enter loan ID: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Loan loan = dao.getById(id);
            if (loan == null) System.out.println("Loan not found.");
            else              System.out.println(loan);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void borrow() {
        try {
            // Show available equipment
            List<Equipment> available = eqDao.getAll().stream()
                    .filter(e -> "Available".equals(e.getStatus()))
                    .toList();
            if (available.isEmpty()) {
                System.out.println("No equipment is currently available for loan.");
                return;
            }
            System.out.println("\nAvailable equipment:");
            available.forEach(System.out::println);
            System.out.print("Equipment ID: ");
            int eqId = parseInt(input.nextLine());
            if (eqId < 0) return;

            Equipment eq = eqDao.getById(eqId);
            if (eq == null || !"Available".equals(eq.getStatus())) {
                System.out.println("Equipment not available.");
                return;
            }

            // Show users
            List<User> users = uDao.getAll();
            if (users.isEmpty()) { System.out.println("No users found."); return; }
            System.out.println("\nUsers:");
            users.forEach(System.out::println);
            System.out.print("User ID: ");
            int userId = parseInt(input.nextLine());
            if (userId < 0) return;
            if (uDao.getById(userId) == null) { System.out.println("User not found."); return; }

            System.out.print("Borrow date (YYYY-MM-DD) [today]: ");
            String dateStr = input.nextLine().trim();
            Date borrowDate = dateStr.isEmpty()
                    ? Date.valueOf(LocalDate.now())
                    : parseDate(dateStr);
            if (borrowDate == null) return;

            Loan loan = new Loan(eqId, userId, borrowDate);
            if (dao.create(loan)) {
                // Mark equipment as On Loan
                eq.setStatus("On Loan");
                eqDao.update(eq);
                System.out.println("Loan created with ID " + loan.getLoanId());
            } else {
                System.out.println("Could not create loan.");
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void returnEquipment() {
        System.out.print("Enter loan ID to return: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Loan loan = dao.getById(id);
            if (loan == null)  { System.out.println("Loan not found."); return; }
            if (!loan.isActive()) {
                System.out.println("This loan is already closed (return date: " + loan.getReturnDate() + ").");
                return;
            }
            System.out.print("Return date (YYYY-MM-DD) [today]: ");
            String dateStr = input.nextLine().trim();
            Date returnDate = dateStr.isEmpty()
                    ? Date.valueOf(LocalDate.now())
                    : parseDate(dateStr);
            if (returnDate == null) return;

            if (dao.returnEquipment(id, returnDate))
                System.out.println("Equipment returned. Loan " + id + " closed.");
            else
                System.out.println("Return failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void update() {
        System.out.print("Enter loan ID to update: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Loan loan = dao.getById(id);
            if (loan == null) { System.out.println("Loan not found."); return; }

            System.out.print("Equipment ID [" + loan.getEquipmentId() + "]: ");
            String eqStr = input.nextLine().trim();
            if (!eqStr.isEmpty()) loan.setEquipmentId(parseInt(eqStr));

            System.out.print("User ID [" + loan.getUserId() + "]: ");
            String uStr = input.nextLine().trim();
            if (!uStr.isEmpty()) loan.setUserId(parseInt(uStr));

            System.out.print("Borrow date [" + loan.getBorrowDate() + "]: ");
            String bdStr = input.nextLine().trim();
            if (!bdStr.isEmpty()) {
                Date bd = parseDate(bdStr);
                if (bd == null) return;
                loan.setBorrowDate(bd);
            }

            System.out.print("Return date [" + (loan.getReturnDate() != null ? loan.getReturnDate() : "none") + "] (blank=clear): ");
            String rdStr = input.nextLine().trim();
            if (!rdStr.isEmpty()) {
                Date rd = parseDate(rdStr);
                if (rd == null) return;
                loan.setReturnDate(rd);
            } else {
                // blank clears the return date
                loan.setReturnDate(null);
            }

            if (dao.update(loan)) System.out.println("Loan updated.");
            else                  System.out.println("Update failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void delete() {
        System.out.print("Enter loan ID to delete: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        System.out.print("Confirm delete (y/n): ");
        if (!"y".equalsIgnoreCase(input.nextLine().trim())) return;
        try {
            if (dao.delete(id)) System.out.println("Loan record deleted.");
            else                System.out.println("Delete failed (ID not found).");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid number."); return -1; }
    }

    private Date parseDate(String s) {
        try { return Date.valueOf(LocalDate.parse(s.trim())); }
        catch (DateTimeParseException e) {
            System.out.println("Invalid date format. Use YYYY-MM-DD.");
            return null;
        }
    }
}
