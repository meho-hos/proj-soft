package com.example.librarymanagementsystem.app;

import com.example.librarymanagementsystem.domain.LibraryUser;
import com.example.librarymanagementsystem.service.EmailService;
import com.example.librarymanagementsystem.service.LibraryService;
import com.example.librarymanagementsystem.service.SmtpEmailService;
import jakarta.mail.MessagingException;

import java.time.LocalDate;

public class Main {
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
