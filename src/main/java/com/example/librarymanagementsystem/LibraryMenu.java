package com.example.librarymanagementsystem;

import com.example.librarymanagementsystem.domain.Book;
import com.example.librarymanagementsystem.domain.CD;
import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.domain.Loan;
import com.example.librarymanagementsystem.service.EmailService;
import com.example.librarymanagementsystem.service.LibraryService;
import com.example.librarymanagementsystem.service.MockEmailService;
import com.example.librarymanagementsystem.service.SmtpEmailService;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

/**
 * Terminal-based menu system for the Library Management System.
 * 
 * <p>This class provides an interactive command-line interface for managing
 * library operations. It offers a menu-driven system that allows administrators
 * to perform all library management tasks including:
 * <ul>
 *   <li>Administrator login/logout</li>
 *   <li>Book and CD management (add, view, search)</li>
 *   <li>Borrowing and returning items</li>
 *   <li>Viewing active and overdue loans</li>
 *   <li>Sending overdue reminders via email</li>
 *   <li>Fine management (check, pay, update)</li>
 *   <li>User management (unregister, check borrow status)</li>
 * </ul>
 * 
 * <p><strong>Email Configuration:</strong> The menu system attempts to use
 * real email functionality if credentials are provided via environment variables
 * (LIBRARY_EMAIL and LIBRARY_EMAIL_PASSWORD). If credentials are not available,
 * it automatically falls back to MockEmailService for development/testing.
 * 
 * <p><strong>Default Admin Credentials:</strong>
 * <ul>
 *   <li>Username: hods</li>
 *   <li>Password: 123</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see LibraryService
 */
public class LibraryMenu {
    
    /** The library service instance that handles all business logic. */
    private LibraryService libraryService;
    
    /** Scanner for reading user input from the console. */
    private Scanner scanner;
    
    /** Flag indicating whether the menu system is running. */
    private boolean running;
    
    /** Date formatter for displaying dates in yyyy-MM-dd format. */
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    /**
     * Constructs a new LibraryMenu and initializes the library service.
     * 
     * <p>This constructor:
     * <ul>
     *   <li>Reads email credentials from environment variables or system properties</li>
     *   <li>Creates an appropriate email service (SmtpEmailService or MockEmailService)</li>
     *   <li>Initializes the LibraryService with the email service</li>
     *   <li>Sets up the scanner for user input</li>
     * </ul>
     * 
     * <p>If email credentials are not configured, the system will use
     * MockEmailService and display a warning message.
     */
    public LibraryMenu() {
        // Initialize email service and library service
        // Read credentials from environment variables for security
        String fromEmail = System.getenv("LIBRARY_EMAIL");
        String appPassword = System.getenv("LIBRARY_EMAIL_PASSWORD");
        
        // Fallback: use system properties if environment variables are not set
        if (fromEmail == null || fromEmail.isEmpty()) {
            fromEmail = System.getProperty("library.email");
        }
        if (appPassword == null || appPassword.isEmpty()) {
            appPassword = System.getProperty("library.email.password");
        }
        
        EmailService emailService;
        
        // If credentials are not set, use MockEmailService for development/testing
        if (fromEmail == null || fromEmail.isEmpty() || appPassword == null || appPassword.isEmpty()) {
            System.out.println("⚠️  Warning: Email credentials not configured!");
            System.out.println("   Using MockEmailService (emails will not be sent)");
            System.out.println("   To enable real emails, set LIBRARY_EMAIL and LIBRARY_EMAIL_PASSWORD environment variables");
            System.out.println("   Or use -Dlibrary.email and -Dlibrary.email.password system properties");
            System.out.println();
            emailService = new MockEmailService();
        } else {
            emailService = new SmtpEmailService(fromEmail, appPassword);
        }
        
        libraryService = new LibraryService(emailService);
        scanner = new Scanner(System.in);
        running = true;
    }
    /** Line separator used for menu formatting. */
    private static final String LINE_SEPARATOR =
            "═══════════════════════════════════════════════════════════";

