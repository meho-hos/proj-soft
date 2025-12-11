package com.example.librarymanagementsystem.domain;

/**
 * Interface representing an item that can be borrowed from the library.
 * 
 * <p>This interface provides a common contract for all library items,
 * allowing the library system to manage different types of items (books, CDs, etc.)
 * in a uniform way.
 * 
 * <p>Implementations of this interface should provide:
 * <ul>
 *   <li>A unique identifier</li>
 *   <li>A title</li>
 *   <li>Borrowing state management</li>
 *   <li>A borrowing period (due days)</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see Book
 * @see CD
 */
public interface LibraryItem {
    /**
     * Returns the title of the library item.
     * 
     * @return the title of the item
     */
    String getTitle();
    
    /**
     * Returns the unique identifier of the library item.
     * 
     * @return the unique ID of the item
     */
    String getId();
    
    /**
     * Checks if the item is currently borrowed.
     * 
     * @return true if the item is borrowed, false otherwise
     */
    boolean isBorrowed();
    
    /**
     * Marks the item as borrowed.
     * 
     * @throws IllegalStateException if the item is already borrowed
     */
    void borrow();
    
    /**
     * Marks the item as returned (not borrowed).
     */
    void returnItem();
    
    /**
     * Returns the number of days the item can be borrowed before it becomes overdue.
     * 
     * @return the number of days before the item becomes overdue
     */
    int getDueDays();
}
