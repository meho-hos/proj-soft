package com.example.librarymanagementsystem.domain;

/**
 * Fine calculation strategy for CDs.
 * 
 * <p>This strategy calculates fines for overdue CDs at a rate of 20.0 NIS per day.
 * For example, a CD that is 3 days overdue will have a fine of 60.0 NIS.
 * 
 * <p>This implementation is part of Sprint 2 requirements. CDs have a higher
 * fine rate than books to reflect their shorter borrowing period.
 * 
 * @author Library Management System
 * @version 1.0
 * @see FineStrategy
 * @see BookFineStrategy
 */
public class CDFineStrategy implements FineStrategy {
    /**
     * Calculates the fine for an overdue CD.
     * 
     * <p>The fine is calculated as: overdueDays × 20.0 NIS
     * 
     * @param overdueDays the number of days the CD is overdue
     * @return the calculated fine amount (overdueDays × 20.0)
     */
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 20.0; // ✅ فرق بسيط للـ CD
    }
}
