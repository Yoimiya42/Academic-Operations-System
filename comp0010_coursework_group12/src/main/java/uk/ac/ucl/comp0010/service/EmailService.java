package uk.ac.ucl.comp0010.service;

import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Service class for handling email operations.
 * This service provides methods to send simple text-based emails using
 *   the configured JavaMailSender.
 *
 * @author Tianyi
 */
@Service
public class EmailService {
  private final JavaMailSender javaMailSender;

  /**
   * Constructs an instance of EmailService.
   *
   * @param javaMailSender the Spring mail sender used to send emails
   */
  public EmailService(JavaMailSender javaMailSender) {
    this.javaMailSender = javaMailSender;
  }

  /**
   * Sends a simple email to the specified recipient.
   * This method validates the recipient address. If the address is null or empty,
   *   the sending process is skipped. Exceptions during sending are caught and logged.
   *
   * @param to      the email address of the recipient
   * @param subject the subject line of the email
   * @param text    the body text content of the email
   */
  public void sendSimpleMail(String to, String subject, String text) {
    // recipient cannot be null
    if (to == null || to.trim().isEmpty()) {
      System.out.println("Fail to send email: Recipient cannot be null.");
      return;
    }

    try {
      SimpleMailMessage message = new SimpleMailMessage();

      message.setTo(to.trim());
      message.setSubject(subject);
      message.setText(text);

      javaMailSender.send(message);
      System.out.println("Successfully send email to " + to);
    } catch (MailException e) {
      System.err.println("Fail to send email to " + to + " " + e.getMessage());
    }
  }
}
