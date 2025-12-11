package com.example.librarymanagementsystem.service;

/**
 * Abstraction for sending emails.
 * 
 * <p>This interface provides a contract for email sending functionality,
 * allowing different implementations (SMTP, mock, fake) to be used
 * interchangeably in the library management system.
 * 
 * <p>Implementations of this interface are used to send:
 * <ul>
 *   <li>Loan confirmation emails</li>
 *   <li>Overdue reminder emails</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see SmtpEmailService
 * @see MockEmailService
 * @see FakeEmailService
 */
public interface EmailService {
    /**
     * Sends an email to the specified recipient.
     * 
     * @param to the recipient's email address, must not be null
     * @param subject the email subject, must not be null
     * @param body the email body content, must not be null
     * @throws jakarta.mail.MessagingException if an error occurs while sending the email
     * @throws NullPointerException if any parameter is null
     */
    void sendEmail(String to, String subject, String body) throws jakarta.mail.MessagingException;
}

