package com.example.librarymanagementsystem.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Represents a loan of a library item to a user.
 * 
 * <p>A loan tracks when an item was borrowed, when it's due, and when it was returned.
 * Loans can calculate fines based on overdue days using a fine calculation strategy.
 * 
 * <p>Each loan is associated with:
 * <ul>
 *   <li>A library item (book, CD, etc.)</li>
 *   <li>A borrower (library user)</li>
 *   <li>Borrow and due dates</li>
 *   <li>Return status and return date (if returned)</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see LibraryItem
 * @see LibraryUser
 * @see FineStrategy
 */
public class Loan {

    /** The library item that was borrowed. */
    private final LibraryItem item;       // بدل Book صار عام لأي نوع وسائط
    
    /** The user who borrowed the item. */
    private final LibraryUser borrower;
    
    /** The date when the item was borrowed. */
    private final LocalDate borrowDate;
    
    /** The date when the item is due to be returned. */
    private final LocalDate dueDate;

    /** Indicates whether the item has been returned. */
    private boolean returned;
    
    /** The date when the item was returned (null if not returned). */
    private LocalDate returnDate;

    /**
     * Constructs a new Loan for the specified item, borrower, and borrow date.
     * 
     * <p>The due date is automatically calculated based on the item's borrowing period.
     * 
     * @param item the library item being borrowed, must not be null
     * @param borrower the user borrowing the item, must not be null
     * @param borrowDate the date of borrowing, must not be null
     * @throws NullPointerException if any parameter is null
     */
    public Loan(LibraryItem item,
                LibraryUser borrower,
                LocalDate borrowDate) {

        this.item = Objects.requireNonNull(item, "item must not be null");
        this.borrower = Objects.requireNonNull(borrower, "borrower must not be null");
        this.borrowDate = Objects.requireNonNull(borrowDate, "borrowDate must not be null");
        this.dueDate = borrowDate.plusDays(item.getDueDays()); // يعتمد على نوع الوسيط
        this.returned = false;
    }

    /**
     * Returns the library item associated with this loan.
     * 
     * @return the library item
     */
    // Getter عام
    public LibraryItem getItem() {
        return item;
    }

    /**
     * Returns the book associated with this loan.
     * 
     * <p>This method is maintained for backward compatibility with existing code.
     * 
     * @return the book if this loan is for a book
     * @throws IllegalStateException if this loan is not for a book
     */
    // إبقاء getBook() مؤقتًا عشان الكود القديم ما ينكسر
    public Book getBook() {
        if (item instanceof Book) {
            return (Book) item;
        }
        throw new IllegalStateException("This loan is not for a Book");
    }

    /**
     * Returns the borrower of this loan.
     * 
     * @return the library user who borrowed the item
     */
    public LibraryUser getBorrower() {
        return borrower;
    }

    /**
     * Returns the date when the item was borrowed.
     * 
     * @return the borrow date
     */
    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    /**
     * Returns the date when the item is due to be returned.
     * 
     * @return the due date
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Checks if the item has been returned.
     * 
     * @return true if returned, false otherwise
     */
    public boolean isReturned() {
        return returned;
    }

    /**
     * Returns the date when the item was returned.
     * 
     * @return the return date, or null if not yet returned
     */
    public LocalDate getReturnDate() {
        return returnDate;
    }

    /**
     * Marks the loan as returned on the specified date.
     * 
     * <p>This method also updates the item's borrowed status.
     * 
     * @param returnDate the date when the item was returned, must not be null
     * @throws NullPointerException if returnDate is null
     */
    public void markReturned(LocalDate returnDate) {
        this.returnDate = Objects.requireNonNull(returnDate, "returnDate must not be null");
        this.returned = true;
        item.returnItem(); // تحديث حالة العنصر نفسه
    }

    /**
     * Checks if the loan is overdue on the specified date.
     * 
     * <p>A loan is overdue if:
     * <ul>
     *   <li>It has not been returned</li>
     *   <li>The current date is after the due date</li>
     * </ul>
     * 
     * @param today the date to check against, must not be null
     * @return true if overdue, false otherwise
     * @throws NullPointerException if today is null
     */
    public boolean isOverdue(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");
        if (returned) {
            return false;
        }
        return today.isAfter(dueDate);
    }

    /**
     * Calculates the fine amount for this loan based on overdue days.
     * 
     * <p>The fine is calculated using the provided fine strategy. If the loan
     * is not overdue, the fine is zero.
     * 
     * @param today the current date, must not be null
     * @param strategy the fine calculation strategy to use, must not be null
     * @return the calculated fine amount (0.0 if not overdue)
     * @throws NullPointerException if today or strategy is null
     */
    public double calculateFine(LocalDate today, FineStrategy strategy) {
        Objects.requireNonNull(today, "today must not be null");
        Objects.requireNonNull(strategy, "strategy must not be null");

        if (!isOverdue(today)) {
            return 0.0;
        }
        long daysOverdue = ChronoUnit.DAYS.between(dueDate, today);
        if (daysOverdue <= 0) {
            return 0.0;
        }
        return strategy.calculateFine((int) daysOverdue);
    }

    /**
     * Returns a string representation of the loan.
     * 
     * @return a string containing loan details
     */
    @Override
    public String toString() {
        return "Loan{" +
                "item=" + item.getTitle() +
                ", borrower=" + borrower.getName() +
                ", borrowDate=" + borrowDate +
                ", dueDate=" + dueDate +
                ", returned=" + returned +
                '}';
    }
    
    /**
     * Calculates the number of days the loan is overdue.
     * 
     * @param today the current date, must not be null
     * @return the number of overdue days (0 if not overdue)
     * @throws NullPointerException if today is null
     */
    public int getOverdueDays(LocalDate today) {
        Objects.requireNonNull(today, "today must not be null");

        if (!isOverdue(today)) {
            return 0;
        }

        return (int) ChronoUnit.DAYS.between(dueDate, today);
    }

}
