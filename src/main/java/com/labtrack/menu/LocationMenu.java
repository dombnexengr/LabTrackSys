package com.labtrack.menu;

import com.labtrack.dao.LocationDAO;
import com.labtrack.model.Location;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console menu for Location CRUD. */
public class LocationMenu {

    private final LocationDAO dao    = new LocationDAO();
    private final Scanner     input;

    public LocationMenu(Scanner input) { this.input = input; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- LOCATIONS MENU ---");
            System.out.println("1. List all locations");
            System.out.println("2. View location by ID");
            System.out.println("3. Add new location");
            System.out.println("4. Update location");
            System.out.println("5. Delete location");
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
            List<Location> locs = dao.getAll();
            if (locs.isEmpty()) { System.out.println("No locations found."); return; }
            System.out.printf("%n%-5s %s%n", "ID", "Lab Name");
            System.out.println("-".repeat(35));
            locs.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void viewById() {
        System.out.print("Enter location ID: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Location loc = dao.getById(id);
            if (loc == null) System.out.println("Location not found.");
            else             System.out.println(loc);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void addNew() {
        System.out.print("Lab name: ");
        String name = input.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }
        try {
            Location loc = new Location(name);
            if (dao.create(loc))
                System.out.println("Location added with ID " + loc.getLocationId());
            else
                System.out.println("Insert failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void update() {
        System.out.print("Enter location ID to update: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            Location loc = dao.getById(id);
            if (loc == null) { System.out.println("Location not found."); return; }
            System.out.print("New lab name [" + loc.getLabName() + "]: ");
            String name = input.nextLine().trim();
            if (!name.isEmpty()) loc.setLabName(name);
            if (dao.update(loc)) System.out.println("Location updated.");
            else                 System.out.println("Update failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void delete() {
        System.out.print("Enter location ID to delete: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        System.out.print("Confirm delete (y/n): ");
        if (!"y".equalsIgnoreCase(input.nextLine().trim())) return;
        try {
            if (dao.delete(id)) System.out.println("Location deleted.");
            else                System.out.println("Delete failed (ID not found or has equipment).");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid number."); return -1; }
    }
}
