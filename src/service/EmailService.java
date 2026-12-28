package service;

import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailService {

    private final String senderEmail;
    private final String appPassword;

    // Constructor
    public EmailService() {

        senderEmail = System.getenv("GMAIL_EMAIL");
        appPassword = System.getenv("GMAIL_APP_PASSWORD");

        if (senderEmail == null || senderEmail.isBlank()
                || appPassword == null || appPassword.isBlank()) {

            throw new IllegalStateException(
                    "Gmail credentials are missing! " +
                            "Please configure GMAIL_EMAIL and GMAIL_APP_PASSWORD."
            );
        }
    }


    // ==========================================
    // SEND EMAIL
    // ==========================================

    public void sendEmail(
            String recipient,
            String subject,
            String messageText) throws MessagingException {

        // Validate recipient
        if (recipient == null || recipient.isBlank()
                || !recipient.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Invalid recipient email address!"
            );
        }

        // Validate subject
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException(
                    "Email subject cannot be empty!"
            );
        }

        // Validate message
        if (messageText == null || messageText.isBlank()) {
            throw new IllegalArgumentException(
                    "Email message cannot be empty!"
            );
        }

        // Gmail SMTP settings
        Properties properties = new Properties();

        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        // Create Gmail session
        Session session = Session.getInstance(
                properties,
                new Authenticator() {

                    @Override
                    protected PasswordAuthentication
                    getPasswordAuthentication() {

                        return new PasswordAuthentication(
                                senderEmail,
                                appPassword
                        );
                    }
                }
        );

        // Create email
        Message email = new MimeMessage(session);

        email.setFrom(new InternetAddress(senderEmail));

        email.setRecipient(
                Message.RecipientType.TO,
                new InternetAddress(recipient)
        );

        email.setSubject(subject);

        // Send plain text email
        email.setText(messageText);

        // Send email
        Transport.send(email);
    }


    // ==========================================
    // SEND DEPOSIT EMAIL
    // ==========================================

    public void sendDepositEmail(
            String recipient,
            String customerName,
            String amount) throws MessagingException {

        String subject = "Deposit Successful";

        String message =
                "Dear " + customerName + ",\n\n" +
                        "Your deposit was successful!\n\n" +
                        "Amount deposited: R" + amount + "\n\n" +
                        "Thank you for banking with us.";

        sendEmail(recipient, subject, message);
    }


    // ==========================================
    // SEND WITHDRAWAL EMAIL
    // ==========================================

    public void sendWithdrawalEmail(
            String recipient,
            String customerName,
            String amount) throws MessagingException {

        String subject = "Withdrawal Successful";

        String message =
                "Dear " + customerName + ",\n\n" +
                        "Your withdrawal was successful!\n\n" +
                        "Amount withdrawn: R" + amount + "\n\n" +
                        "Thank you for banking with us.";

        sendEmail(recipient, subject, message);
    }


    // ==========================================
    // SEND WELCOME EMAIL
    // ==========================================

    public void sendWelcomeEmail(
            String recipient,
            String customerName) throws MessagingException {

        String subject = "Welcome to Ledi Bank!";

        String message =
                "Dear " + customerName + ",\n\n" +
                        "Welcome to our banking application!\n\n" +
                        "Your registration was successful.\n\n" +
                        "Thank you for choosing us.";

        sendEmail(recipient, subject, message);
    }
}
