package com.example.librarymanagementsystem.domain;

/**
 * Strategy interface for calculating fines based on overdue days.
 * 
 * <p>This interface allows different fine calculation strategies to be implemented
 * for different types of library items. For example, books and CDs may have
 * different fine rates.
 * 
 * <p>Implementations of this interface should calculate fines based on the number
 * of days an item is overdue.
 * 
 * @author Library Management System
 * @version 1.0
 * @see BookFineStrategy
 * @see CDFineStrategy
 */
public interface FineStrategy {
    /**
     * Calculates the fine amount based on the number of overdue days.
     * 
     * @param overdueDays the number of days the item is overdue
     * @return the calculated fine amount
     */
    double calculateFine(int overdueDays);
}
