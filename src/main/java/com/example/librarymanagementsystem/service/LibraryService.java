package com.example.librarymanagementsystem.service;

import com.example.librarymanagementsystem.domain.*;
import jakarta.mail.MessagingException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Main application service for library operations.
 * 
 * <p>This service provides comprehensive functionality for managing a library system,
 * including:
 * <ul>
 *   <li>Administrator authentication</li>
 *   <li>Book and CD management</li>
 *   <li>Borrowing and returning items</li>
 *   <li>Loan tracking and overdue management</li>
 *   <li>Fine calculation and payment</li>
 *   <li>Email notifications (loan confirmations and overdue reminders)</li>
 *   <li>User management</li>
 * </ul>
 * 
 * <p>This class implements functionality from multiple sprints:
 * <ul>
 *   <li>Sprint 1: Admin login, book management, search</li>
 *   <li>Sprint 2: Borrowing, returning, overdue detection, fines</li>
 *   <li>Sprint 3: Email notifications and reminders</li>
 *   <li>Sprint 4: Advanced borrowing rules, user unregistration</li>
 *   <li>Sprint 5: CD management</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 */
public class LibraryService {

    /** List of administrators who can manage the library. */
    private final List<Admin> admins = new ArrayList<>();
    
    /** List of all books in the library. */
    private final List<Book> books = new ArrayList<>();
    
    /** List of all CDs in the library. */
    private final List<CD> cds = new ArrayList<>();

    /** List of all loans (active and returned). */
    // Sprint 2 data
    private final List<Loan> loans = new ArrayList<>();
    
    /** Map of all registered users, keyed by username. */
    private static final Map<String, LibraryUser> users = new HashMap<>();

    /** The currently logged-in administrator, or null if no admin is logged in. */
    private Admin loggedInAdmin; // null = no admin logged in

    /** Email service for sending notifications and reminders. */
    // Sprint 3: email notifications
    private final EmailService emailService;

    // ---------------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------------

    /**
     * Constructs a new LibraryService with the specified email service.
     * 
     * <p>A default administrator account is automatically created:
     * <ul>
     *   <li>Username: "hods"</li>
     *   <li>Password: "123"</li>
     * </ul>
     * 
     * @param emailService the email service to use for notifications, must not be null
     * @throws NullPointerException if emailService is null
     */
    public LibraryService(EmailService emailService) {
        this.emailService = Objects.requireNonNull(emailService, "emailService must not be null");
        admins.add(new Admin("hods", "123")); // default admin
    }

    // ---------------------------------------------------------------------
    // Admin login/logout (Sprint 1)
    // ---------------------------------------------------------------------

    /**
     * Attempts to log in an administrator with the specified credentials.
     * 
     * @param username the administrator's username
     * @param password the administrator's password
     * @return true if login is successful, false otherwise
     */
    public boolean login(String username, String password) {
        for (Admin admin : admins) {
            if (admin.getUsername().equals(username) && admin.checkPassword(password)) {
                loggedInAdmin = admin;
                return true;
            }
        }
        return false;
    }

    /**
     * Logs out the currently logged-in administrator.
     * 
     * <p>If no administrator is logged in, this method does nothing.
     */
    public void logout() {
        loggedInAdmin = null;
    }

    /**
     * Checks if an administrator is currently logged in.
     * 
     * @return true if an administrator is logged in, false otherwise
     */
    public boolean isAdminLoggedIn() {
        return loggedInAdmin != null;
    }

    /**
     * Verifies that an administrator is logged in.
     * 
     * @throws IllegalStateException if no administrator is logged in
     */
    private void requireAdminLoggedIn() {
        if (loggedInAdmin == null) {
            throw new IllegalStateException("Admin must be logged in to perform this action.");
        }
    }

    // ---------------------------------------------------------------------
    // Book management (Sprint 1)
    // ---------------------------------------------------------------------

    /**
     * Adds a new book to the library.
     * 
     * <p>Requires an administrator to be logged in.
     * 
     * @param title the title of the book, must not be null
     * @param author the author of the book, must not be null
     * @param isbn the ISBN of the book, must not be null
     * @throws IllegalStateException if no administrator is logged in
     * @throws NullPointerException if any parameter is null
     */
    public void addBook(String title, String author, String isbn) {
        requireAdminLoggedIn();
        Objects.requireNonNull(title);
        Objects.requireNonNull(author);
        Objects.requireNonNull(isbn);
        books.add(new Book(title, author, isbn));
    }

