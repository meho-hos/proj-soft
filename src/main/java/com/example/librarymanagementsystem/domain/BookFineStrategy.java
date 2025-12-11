package com.example.librarymanagementsystem.domain;

/**
 * Fine calculation strategy for books.
 * 
 * <p>This strategy calculates fines for overdue books at a rate of 10.0 NIS per day.
 * For example, a book that is 3 days overdue will have a fine of 30.0 NIS.
 * 
 * <p>This implementation is part of Sprint 2 requirements.
 * 
 * @author Library Management System
 * @version 1.0
 * @see FineStrategy
 */
public class BookFineStrategy implements FineStrategy {
    /**
     * Calculates the fine for an overdue book.
     * 
     * <p>The fine is calculated as: overdueDays × 10.0 NIS
     * 
     * @param overdueDays the number of days the book is overdue
     * @return the calculated fine amount (overdueDays × 10.0)
     */
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 10.0; // ✅ نفس القيمة القديمة
    }
}
