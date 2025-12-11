package com.example.librarymanagementsystem.service;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Objects;
import java.util.Properties;

/**
 * SMTP email service implementation that sends real emails via Gmail SMTP.
 * 
 * <p>This implementation uses Jakarta Mail API to send emails through Gmail's
 * SMTP server. It requires valid email credentials (email address and app password)
 * to be provided via the constructor.
 * 
 * <p><strong>Security Note:</strong> Credentials should be provided via environment
 * variables or system properties, never hardcoded in source code.
 * 
 * <p>Configuration:
 * <ul>
 *   <li>SMTP Host: smtp.gmail.com</li>
 *   <li>SMTP Port: 587</li>
 *   <li>Authentication: Required</li>
 *   <li>TLS: Enabled</li>
 * </ul>
 * 
 * @author Library Management System
 * @version 1.0
 * @see EmailService
 */
public class SmtpEmailService implements EmailService {

    /** The email address to send emails from. */
    private final String fromEmail;
    
    /** The password (app password) for authentication. */
    private final String password;
    
    /** The SMTP session for sending emails. */
    private final Session session;

    /**
     * Constructs a new SmtpEmailService with the specified credentials.
     * 
     * <p>The service is configured to use Gmail's SMTP server with TLS encryption.
     * 
     * @param fromEmail the email address to send from, must not be null
     * @param password the app password for authentication, must not be null
     * @throws NullPointerException if fromEmail or password is null
     */
    public SmtpEmailService(String fromEmail, String password) {
        this.fromEmail = Objects.requireNonNull(fromEmail, "fromEmail must not be null");
        this.password = Objects.requireNonNull(password, "password must not be null");
        
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Use constructor parameters instead of hardcoded values
        final String email = this.fromEmail;
        final String pass = this.password;
        
        session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(email, pass);
            }
        });
    }

    /**
     * Sends an email to the specified recipient.
     * 
     * <p>This method creates a MIME message, sets the sender, recipient, subject,
     * and body, then sends it via SMTP.
     * 
     * @param toEmail the recipient's email address, must not be null
     * @param subject the email subject, must not be null
     * @param body the email body content, must not be null
     * @throws MessagingException if an error occurs while creating or sending the email
     * @throws NullPointerException if any parameter is null
     */
    @Override
    public void sendEmail(String toEmail, String subject, String body) throws MessagingException {
        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(fromEmail));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
        message.setSubject(subject);
        message.setText(body);

        Transport.send(message);
        System.out.println("✅ Email sent successfully to " + toEmail);
    }
}
