package com.example.notifications_service;

import com.example.notifications_service.config.RabbitMQConfig;
import com.example.notifications_service.dao.Book;
import com.example.notifications_service.dao.BorrowingConfirmation;
import com.example.notifications_service.dao.ExpiredBorrowingConfirmation;
import com.example.notifications_service.dao.PaymentConfirmation;
import com.example.notifications_service.listener.EmailSender;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javax.imageio.ImageIO;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@SpringBootTest
class EmailSenderTest {

	@MockitoBean
	private Transport transport;

	@MockitoBean
	private EmailSender emailSender;

	private MockedStatic<ImageIO> imageIOMock;

	@BeforeEach
	void setup() throws MessagingException {
		// Mock Transport.send
		doNothing().when(transport).send(any(MimeMessage.class));

		// Mock ImageIO.write
		imageIOMock = mockStatic(ImageIO.class);
		imageIOMock.when(() -> ImageIO.write((RenderedImage) any(BufferedImage.class), (String) any(String.class), (ImageOutputStream) any()))
				.thenReturn(true);
	}

	@Test
	void testPaymentConfirmationListener() throws Exception {
		PaymentConfirmation payment = new PaymentConfirmation(
				"user1@example.com",
				"John Doe",
				List.of(
						new Book(1L, "Book 1", 10.0, 5, "Author 1", "cover1.png"),
						new Book(2L, "Book 2", 15.0, 3, "Author 2", "cover2.png")
				)
		);

		emailSender.receive(payment);

		// Capture the MimeMessage sent
		ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
		verify(transport, times(1)).send(captor.capture());

		MimeMessage message = captor.getValue();
		assertEquals("Payment Confirmation", message.getSubject());
		assertEquals("user1@example.com", message.getAllRecipients()[0].toString());
	}

	@Test
	void testBorrowingConfirmationListener() throws Exception {
		BorrowingConfirmation borrow = new BorrowingConfirmation(
				"user2@example.com",
				"Jane Smith",
				List.of(
						new Book(3L, "Book A", 12.0, 2, "Author A", "coverA.png"),
						new Book(4L, "Book B", 8.0, 4, "Author B", "coverB.png")
				),
				LocalDate.now()
		);

		emailSender.receive(borrow);

		ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
		verify(transport, times(1)).send(captor.capture());

		MimeMessage message = captor.getValue();
		assertEquals("Payment Confirmation", message.getSubject());
		assertEquals("user2@example.com", message.getAllRecipients()[0].toString());
	}

	@Test
	void testExpiredBorrowingConfirmationListener() throws Exception {
		ExpiredBorrowingConfirmation expired = new ExpiredBorrowingConfirmation(
				"user3@example.com",
				"Alice Johnson",
				List.of(
						new Book(5L, "Book X", 9.0, 1, "Author X", "coverX.png"),
						new Book(6L, "Book Y", 11.0, 2, "Author Y", "coverY.png")
				)
		);

		emailSender.receive(expired);

		ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
		verify(transport, times(1)).send(captor.capture());

		MimeMessage message = captor.getValue();
		assertEquals("Payment Confirmation", message.getSubject());
		assertEquals("user3@example.com", message.getAllRecipients()[0].toString());
	}
}
