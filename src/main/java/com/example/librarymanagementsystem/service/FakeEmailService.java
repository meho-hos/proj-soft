package com.example.librarymanagementsystem.service;

/**
 * A fake email service implementation for testing purposes.
 * 
 * <p>This implementation stores only the last sent message, making it
 * useful for simple tests that only need to verify the most recent email.
 * 
 * <p>Unlike {@link MockEmailService}, this service only retains the last
 * message, not all messages. Use this when you only need to check the
 * most recent email sent.
 * 
 * @author Library Management System
 * @version 1.0
 * @see EmailService
 * @see MockEmailService
 */
public class FakeEmailService implements EmailService {
    
    /** The last email message that was sent (subject and body combined). */
    private String lastSentMessage;

    /**
     * Records the email message by storing the subject and body.
     * 
     * <p>This method does not actually send an email. It stores the
     * subject and body combined as a single string for later inspection.
     * 
     * @param to the recipient's email address (not stored)
     * @param subject the email subject
     * @param body the email body
     */
    @Override
    public void sendEmail(String to, String subject, String body) {
        lastSentMessage = subject + "\n" + body;
    }

    /**
     * Returns the last sent message (subject and body combined).
     * 
     * @return the last sent message, or null if no message has been sent
     */
    public String getLastSentMessage() {
        return lastSentMessage;
    }
}
