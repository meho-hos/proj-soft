package com.example.librarymanagementsystem.domain;



import java.util.Objects;

/**
 * Represents a library administrator who can manage books and users.
 * 
 * <p>Administrators have credentials (username and password) that allow them
 * to perform administrative tasks such as adding books, managing loans,
 * and handling user registrations.
 * 
 * <p><strong>Security Note:</strong> In a production system, passwords should
 * never be stored in plain text. This implementation is for educational purposes only.
 * 
 * @author Library Management System
 * @version 1.0
 */
public class Admin {

    /** The administrator's username. */
    private final String username;
    
    /** The administrator's password (stored in plain text - not recommended for production). */
    private final String password; // in real life: never store plain text!

    /**
     * Constructs a new Admin with the specified username and password.
     * 
     * @param username the administrator's username, must not be null
     * @param password the administrator's password, must not be null
     * @throws NullPointerException if username or password is null
     */
    public Admin(String username, String password) {
        this.username = Objects.requireNonNull(username);
        this.password = Objects.requireNonNull(password);
    }

    /**
     * Returns the administrator's username.
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Checks if the provided password matches the administrator's password.
     * 
     * @param rawPassword the password to check
     * @return true if the password matches, false otherwise
     */
    public boolean checkPassword(String rawPassword) {
        return this.password.equals(rawPassword);
    }
}