    /**
     * Starts the interactive menu system.
     * 
     * <p>This method displays the welcome message and enters the main loop,
     * which alternates between login and main menu based on authentication status.
     * The loop continues until the user chooses to exit.
     * 
     * <p>The menu system will:
     * <ul>
     *   <li>Show login menu when no admin is logged in</li>
     *   <li>Show main menu when an admin is logged in</li>
     *   <li>Continue until the user selects exit option</li>
     * </ul>
     */
    public void start() {
        System.out.println(LINE_SEPARATOR);
        System.out.println("         Welcome to Library Management System               ");
        System.out.println(LINE_SEPARATOR);
        System.out.println();
        
        while (running) {
            if (!libraryService.isAdminLoggedIn()) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
        
        scanner.close();
        System.out.println("\nThank you for using Library Management System!");
    }
    
    /**
     * Displays the login menu and handles administrator authentication.
     * 
     * <p>Prompts the user for username and password, then attempts to log in.
     * Displays success or failure messages accordingly.
     */
    private void showLoginMenu() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("                        LOGIN MENU");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();
        
        boolean success = libraryService.login(username, password);
        if (success) {
            System.out.println("\n✓ Login successful! Welcome, " + username);
        } else {
            System.out.println("\n✗ Login failed! Invalid credentials.");
        }
    }
    
    /**
     * Displays the main menu and handles user selections.
     * 
     * <p>Shows all available options and routes to appropriate sub-menus
     * based on user input. Handles logout and exit options.
     */
    private void showMainMenu() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("                        MAIN MENU");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("1.  Book Management");
        System.out.println("2.  CD Management");
        System.out.println("3.  Borrowing");
        System.out.println("4.  Returning");
        System.out.println("5.  Loans & Overdue");
        System.out.println("6.  Fines Management");
        System.out.println("7.  User Management");
        System.out.println("8.  Logout");
        System.out.println("0.  Exit");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.print("Select an option: ");
        
        String choice = scanner.nextLine().trim();
        
