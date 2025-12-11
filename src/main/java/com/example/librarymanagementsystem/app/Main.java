package com.example.librarymanagementsystem.app;

import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.service.EmailService;
import com.example.librarymanagementsystem.service.LibraryService;
import com.example.librarymanagementsystem.service.SmtpEmailService;
import jakarta.mail.MessagingException;

import java.time.LocalDate;

/**
 * Main application entry point for testing library operations.
 * 
 * <p>This class demonstrates the library management system functionality
 * by creating sample data and performing various operations such as:
 * <ul>
 *   <li>Adding books and CDs</li>
 *   <li>Borrowing items</li>
 *   <li>Calculating fines</li>
 *   <li>Sending overdue reminders</li>
 * </ul>
 * 
 * <p><strong>Note:</strong> This is a demonstration/test class.
 * For the interactive menu system, use {@link com.example.librarymanagementsystem.LibraryMenu}.
 * 
 * <p><strong>Email Configuration:</strong> This class requires email credentials
 * to be set via environment variables:
 * <ul>
 *   <li>LIBRARY_EMAIL - the email address to send from</li>
 *   <li>LIBRARY_EMAIL_PASSWORD - the app password for authentication</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see com.example.librarymanagementsystem.LibraryMenu
 */
public class Main {
    /**
     * Main method that demonstrates library system operations.
     * 
     * <p>This method:
     * <ol>
     *   <li>Reads email credentials from environment variables</li>
     *   <li>Creates the library service with email functionality</li>
     *   <li>Logs in as administrator</li>
     *   <li>Adds sample books and CDs</li>
     *   <li>Creates a test user</li>
     *   <li>Borrows items (with past dates to create overdue scenarios)</li>
     *   <li>Updates fines</li>
     *   <li>Sends overdue reminders</li>
     * </ol>
     * 
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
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
        
        // Validate credentials are provided
        if (fromEmail == null || fromEmail.isEmpty() || appPassword == null || appPassword.isEmpty()) {
            System.err.println("Error: Email credentials not configured!");
            System.err.println("Please set LIBRARY_EMAIL and LIBRARY_EMAIL_PASSWORD environment variables");
            System.err.println("Example: export LIBRARY_EMAIL=your-email@gmail.com");
            // This is just an example string in an error message, not an actual password
            System.err.println("         export LIBRARY_EMAIL_PASSWORD=your-app-password"); // NOSONAR
            System.exit(1);
        }

        EmailService emailService = new SmtpEmailService(fromEmail, appPassword);
        LibraryService libraryService = new LibraryService(emailService);

        libraryService.login("hods", "123");

        libraryService.addBook("Clean Code", "Robert C. Martin", "9780132350884");
        libraryService.addCD("CD-001", "Thriller", "Michael Jackson");
        LibraryUser user = new LibraryUser("HOS", "h.badran456@gmail.com");
        LibraryService.addUser(user);
        try {
            libraryService.borrowBook("HOS", "9780132350884", LocalDate.now().minusDays(32));
            libraryService.borrowCD("HOS", "CD-001", LocalDate.now().minusDays(33));

            libraryService.updateFines(LocalDate.now());

            libraryService.sendOverdueReminders(LocalDate.now());

            System.out.println("✅ Overdue reminder sent to h.badran456@gmail.com");
        } catch (MessagingException e) {
            System.err.println("❌ Failed to send overdue reminder: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
