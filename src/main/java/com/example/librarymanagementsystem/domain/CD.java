package com.example.librarymanagementsystem.domain;

import java.util.Objects;

/**
 * Represents a CD (Compact Disc) in the library.
 * 
 * <p>CDs are library items that can be borrowed by users for a period of 7 days.
 * Each CD has a unique ID, title, and artist name.
 * 
 * <p>This class implements the {@link LibraryItem} interface, allowing it to be
 * managed alongside other library items such as books.
 * 
 * @author Library Management System
 * @version 1.0
 * @see LibraryItem
 */
public class CD implements LibraryItem {

    /** The title of the CD. */
    private final String title;
    
    /** The artist or performer of the CD. */
    private final String artist;
    
    /** The unique identifier of the CD. */
    private final String id;
    
    /** Indicates whether the CD is currently borrowed. */
    private boolean borrowed;

    /**
     * Constructs a new CD with the specified ID, title, and artist.
     * 
     * @param id the unique identifier of the CD, must not be null
     * @param title the title of the CD, must not be null
     * @param artist the artist of the CD, must not be null
     * @throws NullPointerException if any parameter is null
     */
    public CD(String id, String title, String artist) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.artist = Objects.requireNonNull(artist);
        this.borrowed = false;
    }

    /**
     * Returns the title of the CD.
     * 
     * @return the CD title
     */
    @Override
    public String getTitle() {
        return title;
    }

    /**
     * Returns the artist of the CD.
     * 
     * @return the CD artist
     */
    public String getArtist() {
        return artist;
    }

    /**
     * Returns the unique identifier of the CD.
     * 
     * @return the CD ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Checks if the CD is currently borrowed.
     * 
     * @return true if the CD is borrowed, false otherwise
     */
    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    /**
     * Marks the CD as borrowed.
     * 
     * @throws IllegalStateException if the CD is already borrowed
     */
    @Override
    public void borrow() {
        if (borrowed) throw new IllegalStateException("CD already borrowed");
        borrowed = true;
    }

    /**
     * Marks the CD as returned (not borrowed).
     */
    @Override
    public void returnItem() {
        borrowed = false;
    }

    /**
     * Returns the number of days a CD can be borrowed before it becomes overdue.
     * 
     * @return 7 days (the standard borrowing period for CDs)
     */
    @Override
    public int getDueDays() {
        return 7; // الـ CDs تُستعار لمدة 7 أيام
    }

    /**
     * Returns a string representation of the CD.
     * 
     * @return a string in the format "[ID] Title - Artist"
     */
    @Override
    public String toString() {
        return "[" + id + "] " + title + " - " + artist;
    }
}
