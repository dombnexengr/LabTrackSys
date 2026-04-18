package com.labtrack.menu;

import com.labtrack.dao.EquipmentDAO;
import com.labtrack.dao.LocationDAO;
import com.labtrack.model.Equipment;
import com.labtrack.model.Location;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console menu for Equipment CRUD. */
public class EquipmentMenu {

    private final EquipmentDAO dao    = new EquipmentDAO();
    private final LocationDAO  locDao = new LocationDAO();
    private final Scanner      input;

    public EquipmentMenu(Scanner input) { this.input = input; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- EQUIPMENT MENU ---");
            System.out.println("1. List all equipment");
            System.out.println("2. View equipment by ID");
            System.out.println("3. Add new equipment");
            System.out.println("4. Update equipment");
            System.out.println("5. Delete equipment");
            System.out.println("0. Back");
            System.out.print("Choice: ");

            switch (input.nextLine().trim()) {
                case "1" -> listAll();
                case "2" -> viewById();
                case "3" -> addNew();
                case "4" -> update();
                case "5" -> delete();
                case "0" -> running = false;
                default  -> System.out.println("Invalid option.");
            }
        }
    }

    // ------------------------------------------------------------------

    private void listAll() {
        try {
            List<Equipment> list = dao.getAll();
            if (list.isEmpty()) { System.out.println("No equipment found."); return; }
            System.out.printf("%n%-5s %-30s %-15s %-22s %s%n",
                    "ID", "Name", "Category", "Status", "Location");
            System.out.println("-".repeat(85));
            list.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void viewById() {
        System.out.print("Enter equipment ID: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Equipment eq = dao.getById(id);
            if (eq == null) System.out.println("Equipment not found.");
            else            System.out.println(eq);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void addNew() {
        try {
            System.out.print("Name: ");
            String name = input.nextLine().trim();
            if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }

            System.out.print("Category: ");
            String category = input.nextLine().trim();
            if (category.isEmpty()) { System.out.println("Category cannot be empty."); return; }

            String status = promptStatus();
            if (status == null) return;

            int locId = promptLocation();
            if (locId < 0) return;

            Equipment eq = new Equipment(name, category, status, locId);
            if (dao.create(eq))
                System.out.println("Equipment added with ID " + eq.getEquipmentId());
            else
                System.out.println("Insert failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void update() {
        System.out.print("Enter equipment ID to update: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Equipment eq = dao.getById(id);
            if (eq == null) { System.out.println("Equipment not found."); return; }

            System.out.print("Name [" + eq.getName() + "]: ");
            String name = input.nextLine().trim();
            if (!name.isEmpty()) eq.setName(name);

            System.out.print("Category [" + eq.getCategory() + "]: ");
            String cat = input.nextLine().trim();
            if (!cat.isEmpty()) eq.setCategory(cat);

            System.out.println("Status options: Available | On Loan | Under Maintenance");
            System.out.print("Status [" + eq.getStatus() + "]: ");
            String status = input.nextLine().trim();
            if (!status.isEmpty()) {
                if (!EquipmentDAO.isValidStatus(status)) {
                    System.out.println("Invalid status.");
                    return;
                }
                eq.setStatus(status);
            }

            System.out.print("Location ID [" + eq.getLocationId() + "]: ");
            String locStr = input.nextLine().trim();
            if (!locStr.isEmpty()) {
                int locId = parseInt(locStr);
                if (locId < 0) return;
                eq.setLocationId(locId);
            }

            if (dao.update(eq)) System.out.println("Equipment updated.");
            else                System.out.println("Update failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void delete() {
        System.out.print("Enter equipment ID to delete: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        System.out.print("Confirm delete (y/n): ");
        if (!"y".equalsIgnoreCase(input.nextLine().trim())) return;
        try {
            if (dao.delete(id)) System.out.println("Equipment deleted.");
            else                System.out.println("Delete failed (not found or has loan records).");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    private String promptStatus() {
        System.out.println("Status: 1=Available  2=On Loan  3=Under Maintenance");
        System.out.print("Choice: ");
        return switch (input.nextLine().trim()) {
            case "1" -> "Available";
            case "2" -> "On Loan";
            case "3" -> "Under Maintenance";
            default  -> { System.out.println("Invalid status."); yield null; }
        };
    }

    private int promptLocation() throws SQLException {
        List<Location> locs = locDao.getAll();
        if (locs.isEmpty()) { System.out.println("No locations found. Add a location first."); return -1; }
        System.out.println("Available locations:");
        locs.forEach(System.out::println);
        System.out.print("Location ID: ");
        return parseInt(input.nextLine());
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid number."); return -1; }
    }
}
