package com.example.librarymanagementsystem.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a user of the library system.
 * 
 * <p>Library users can borrow books and CDs, accumulate fines for overdue items,
 * and manage their loans. Each user has a name, email address, and maintains
 * a list of their current and past loans.
 * 
 * <p>Users are subject to borrowing rules:
 * <ul>
 *   <li>Cannot borrow if they have unpaid fines</li>
 *   <li>Cannot borrow if they have overdue items</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 */
public class LibraryUser {

    /** The display name or username of the user. */
    private final String name;   // display name or username
    
    /** The email address of the user. */
    private final String email;  // real email address
    
    /** The total amount of unpaid fines for the user. */
    private double fineBalance;  // total unpaid fines
    
    /** The list of loans (current and past) associated with this user. */
    private final List<Loan> loans = new ArrayList<>(); // قائمة القروض الحالية

    /**
     * Constructs a new LibraryUser with the specified name and email.
     * 
     * @param name the user's name, must not be null
     * @param email the user's email address, must not be null
     * @throws NullPointerException if name or email is null
     */
    // Constructor
    public LibraryUser(String name, String email) {
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.email = Objects.requireNonNull(email, "email must not be null");
        this.fineBalance = 0.0;
    }

    /**
     * Constructs a new LibraryUser with the specified name.
     * The email address is automatically generated from the name.
     * 
     * @param name the user's name, must not be null
     */
    public LibraryUser(String name) {
        this(name, name.toLowerCase().replace(" ", ".") + "@example.com");
    }

    // ===================== Getters =====================
    
    /**
     * Returns the user's name.
     * 
     * @return the user's name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the user's email address.
     * 
     * @return the user's email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Returns the user's current fine balance.
     * 
     * @return the fine balance (always non-negative)
     */
    public double getFineBalance() {
        return fineBalance;
    }

    /**
     * Returns the list of loans associated with this user.
     * 
     * @return a list of loans (both active and returned)
     */
    public List<Loan> getLoans() {
        return loans;
    }

    // ===================== Loan Management =====================
    
    /**
     * Adds a loan to the user's loan history.
     * 
     * @param loan the loan to add, must not be null
     */
    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    /**
     * Removes a loan from the user's loan history.
     * 
     * @param loan the loan to remove
     */
    public void removeLoan(Loan loan) {
        loans.remove(loan);
    }

    /**
     * Checks if the user has any active (unreturned) loans.
     * 
     * @return true if the user has active loans, false otherwise
     */
    public boolean hasActiveLoans() {
        for (Loan loan : loans) {
            if (!loan.isReturned()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the user has any overdue items on the specified date.
     * 
     * @param today the date to check against
     * @return true if the user has overdue items, false otherwise
     */
    public boolean hasOverdueBooks(LocalDate today) {
        for (Loan loan : loans) {
            if (!loan.isReturned() && loan.isOverdue(today)) {
                return true;
            }
        }
        return false;
    }

    // ===================== Fine Management =====================
    
    /**
     * Sets the fine balance for the user.
     * The balance is automatically clamped to zero (cannot be negative).
     * 
     * @param fineBalance the new fine balance
     */
    public void setFineBalance(double fineBalance) {
        this.fineBalance = Math.max(0.0, fineBalance);
    }

    /**
     * Adds an amount to the user's fine balance.
     * 
     * @param amount the amount to add, must be non-negative
     * @throws IllegalArgumentException if amount is negative
     */
    public void addFine(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Fine amount cannot be negative");
        }
        this.fineBalance += amount;
    }

    /**
     * Processes a fine payment, reducing the user's fine balance.
     * The balance cannot go below zero.
     * 
     * @param amount the payment amount, must be positive
     * @throws IllegalArgumentException if amount is zero or negative
     */
    public void payFine(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
        this.fineBalance -= amount;
        if (this.fineBalance < 0) {
            this.fineBalance = 0.0;
        }
    }

    // ===================== Borrowing Rules =====================
    
    /**
     * Checks if the user can borrow items on the specified date.
     * 
     * <p>A user can borrow if:
     * <ul>
     *   <li>They have no unpaid fines (fine balance is zero or negative)</li>
     *   <li>They have no overdue items on the specified date</li>
     * </ul>
     * 
     * @param today the date to check borrowing eligibility
     * @return true if the user can borrow, false otherwise
     */
    public boolean canBorrow(LocalDate today) {
        return fineBalance <= 0.0 && !hasOverdueBooks(today);
    }

    /**
     * Checks if the user can borrow items today.
     * 
     * <p>This is a convenience method that calls {@link #canBorrow(LocalDate)}
     * with the current date.
     * 
     * @return true if the user can borrow today, false otherwise
     */
    public boolean canBorrow() {
        return canBorrow(LocalDate.now());
    }

    @Override
    public String toString() {
        return "LibraryUser{" +
                "name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", fineBalance=" + fineBalance +
                ", loans=" + loans +
                '}';
    }
}
