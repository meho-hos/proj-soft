package com.example.librarymanagementsystem.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Objects;
import java.util.Properties;

public class SmtpEmailService implements EmailService {

    private final String fromEmail;
    private final String password;
    private final Session session;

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