    /**
     * Returns an unmodifiable list of all books in the library.
     * 
     * @return an unmodifiable list of all books
     */
    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    /**
     * Searches for books by title (case-insensitive, partial match).
     * 
     * <p>The search is case-insensitive and matches any book whose title
     * contains the search term.
     * 
     * @param titlePart the search term to match against book titles, must not be null
     * @return a list of books matching the search term
     * @throws NullPointerException if titlePart is null
     */
    public List<Book> searchByTitle(String titlePart) {
        String t = Objects.requireNonNull(titlePart).trim().toLowerCase();
        return books.stream().filter(b -> b.getTitle().toLowerCase().contains(t))
                .collect(Collectors.toList());
    }

    /**
     * Searches for books by author (case-insensitive, partial match).
     * 
     * <p>The search is case-insensitive and matches any book whose author
     * contains the search term.
     * 
     * @param authorPart the search term to match against book authors, must not be null
     * @return a list of books matching the search term
     * @throws NullPointerException if authorPart is null
     */
    public List<Book> searchByAuthor(String authorPart) {
        String a = Objects.requireNonNull(authorPart).trim().toLowerCase();
        return books.stream().filter(b -> b.getAuthor().toLowerCase().contains(a))
                .collect(Collectors.toList());
    }

    /**
     * Searches for books by ISBN (case-insensitive, exact match).
     * 
     * <p>The search is case-insensitive and matches books with the exact ISBN.
     * 
     * @param isbn the ISBN to search for, must not be null
     * @return a list of books with the matching ISBN
     * @throws NullPointerException if isbn is null
     */
    public List<Book> searchByIsbn(String isbn) {
        String i = Objects.requireNonNull(isbn);
        return books.stream().filter(b -> b.getIsbn().equalsIgnoreCase(i))
                .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------------
    // CD management (Sprint 5)
    // ---------------------------------------------------------------------

    /**
     * Adds a new CD to the library.
     * 
     * <p>Requires an administrator to be logged in.
     * 
     * @param id the unique identifier of the CD, must not be null
     * @param title the title of the CD, must not be null
     * @param artist the artist of the CD, must not be null
     * @throws IllegalStateException if no administrator is logged in
     * @throws NullPointerException if any parameter is null
     */
    public void addCD(String id, String title, String artist) {
        requireAdminLoggedIn();
        Objects.requireNonNull(id);
        Objects.requireNonNull(title);
        Objects.requireNonNull(artist);
        cds.add(new CD(id, title, artist));
    }

    /**
     * Returns an unmodifiable list of all CDs in the library.
     * 
     * @return an unmodifiable list of all CDs
     */
    public List<CD> getAllCDs() {
        return Collections.unmodifiableList(cds);
    }

    /**
     * Borrows a CD for a user.
     * 
     * <p>This method:
     * <ul>
     *   <li>Requires an administrator to be logged in</li>
     *   <li>Creates the user if they don't exist</li>
     *   <li>Updates fines before checking borrowing eligibility</li>
     *   <li>Checks if the user can borrow (no overdue items, no unpaid fines)</li>
     *   <li>Verifies the CD exists and is not already borrowed</li>
     *   <li>Creates a loan with a 7-day borrowing period</li>
     *   <li>Sends a confirmation email to the user</li>
     * </ul>
     * 
     * @param userName the username of the borrower, must not be null
     * @param cdId the ID of the CD to borrow, must not be null
     * @param today the current date (used for calculating due date), must not be null
     * @return the created Loan object
     * @throws IllegalStateException if admin is not logged in, user cannot borrow, or CD is already borrowed
     * @throws NoSuchElementException if the CD with the given ID is not found
     * @throws MessagingException if email sending fails
     * @throws NullPointerException if any parameter is null
     */
    public Loan borrowCD(String userName, String cdId, LocalDate today) throws MessagingException {
        requireAdminLoggedIn();
        Objects.requireNonNull(userName);
        Objects.requireNonNull(cdId);
        Objects.requireNonNull(today);

        LibraryUser user = getOrCreateUser(userName);

        updateFines(today);

        if (!user.canBorrow(today)) {
            throw new IllegalStateException("User has overdue items or unpaid fines and cannot borrow.");
        }

        CD cd = cds.stream()
                .filter(c -> c.getId().equalsIgnoreCase(cdId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("CD with ID " + cdId + " not found"));

        boolean alreadyBorrowed = loans.stream()
                .anyMatch(loan -> !loan.isReturned() && loan.getItem() instanceof CD
                        && loan.getItem().getId().equalsIgnoreCase(cdId));

        if (alreadyBorrowed) {
            throw new IllegalStateException("CD with ID " + cdId + " is already borrowed.");
        }

        Loan loan = new Loan(cd, user, today);
        loans.add(loan);
        user.addLoan(loan);

        String subject = "Library CD loan confirmation";
        String body = "Dear " + user.getName() + ",\n\n" +
                "You have borrowed CD \"" + cd.getTitle() + "\" by " + cd.getArtist() + ".\n" +
                "Due date: " + loan.getDueDate() + ".\n\n" +
                "Enjoy listening!\nLibrary System";
        emailService.sendEmail(user.getEmail(), subject, body);

        return loan;
    }

    // =====================================================================
    // Sprint 2: Borrowing & Overdue
    // =====================================================================

    /**
     * Gets an existing user or creates a new one if it doesn't exist.
     * 
     * <p>This is a package-private method used internally by the service.
     * 
     * @param userName the username to look up or create
     * @return the LibraryUser object (existing or newly created)
     */
    LibraryUser getOrCreateUser(String userName) {
        return users.computeIfAbsent(userName, LibraryUser::new);
    }

    /**
     * Borrows a book for a user.
     * 
     * <p>This method:
     * <ul>
     *   <li>Requires an administrator to be logged in</li>
     *   <li>Creates the user if they don't exist</li>
     *   <li>Updates fines before checking borrowing eligibility</li>
     *   <li>Checks if the user can borrow (no overdue items, no unpaid fines)</li>
     *   <li>Verifies the book exists and is not already borrowed</li>
     *   <li>Creates a loan with a 28-day borrowing period</li>
     *   <li>Sends a confirmation email to the user</li>
     * </ul>
     * 
     * @param userName the username of the borrower, must not be null
     * @param isbn the ISBN of the book to borrow, must not be null
     * @param today the current date (used for calculating due date), must not be null
     * @return the created Loan object
     * @throws IllegalStateException if admin is not logged in, user cannot borrow, or book is already borrowed
     * @throws NoSuchElementException if the book with the given ISBN is not found
     * @throws MessagingException if email sending fails
     * @throws NullPointerException if any parameter is null
     */
    public Loan borrowBook(String userName, String isbn, LocalDate today) throws MessagingException {
        requireAdminLoggedIn();
        Objects.requireNonNull(userName);
        Objects.requireNonNull(isbn);
        Objects.requireNonNull(today);

        LibraryUser user = getOrCreateUser(userName);

        updateFines(today);

        if (!user.canBorrow(today)) {
            throw new IllegalStateException("User has overdue books or unpaid fines and cannot borrow.");
        }

        Book book = books.stream()
                .filter(b -> b.getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Book with ISBN " + isbn + " not found"));

        boolean alreadyBorrowed = loans.stream()
                .anyMatch(loan -> !loan.isReturned() && loan.getBook().getIsbn().equalsIgnoreCase(isbn));

        if (alreadyBorrowed) {
            throw new IllegalStateException("Book with ISBN " + isbn + " is already borrowed.");
        }

        Loan loan = new Loan(book, user, today);
        loans.add(loan);
        user.addLoan(loan);

        String subject = "Library loan confirmation";
        String body = "Dear " + user.getName() + ",\n\n" +
                "You have borrowed \"" + book.getTitle() + "\" (ISBN: " + book.getIsbn() + ").\n" +
                "Due date: " + loan.getDueDate() + ".\n\n" +
                "Happy reading!\nLibrary System";
        emailService.sendEmail(user.getEmail(), subject, body);

        return loan;
    }

    /**
     * Returns a borrowed book.
     * 
     * <p>Requires an administrator to be logged in. Marks the loan as returned
     * on the specified date.
     * 
     * @param isbn the ISBN of the book to return, must not be null
     * @param returnDate the date when the book is returned, must not be null
     * @throws IllegalStateException if no administrator is logged in
     * @throws NoSuchElementException if no active loan is found for the given ISBN
     * @throws NullPointerException if any parameter is null
     */
    public void returnBook(String isbn, LocalDate returnDate) {
        requireAdminLoggedIn();
        Objects.requireNonNull(isbn);
        Objects.requireNonNull(returnDate);

        Loan activeLoan = loans.stream()
                .filter(loan -> !loan.isReturned() && loan.getBook().getIsbn().equalsIgnoreCase(isbn))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No active loan found for ISBN " + isbn));

        activeLoan.markReturned(returnDate);
    }

    /**
     * Returns a list of all active (unreturned) loans.
     * 
     * @return an unmodifiable list of active loans
     */
    public List<Loan> getActiveLoans() {
        return loans.stream().filter(loan -> !loan.isReturned())
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Returns a list of all overdue loans on the specified date.
     * 
     * @param today the date to check for overdue loans, must not be null
     * @return an unmodifiable list of overdue loans
     * @throws NullPointerException if today is null
     */
    public List<Loan> getOverdueLoans(LocalDate today) {
        Objects.requireNonNull(today);
        return loans.stream().filter(loan -> loan.isOverdue(today))
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Updates fines for all users based on overdue loans.
     * 
     * <p>This method:
     * <ul>
     *   <li>Resets all user fine balances to zero</li>
     *   <li>Calculates fines for all overdue loans using appropriate strategies</li>
     *   <li>Aggregates fines by user</li>
     *   <li>Updates each user's fine balance</li>
     * </ul>
     * 
     * <p>Different fine strategies are used for different item types:
     * <ul>
     *   <li>Books: 10.0 NIS per day</li>
     *   <li>CDs: 20.0 NIS per day</li>
     * </ul>
     * 
     * @param today the current date for calculating overdue days, must not be null
     * @throws IllegalStateException if an unknown item type is encountered
     * @throws NullPointerException if today is null
     */
    public void updateFines(LocalDate today) {
        Objects.requireNonNull(today);
        users.values().forEach(user -> user.setFineBalance(0.0));

        Map<LibraryUser, Double> fineByUser = new HashMap<>();
        for (Loan loan : loans) {
            LibraryItem item = loan.getItem();
            FineStrategy strategy;
            if (item instanceof Book) {
                strategy = new BookFineStrategy();
            } else if (item instanceof CD) {
                strategy = new CDFineStrategy();
            } else {
                throw new IllegalStateException("Unknown item type");
            }

            double fine = loan.calculateFine(today, strategy);
            if (fine > 0) {
                LibraryUser borrower = loan.getBorrower();
                fineByUser.merge(borrower, fine, Double::sum);
            }
        }
        fineByUser.forEach(LibraryUser::setFineBalance);
    }

    /**
     * Processes a fine payment for a user.
     * 
     * <p>The payment amount is deducted from the user's fine balance.
     * The balance cannot go below zero.
     * 
     * @param userName the username of the user paying the fine, must not be null
     * @param amount the payment amount, must be positive
     * @throws IllegalArgumentException if amount is zero or negative
     * @throws NullPointerException if userName is null
     */
    public void payFine(String userName, double amount) {
        Objects.requireNonNull(userName);
        LibraryUser user = getOrCreateUser(userName);
        user.payFine(amount);
    }

    /**
     * Returns the current fine balance for a user.
     * 
     * @param userName the username of the user, must not be null
     * @return the user's fine balance (always non-negative)
     * @throws NullPointerException if userName is null
     */
    public double getFineBalance(String userName) {
        Objects.requireNonNull(userName);
        LibraryUser user = getOrCreateUser(userName);
        return user.getFineBalance();
    }

    // =====================================================================
    // Sprint 3: Reminders
    // =====================================================================

    /**
     * Sends overdue reminder emails to all users with overdue items.
     * 
     * <p>This method:
     * <ul>
     *   <li>Finds all overdue loans</li>
     *   <li>Groups them by borrower</li>
     *   <li>Sends a reminder email to each user with overdue items</li>
     *   <li>Includes details about each overdue item (title, days overdue, fine amount)</li>
     * </ul>
     * 
     * <p>Each email contains:
     * <ul>
     *   <li>A list of all overdue items</li>
     *   <li>The number of days each item is overdue</li>
     *   <li>The fine amount for each item</li>
     * </ul>
     * 
     * @param today the current date for calculating overdue days, must not be null
     * @throws MessagingException if an error occurs while sending emails
     * @throws NullPointerException if today is null
     */
    public void sendOverdueReminders(LocalDate today) throws MessagingException {
        Objects.requireNonNull(today);

        Map<LibraryUser, List<Loan>> overdueLoansByUser = loans.stream()
                .filter(loan -> loan.isOverdue(today))
                .collect(Collectors.groupingBy(Loan::getBorrower));

        for (Map.Entry<LibraryUser, List<Loan>> entry : overdueLoansByUser.entrySet()) {
            LibraryUser user = entry.getKey();
            List<Loan> overdueLoans = entry.getValue();

            String subject = "📚 Library Overdue Reminder";
            StringBuilder body = new StringBuilder();

            body.append("Dear ").append(user.getName()).append(",\n\n");
            body.append("You have ").append(overdueLoans.size()).append(" overdue item(s):\n\n");

            for (Loan loan : overdueLoans) {

                long overdueDays = loan.getOverdueDays(today);

                FineStrategy strategy =
                        (loan.getItem() instanceof Book)
                                ? new BookFineStrategy()
                                : new CDFineStrategy();

                double fine = loan.calculateFine(today, strategy);

                body.append(" - \"").append(loan.getItem().getTitle())
                        .append("\" (ID: ").append(loan.getItem().getId()).append(")")
                        .append(" — Overdue by ").append(overdueDays).append(" days")
                        .append(" — Fine: ").append(fine)
                        .append("\n");
            }

            body.append("\nPlease return the items and pay your fines as soon as possible.\n");
            emailService.sendEmail(user.getEmail(), subject, body.toString());
        }
    }
    
    /**
     * Adds a user to the system.
     * 
     * <p>This is a static method that allows adding users directly to the system.
     * If a user with the same name already exists, it will be replaced.
     * 
     * @param user the user to add, must not be null
     */
    public static void addUser(LibraryUser user) {
        users.put(user.getName(), user);
    }



    // =====================================================================
    // Sprint 4: Advanced Borrowing Rules
    // =====================================================================

    /**
     * Checks if a user can borrow new items (US4.1).
     * 
     * <p>A user cannot borrow if they have:
     * <ul>
     *   <li>Overdue items</li>
     *   <li>Unpaid fines</li>
     * </ul>
     * 
     * @param userName the username to check, must not be null
     * @param today the current date for checking overdue status, must not be null
     * @return true if the user can borrow, false otherwise
     * @throws NullPointerException if any parameter is null
     */
    public boolean canBorrowLibraryUser(String userName, LocalDate today) {
        Objects.requireNonNull(userName);
        Objects.requireNonNull(today);

        LibraryUser user = getOrCreateUser(userName);
        return user.canBorrow(today);
    }

    /**
     * Checks if a user has overdue items (US4.2).
     * 
     * @param userName the username to check, must not be null
     * @param today the current date for checking overdue status, must not be null
     * @return true if the user has overdue items, false otherwise
     * @throws NullPointerException if any parameter is null
     */
    public boolean userHasOverdueBooks(String userName, LocalDate today) {
        LibraryUser user = getOrCreateUser(userName);
        return user.hasOverdueBooks(today);
    }

    /**
     * Gets a user's unpaid fines (US4.3).
     * 
     * @param userName the username to check, must not be null
     * @return the user's unpaid fine balance (always non-negative)
     * @throws NullPointerException if userName is null
     */
    public double getUserUnpaidFines(String userName) {
        LibraryUser user = getOrCreateUser(userName);
        return user.getFineBalance();
    }

    /**
     * Unregisters a user from the system (US4.4).
     * 
     * <p>Requirements:
     * <ul>
     *   <li>An administrator must be logged in</li>
     *   <li>The user must have no active loans</li>
     *   <li>The user must have no unpaid fines</li>
     * </ul>
     * 
     * @param username the username of the user to unregister, must not be null
     * @throws IllegalStateException if admin is not logged in, user has active loans, or user has unpaid fines
     * @throws NoSuchElementException if the user is not found
     */
    public void unregisterUser(String username) {
        if (loggedInAdmin == null) {
            throw new IllegalStateException("Admin must be logged in");
        }
        LibraryUser user = users.get(username);
        if (user == null) {
            throw new NoSuchElementException("User " + username + " not found");
        }
        boolean hasActiveLoans = loans.stream()
                .anyMatch(loan -> loan.getBorrower().equals(user) && !loan.isReturned());
        if (hasActiveLoans) {
            throw new IllegalStateException("Cannot unregister user with active loans");
        }
        if (user.getFineBalance() > 0.0) {
            throw new IllegalStateException("Cannot unregister user with unpaid fines");
        }
        users.remove(username);
    }

    /**
     * Checks if the current user is an administrator.
     * 
     * <p>This is a private helper method used internally.
     * 
     * @return true if an administrator is logged in, false otherwise
     */
    private boolean currentUserIsAdmin() {
        return loggedInAdmin != null;
    }
}
