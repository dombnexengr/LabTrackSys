package com.labtrack.model;

public class User {

    private int    userId;
    private String name;
    private String role;   // Student | Researcher | Faculty | Staff

    public User() {}

    public User(int userId, String name, String role) {
        this.userId = userId;
        this.name   = name;
        this.role   = role;
    }

    // Constructor without ID (for INSERT)
    public User(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public int    getUserId() { return userId; }
    public String getName()   { return name; }
    public String getRole()   { return role; }

    public void setUserId(int userId)   { this.userId = userId; }
    public void setName(String name)    { this.name   = name; }
    public void setRole(String role)    { this.role   = role; }

    @Override
    public String toString() {
        return String.format("[%d] %-25s | %s", userId, name, role);
    }
}
