package com.sportsequip.model;

public class User {
    private int userId;
    private String username;
    private String role;
    private String fullName;
    private String email;

    public User(int userId, String username, String role, String fullName, String email) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
    }

    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
}
