package com.example.librarymanagementsystem.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Simple mock email server that records sent messages in memory.
 * 
 * <p>This implementation is designed for unit testing. Instead of sending
 * actual emails, it stores all sent messages in memory, allowing tests
 * to verify that emails were sent with the correct content.
 * 
 * <p>Use this in unit tests instead of real SMTP to avoid:
 * <ul>
 *   <li>Sending actual emails during testing</li>
 *   <li>Dependencies on external email servers</li>
 *   <li>Slow test execution</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see EmailService
 */
public class MockEmailService implements EmailService {

    /**
     * Represents an email message that was "sent" by the mock service.
     * 
     * <p>This class stores the recipient, subject, and body of an email
     * for later inspection in tests.
     */
    public static class EmailMessage {
        /** The recipient's email address. */
        private final String to;
        
        /** The email subject. */
        private final String subject;
        
        /** The email body content. */
        private final String body;

        /**
         * Constructs a new EmailMessage with the specified details.
         * 
         * @param to the recipient's email address, must not be null
         * @param subject the email subject, must not be null
         * @param body the email body, must not be null
         * @throws NullPointerException if any parameter is null
         */
        public EmailMessage(String to, String subject, String body) {
            this.to = Objects.requireNonNull(to, "to must not be null");
            this.subject = Objects.requireNonNull(subject, "subject must not be null");
            this.body = Objects.requireNonNull(body, "body must not be null");
        }

        /**
         * Returns the recipient's email address.
         * 
         * @return the recipient email address
         */
        public String getTo() {
            return to;
        }

        /**
         * Returns the email subject.
         * 
         * @return the email subject
         */
        public String getSubject() {
            return subject;
        }

        /**
         * Returns the email body content.
         * 
         * @return the email body
         */
        public String getBody() {
            return body;
        }
    }

    /** The list of all messages that have been "sent" (stored in memory). */
    private final List<EmailMessage> sentMessages = new ArrayList<>();

    /**
     * Records an email message in memory instead of sending it.
     * 
     * <p>This method does not actually send an email. It stores the message
     * details in memory for later inspection via {@link #getSentMessages()}.
     * 
     * @param to the recipient's email address, must not be null
     * @param subject the email subject, must not be null
     * @param body the email body, must not be null
     * @throws NullPointerException if any parameter is null
     */
    @Override
    public void sendEmail(String to, String subject, String body) {
        sentMessages.add(new EmailMessage(to, subject, body));
    }

    /**
     * Returns an unmodifiable list of all messages that have been "sent".
     * 
     * <p>This method is useful in tests to verify that emails were sent
     * with the expected content.
     * 
     * @return an unmodifiable list of all sent messages
     */
    public List<EmailMessage> getSentMessages() {
        return Collections.unmodifiableList(sentMessages);
    }

    /**
     * Clears all recorded messages from memory.
     * 
     * <p>This method is useful for resetting the mock service between tests.
     */
    public void clear() {
        sentMessages.clear();
    }
}
