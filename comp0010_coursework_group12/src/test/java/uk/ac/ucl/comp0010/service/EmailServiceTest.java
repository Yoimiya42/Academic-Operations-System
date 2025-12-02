package uk.ac.ucl.comp0010.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {
  @Mock
  private JavaMailSender javaMailSender;

  @InjectMocks
  private EmailService emailService;

  private static final String RECIPIENT = "example@outlook.com";
  private static final String SUBJECT = "Average Grade";
  private static final String BODY = "Average Grade is 85";

  @Test
  void testSendSimpleEmail_SuccessAndContentValidation() {
    ArgumentCaptor<SimpleMailMessage> messageArgumentCaptor = ArgumentCaptor
        .forClass(SimpleMailMessage.class);

    emailService.sendSimpleMail(RECIPIENT, SUBJECT, BODY);

    verify(javaMailSender, times(1)).send(messageArgumentCaptor.capture());

    SimpleMailMessage capturedMessage = messageArgumentCaptor.getValue();

    assertEquals(1, capturedMessage.getTo().length, "RECIPIENT length should be 1");

    assertEquals(RECIPIENT, capturedMessage.getTo()[0], "RECIPIENT wrong.");

    assertEquals(SUBJECT, capturedMessage.getSubject(), "SUBJECT wrong.");

    assertEquals(BODY, capturedMessage.getText(), "BODY wrong.");

  }

  @Test
  void testSendSimpleEmail_SenderFail() {
    doThrow(new MailSendException("SMTP connection failed.")).when(javaMailSender)
        .send(any(SimpleMailMessage.class));

    emailService.sendSimpleMail(RECIPIENT, SUBJECT, BODY);

    verify(javaMailSender, times(1)).send(any(SimpleMailMessage.class));

  }

  @Test
  void testSendSimpleEmail_WithNullRecipient() {
    emailService.sendSimpleMail(null, SUBJECT, BODY);

    verify(javaMailSender, never()).send(any(SimpleMailMessage.class));
  }
}