        switch (choice) {
            case "1":
                bookManagementMenu();
                break;
            case "2":
                cdManagementMenu();
                break;
            case "3":
                borrowingMenu();
                break;
            case "4":
                returningMenu();
                break;
            case "5":
                loansMenu();
                break;
            case "6":
                finesMenu();
                break;
            case "7":
                userManagementMenu();
                break;
            case "8":
                libraryService.logout();
                System.out.println("\n✓ Logged out successfully");
                break;
            case "0":
                running = false;
                break;
            default:
                System.out.println("\n✗ Invalid option. Please try again.");
        }
    }
    
    // ==================== Book Management ====================
    
    /**
     * Displays the book management sub-menu and handles book-related operations.
     * 
     * <p>Options include:
     * <ul>
     *   <li>Add new books</li>
     *   <li>View all books</li>
     *   <li>Search books by title, author, or ISBN</li>
     * </ul>
     */
    private void bookManagementMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                    BOOK MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Search Books");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addBook();
                    break;
                case "2":
                    viewAllBooks();
                    break;
                case "3":
                    searchBooks();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Prompts for book details and adds a new book to the library.
     * 
     * <p>Requires administrator to be logged in.
     */
    private void addBook() {
        System.out.println("\n--- Add New Book ---");
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Author: ");
        String author = scanner.nextLine().trim();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        try {
            libraryService.addBook(title, author, isbn);
            System.out.println("\n✓ Book added successfully: " + title);
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    /** Constant for table header "Title". */
    public static final String TITLE = "Title";
    /**
     * Displays all books in the library in a formatted table.
     */
    private void viewAllBooks() {
        System.out.println("\n--- All Books ---");
        List<Book> books = libraryService.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
        } else {
            System.out.printf("%-30s %-25s %-20s%n", TITLE, "Author", "ISBN");
            System.out.println("─────────────────────────────────────────────────────────────────────────");
            for (Book book : books) {
                System.out.printf("%-30s %-25s %-20s%n", 
                    book.getTitle(), book.getAuthor(), book.getIsbn());
            }
            System.out.println("\nTotal: " + books.size() + " book(s)");
        }
    }
    
    /**
     * Searches for books by title, author, or ISBN.
     * 
     * <p>Searches are performed in order: title, then author, then ISBN.
     * Displays results in a formatted table.
     */
    private void searchBooks() {
        System.out.println("\n--- Search Books ---");
        System.out.print("Enter search term (title, author, or ISBN): ");
        String searchTerm = scanner.nextLine().trim();
        
        if (searchTerm.isEmpty()) {
            System.out.println("\n✗ Search term cannot be empty.");
            return;
        }
        
        try {
            List<Book> results = libraryService.searchByTitle(searchTerm);
            if (results.isEmpty()) {
                results = libraryService.searchByAuthor(searchTerm);
            }
            if (results.isEmpty()) {
                results = libraryService.searchByIsbn(searchTerm);
            }
            
            if (results.isEmpty()) {
                System.out.println("\nNo books found matching: " + searchTerm);
            } else {
                System.out.println("\n--- Search Results ---");
                System.out.printf("%-30s %-25s %-20s%n", "Title", "Author", "ISBN");
                System.out.println("─────────────────────────────────────────────────────────────────────────");
                for (Book book : results) {
                    System.out.printf("%-30s %-25s %-20s%n", 
                        book.getTitle(), book.getAuthor(), book.getIsbn());
                }
                System.out.println("\nFound: " + results.size() + " book(s)");
            }
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== CD Management ====================
    
    /**
     * Displays the CD management sub-menu and handles CD-related operations.
     * 
     * <p>Options include:
     * <ul>
     *   <li>Add new CDs</li>
     *   <li>View all CDs</li>
     * </ul>
     */
    private void cdManagementMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                     CD MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Add CD");
            System.out.println("2. View All CDs");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    addCD();
                    break;
                case "2":
                    viewAllCDs();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Prompts for CD details and adds a new CD to the library.
     * 
     * <p>Requires administrator to be logged in.
     */
    private void addCD() {
        System.out.println("\n--- Add New CD ---");
        System.out.print("CD ID: ");
        String id = scanner.nextLine().trim();
        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Artist: ");
        String artist = scanner.nextLine().trim();
        
        try {
            libraryService.addCD(id, title, artist);
            System.out.println("\n✓ CD added successfully: " + title);
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    /**
     * Displays all CDs in the library in a formatted table.
     */
    private void viewAllCDs() {
        System.out.println("\n--- All CDs ---");
        List<CD> cds = libraryService.getAllCDs();
        if (cds.isEmpty()) {
            System.out.println("No CDs in the library.");
        } else {
            System.out.printf("%-15s %-30s %-25s%n", "CD ID", "Title", "Artist");
            System.out.println("─────────────────────────────────────────────────────────────────────────");
            for (CD cd : cds) {
                System.out.printf("%-15s %-30s %-25s%n", 
                    cd.getId(), cd.getTitle(), cd.getArtist());
            }
            System.out.println("\nTotal: " + cds.size() + " CD(s)");
        }
    }
    
    // ==================== Borrowing ====================
    
    /**
     * Displays the borrowing sub-menu for borrowing books and CDs.
     * 
     * <p>Allows users to borrow books or CDs. Sends confirmation emails
     * upon successful borrowing.
     */
    private void borrowingMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                       BORROWING");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Borrow Book");
            System.out.println("2. Borrow CD");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    borrowBook();
                    break;
                case "2":
                    borrowCD();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Handles borrowing a book for a user.
     * 
     * <p>Prompts for username and ISBN, then creates a loan with a 28-day period.
     * Sends a confirmation email to the user.
     */
    private void borrowBook() {
        System.out.println("\n--- Borrow Book ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        try {
            Loan loan = libraryService.borrowBook(userName, isbn, LocalDate.now());
            System.out.println("\n✓ Book borrowed successfully!");
            System.out.println("  Due Date: " + loan.getDueDate().format(dateFormatter));
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    /**
     * Handles borrowing a CD for a user.
     * 
     * <p>Prompts for username and CD ID, then creates a loan with a 7-day period.
     * Sends a confirmation email to the user.
     */
    private void borrowCD() {
        System.out.println("\n--- Borrow CD ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        System.out.print("CD ID: ");
        String cdId = scanner.nextLine().trim();
        
        try {
            Loan loan = libraryService.borrowCD(userName, cdId, LocalDate.now());
            System.out.println("\n✓ CD borrowed successfully!");
            System.out.println("  Due Date: " + loan.getDueDate().format(dateFormatter));
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== Returning ====================
    
    /**
     * Handles returning a borrowed book.
     * 
     * <p>Prompts for ISBN and marks the loan as returned on the current date.
     */
    private void returningMenu() {
        System.out.println("\n--- Return Book ---");
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        try {
            libraryService.returnBook(isbn, LocalDate.now());
            System.out.println("\n✓ Book returned successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== Loans & Overdue ====================
    
    /**
     * Displays the loans and overdue management sub-menu.
     * 
     * <p>Options include:
     * <ul>
     *   <li>View active loans</li>
     *   <li>View overdue loans</li>
     *   <li>Send overdue reminder emails</li>
     *   <li>Update all fines</li>
     * </ul>
     */
    private void loansMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                    LOANS & OVERDUE");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. View Active Loans");
            System.out.println("2. View Overdue Loans");
            System.out.println("3. Send Overdue Reminders");
            System.out.println("4. Update All Fines");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    viewActiveLoans();
                    break;
                case "2":
                    viewOverdueLoans();
                    break;
                case "3":
                    sendOverdueReminders();
                    break;
                case "4":
                    updateAllFines();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Displays all active (unreturned) loans in a formatted table.
     */
    private void viewActiveLoans() {
        System.out.println("\n--- Active Loans ---");
        List<Loan> loans = libraryService.getActiveLoans();
        if (loans.isEmpty()) {
            System.out.println("No active loans.");
        } else {
            System.out.printf("%-30s %-20s %-15s %-15s%n", "Item", "Borrower", "Borrow Date", "Due Date");
            System.out.println("────────────────────────────────────────────────────────────────────────────────────────────");
            for (Loan loan : loans) {
                System.out.printf("%-30s %-20s %-15s %-15s%n",
                    loan.getItem().getTitle(),
                    loan.getBorrower().getName(),
                    loan.getBorrowDate().format(dateFormatter),
                    loan.getDueDate().format(dateFormatter));
            }
            System.out.println("\nTotal: " + loans.size() + " active loan(s)");
        }
    }
    
    /**
     * Displays all overdue loans in a formatted table.
     * 
     * <p>Shows item title, borrower name, and number of days overdue.
     */
    private void viewOverdueLoans() {
        System.out.println("\n--- Overdue Loans ---");
        List<Loan> overdueLoans = libraryService.getOverdueLoans(LocalDate.now());
        if (overdueLoans.isEmpty()) {
            System.out.println("No overdue loans.");
        } else {
            System.out.printf("%-30s %-20s %-15s%n", "Item", "Borrower", "Days Overdue");
            System.out.println("─────────────────────────────────────────────────────────────────────");
            for (Loan loan : overdueLoans) {
                int daysOverdue = loan.getOverdueDays(LocalDate.now());
                System.out.printf("%-30s %-20s %-15d%n",
                    loan.getItem().getTitle(),
                    loan.getBorrower().getName(),
                    daysOverdue);
            }
            System.out.println("\nTotal: " + overdueLoans.size() + " overdue loan(s)");
        }
    }
    
    /**
     * Sends overdue reminder emails to all users with overdue items.
     * 
     * <p>Each user receives an email listing all their overdue items,
     * including days overdue and fine amounts.
     */
    private void sendOverdueReminders() {
        System.out.println("\n--- Send Overdue Reminders ---");
        try {
            libraryService.sendOverdueReminders(LocalDate.now());
            System.out.println("\n✓ Overdue reminders sent successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    /**
     * Updates fines for all users based on current overdue loans.
     * 
     * <p>Recalculates fines for all overdue items and updates user balances.
     */
    private void updateAllFines() {
        System.out.println("\n--- Update All Fines ---");
        try {
            libraryService.updateFines(LocalDate.now());
            System.out.println("\n✓ All fines updated successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== Fines Management ====================
    
    /**
     * Displays the fines management sub-menu.
     * 
     * <p>Options include:
     * <ul>
     *   <li>Check fine balance for a user</li>
     *   <li>Process fine payments</li>
     * </ul>
     */
    private void finesMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                    FINES MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Check Fine Balance");
            System.out.println("2. Pay Fine");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    checkFine();
                    break;
                case "2":
                    payFine();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Checks and displays the fine balance for a user.
     * 
     * <p>Updates fines before displaying to ensure current balance.
     */
    private void checkFine() {
        System.out.println("\n--- Check Fine Balance ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        
        try {
            libraryService.updateFines(LocalDate.now());
            double fine = libraryService.getFineBalance(userName);
            System.out.println("\nFine Balance for " + userName + ": " + String.format("%.2f", fine) + " NIS");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    /**
     * Processes a fine payment for a user.
     * 
     * <p>Prompts for username and payment amount, then deducts
     * the amount from the user's fine balance.
     */
    private void payFine() {
        System.out.println("\n--- Pay Fine ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        System.out.print("Amount: ");
        String amountText = scanner.nextLine().trim();
        
        try {
            double amount = Double.parseDouble(amountText);
            libraryService.payFine(userName, amount);
            double remainingFine = libraryService.getFineBalance(userName);
            System.out.println("\n✓ Fine payment processed!");
            System.out.println("  Remaining Fine: " + String.format("%.2f", remainingFine) + " NIS");
        } catch (NumberFormatException e) {
            System.out.println("\n✗ Error: Invalid amount format");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    }
    
    // ==================== User Management ====================
    
    /**
     * Displays the user management sub-menu.
     * 
     * <p>Options include:
     * <ul>
     *   <li>Unregister users</li>
     *   <li>Check user borrow status</li>
     * </ul>
     */
    private void userManagementMenu() {
        while (true) {
            System.out.println("\n═══════════════════════════════════════════════════════════");
            System.out.println("                   USER MANAGEMENT");
            System.out.println("═══════════════════════════════════════════════════════════");
            System.out.println("1. Unregister User");
            System.out.println("2. Check Borrow Status");
            System.out.println("0. Back to Main Menu");
            System.out.print("Select an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    unregisterUser();
                    break;
                case "2":
                    checkBorrowStatus();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("\n✗ Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Unregisters a user from the system.
     * 
     * <p>Requirements:
     * <ul>
     *   <li>Administrator must be logged in</li>
     *   <li>User must have no active loans</li>
     *   <li>User must have no unpaid fines</li>
     * </ul>
     */
    private void unregisterUser() {
        System.out.println("\n--- Unregister User ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        
        try {
            libraryService.unregisterUser(userName);
            System.out.println("\n✓ User " + userName + " unregistered successfully!");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        } ///
    }
    
    /**
     * Checks and displays the borrow status for a user.
     * 
     * <p>Shows:
     * <ul>
     *   <li>Whether the user can borrow</li>
     *   <li>Whether the user has overdue items</li>
     *   <li>The user's unpaid fine balance</li>
     * </ul>
     */
    private void checkBorrowStatus() {
        System.out.println("\n--- Check Borrow Status ---");
        System.out.print("User Name: ");
        String userName = scanner.nextLine().trim();
        
        try {
            boolean canBorrow = libraryService.canBorrowLibraryUser(userName, LocalDate.now());
            boolean hasOverdue = libraryService.userHasOverdueBooks(userName, LocalDate.now());
            double fines = libraryService.getUserUnpaidFines(userName);
            
            System.out.println("\n--- Borrow Status for " + userName + " ---");
            System.out.println("Can Borrow: " + (canBorrow ? "YES" : "NO"));
            System.out.println("Has Overdue Items: " + (hasOverdue ? "YES" : "NO"));
            System.out.println("Unpaid Fines: " + String.format("%.2f", fines) + " NIS");
        } catch (Exception e) {
            System.out.println("\n✗ Error: " + e.getMessage());
        }
    } //hello 2
    
    /**
     * Main entry point for the Library Management System menu application.
     * 
     * <p>Creates a new LibraryMenu instance and starts the interactive menu system.
     * 
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        LibraryMenu menu = new LibraryMenu();
        menu.start();
    }
}

