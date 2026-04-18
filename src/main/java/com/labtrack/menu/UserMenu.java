package com.labtrack.menu;

import com.labtrack.dao.UserDAO;
import com.labtrack.model.User;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console menu for User CRUD. */
public class UserMenu {

    private final UserDAO dao   = new UserDAO();
    private final Scanner input;

    public UserMenu(Scanner input) { this.input = input; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- USERS MENU ---");
            System.out.println("1. List all users");
            System.out.println("2. View user by ID");
            System.out.println("3. Add new user");
            System.out.println("4. Update user");
            System.out.println("5. Delete user");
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
            List<User> users = dao.getAll();
            if (users.isEmpty()) { System.out.println("No users found."); return; }
            System.out.printf("%n%-5s %-28s %s%n", "ID", "Name", "Role");
            System.out.println("-".repeat(50));
            users.forEach(System.out::println);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void viewById() {
        System.out.print("Enter user ID: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            User user = dao.getById(id);
            if (user == null) System.out.println("User not found.");
            else              System.out.println(user);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void addNew() {
        System.out.print("Name: ");
        String name = input.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }

        String role = promptRole();
        if (role == null) return;

        try {
            User user = new User(name, role);
            if (dao.create(user))
                System.out.println("User added with ID " + user.getUserId());
            else
                System.out.println("Insert failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void update() {
        System.out.print("Enter user ID to update: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        try {
            User user = dao.getById(id);
            if (user == null) { System.out.println("User not found."); return; }

            System.out.print("Name [" + user.getName() + "]: ");
            String name = input.nextLine().trim();
            if (!name.isEmpty()) user.setName(name);

            System.out.println("Role options: Student | Researcher | Faculty | Staff");
            System.out.print("Role [" + user.getRole() + "]: ");
            String role = input.nextLine().trim();
            if (!role.isEmpty()) {
                if (!UserDAO.isValidRole(role)) { System.out.println("Invalid role."); return; }
                user.setRole(role);
            }

            if (dao.update(user)) System.out.println("User updated.");
            else                  System.out.println("Update failed.");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    private void delete() {
        System.out.print("Enter user ID to delete: ");
        int id = parseInt(input.nextLine());
        if (id < 0) return;
        System.out.print("Confirm delete (y/n): ");
        if (!"y".equalsIgnoreCase(input.nextLine().trim())) return;
        try {
            if (dao.delete(id)) System.out.println("User deleted.");
            else                System.out.println("Delete failed (not found or has loan records).");
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------

    private String promptRole() {
        System.out.println("Role: 1=Student  2=Researcher  3=Faculty  4=Staff");
        System.out.print("Choice: ");
        return switch (input.nextLine().trim()) {
            case "1" -> "Student";
            case "2" -> "Researcher";
            case "3" -> "Faculty";
            case "4" -> "Staff";
            default  -> { System.out.println("Invalid role."); yield null; }
        };
    }

    private int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (NumberFormatException e) { System.out.println("Invalid number."); return -1; }
    }
}
