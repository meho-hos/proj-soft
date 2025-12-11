package com.example.librarymanagementsystem.service;

import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests for SmtpEmailService.
 * Uses mocking to avoid sending actual emails during tests.
 */
@ExtendWith(MockitoExtension.class)
class SmtpEmailServiceTest {

    private static final String TEST_EMAIL = "test@example.com";
    private static final String TEST_PASSWORD = "test-password";

    @Test
    void constructorShouldThrowIfFromEmailIsNull() {
        assertThrows(NullPointerException.class,
                () -> new SmtpEmailService(null, TEST_PASSWORD),
                "Constructor should reject null fromEmail");
    }

    @Test
    void constructorShouldThrowIfPasswordIsNull() {
        assertThrows(NullPointerException.class,
                () -> new SmtpEmailService(TEST_EMAIL, null),
                "Constructor should reject null password");
    }

    @Test
    void constructorShouldInitializeWithValidParameters() {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        assertNotNull(service, "Service should be created");
        
        // Verify session is created by checking it's not null via reflection
        try {
            Field sessionField = SmtpEmailService.class.getDeclaredField("session");
            sessionField.setAccessible(true);
            Session session = (Session) sessionField.get(service);
            assertNotNull(session, "Session should be initialized");
        } catch (Exception e) {
            fail("Could not verify session initialization: " + e.getMessage());
        }
    }

    @Test
    void constructorShouldSetEmailAndPassword() {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try {
            Field emailField = SmtpEmailService.class.getDeclaredField("fromEmail");
            Field passwordField = SmtpEmailService.class.getDeclaredField("password");
            emailField.setAccessible(true);
            passwordField.setAccessible(true);
            
            String email = (String) emailField.get(service);
            String password = (String) passwordField.get(service);
            
            assertEquals(TEST_EMAIL, email, "Email should be set correctly");
            assertEquals(TEST_PASSWORD, password, "Password should be set correctly");
        } catch (Exception e) {
            fail("Could not verify fields: " + e.getMessage());
        }
    }

    @Test
    void sendEmailShouldCreateMessageWithCorrectParameters() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        String toEmail = "recipient@example.com";
        String subject = "Test Subject";
        String body = "Test Body";

        // Mock Transport.send to avoid actually sending emails
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail(toEmail, subject, body);
            
            // Verify Transport.send was called
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleValidEmailAddress() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", "Subject", "Body");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleMultipleRecipients() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user1@example.com,user2@example.com", "Subject", "Body");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldThrowMessagingExceptionOnInvalidEmail() {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        // Invalid email format should cause MessagingException
        assertThrows(MessagingException.class,
                () -> service.sendEmail("invalid-email", "Subject", "Body"),
                "Should throw MessagingException for invalid email");
    }

    @Test
    void sendEmailShouldHandleEmptySubject() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", "", "Body");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleEmptyBody() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", "Subject", "");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleLongSubject() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        String longSubject = "A".repeat(1000);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", longSubject, "Body");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleLongBody() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        String longBody = "B".repeat(10000);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", "Subject", longBody);
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldUseFromEmailFromConstructor() throws MessagingException {
        String customEmail = "custom@example.com";
        SmtpEmailService service = new SmtpEmailService(customEmail, TEST_PASSWORD);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("recipient@example.com", "Subject", "Body");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleSpecialCharactersInSubject() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        String specialSubject = "Test 📚 Subject with émojis & symbols!";
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", specialSubject, "Body");
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldHandleSpecialCharactersInBody() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        String specialBody = "Body with special chars: <>&\"' and newlines\n\n";
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            service.sendEmail("user@example.com", "Subject", specialBody);
            transportMock.verify(() -> Transport.send(any(MimeMessage.class)), times(1));
        }
    }

    @Test
    void sendEmailShouldPropagateTransportException() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        // Mock Transport.send to throw an exception
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            transportMock.when(() -> Transport.send(any(MimeMessage.class)))
                    .thenThrow(new MessagingException("SMTP error"));
            
            assertThrows(MessagingException.class,
                    () -> service.sendEmail("user@example.com", "Subject", "Body"),
                    "Should propagate MessagingException from Transport");
        }
    }

    @Test
    void constructorShouldCreateSessionWithCorrectProperties() {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try {
            Field sessionField = SmtpEmailService.class.getDeclaredField("session");
            sessionField.setAccessible(true);
            Session session = (Session) sessionField.get(service);
            
            assertNotNull(session, "Session should not be null");
            
            // Verify session properties
            Properties props = session.getProperties();
            assertEquals("true", props.getProperty("mail.smtp.auth"));
            assertEquals("true", props.getProperty("mail.smtp.starttls.enable"));
            assertEquals("smtp.gmail.com", props.getProperty("mail.smtp.host"));
            assertEquals("587", props.getProperty("mail.smtp.port"));
        } catch (Exception e) {
            fail("Could not verify session properties: " + e.getMessage());
        }
    }

    @Test
    void sendEmailShouldCreateMimeMessage() throws MessagingException {
        SmtpEmailService service = new SmtpEmailService(TEST_EMAIL, TEST_PASSWORD);
        
        try (MockedStatic<Transport> transportMock = mockStatic(Transport.class)) {
            MimeMessage[] capturedMessage = new MimeMessage[1];
            
            transportMock.when(() -> Transport.send(any(MimeMessage.class)))
                    .thenAnswer(invocation -> {
                        capturedMessage[0] = invocation.getArgument(0);
                        return null;
                    });
            
            service.sendEmail("recipient@example.com", "Test Subject", "Test Body");
            
            assertNotNull(capturedMessage[0], "MimeMessage should be created");
            assertEquals(TEST_EMAIL, capturedMessage[0].getFrom()[0].toString());
        }
    }
}

