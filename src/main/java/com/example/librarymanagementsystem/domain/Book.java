package com.example.librarymanagementsystem.domain;

import java.util.Objects;

/**
 * Represents a book in the library.
 * 
 * <p>Books are library items that can be borrowed by users for a period of 28 days.
 * Each book has a title, author, and ISBN (International Standard Book Number).
 * 
 * <p>This class implements the {@link LibraryItem} interface, allowing it to be
 * managed alongside other library items such as CDs.
 * 
 * @author Library Management System
 * @version 1.0
 * @see LibraryItem
 */
public class Book implements LibraryItem {   // ✅ صار يطبق الواجهة الجديدة

    /** The title of the book. */
    private final String title;
    
    /** The author of the book. */
    private final String author;
    
    /** The ISBN (International Standard Book Number) of the book. */
    private final String isbn;
    
    /** Indicates whether the book is currently borrowed. */
    private boolean borrowed; // ✅ حالة الاستعارة

    /**
     * Constructs a new Book with the specified title, author, and ISBN.
     * 
     * @param title the title of the book, must not be null
     * @param author the author of the book, must not be null
     * @param isbn the ISBN of the book, must not be null
     * @throws NullPointerException if any parameter is null
     */
    public Book(String title, String author, String isbn) {
        this.title = Objects.requireNonNull(title);
        this.author = Objects.requireNonNull(author);
        this.isbn = Objects.requireNonNull(isbn);
        this.borrowed = false;
    }

    /**
     * Returns the title of the book.
     * 
     * @return the book title
     */
    @Override
    public String getTitle() {
        return title;
    }

    /**
     * Returns the author of the book.
     * 
     * @return the book author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Returns the ISBN of the book.
     * 
     * <p>This method is maintained for backward compatibility with existing code.
     * 
     * @return the book ISBN
     */
    // ✅ يظل موجود حتى الكود القديم اللي يستعمله ما ينكسر
    public String getIsbn() {
        return isbn;
    }

    /**
     * Returns the unique identifier of the book (which is the ISBN).
     * 
     * <p>This method is part of the {@link LibraryItem} interface implementation.
     * 
     * @return the book ISBN as its ID
     */
    // ✅ للواجهة الجديدة
    @Override
    public String getId() {
        return isbn;
    }

    /**
     * Checks if the book is currently borrowed.
     * 
     * @return true if the book is borrowed, false otherwise
     */
    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    /**
     * Marks the book as borrowed.
     * 
     * @throws IllegalStateException if the book is already borrowed
     */
    @Override
    public void borrow() {
        if (borrowed) {
            throw new IllegalStateException("Book already borrowed");
        }
        borrowed = true;
    }

    /**
     * Marks the book as returned (not borrowed).
     */
    @Override
    public void returnItem() {
        borrowed = false;
    }

    /**
     * Returns the number of days a book can be borrowed before it becomes overdue.
     * 
     * @return 28 days (the standard borrowing period for books)
     */
    @Override
    public int getDueDays() {
        return 28; // الكتب تُستعار لمدة 28 يوم
    }

    /**
     * Returns a string representation of the book.
     * 
     * @return a string in the format "[ISBN] Title - Author"
     */
    @Override
    public String toString() {
        return "[" + isbn + "] " + title + " - " + author;
    }
}
