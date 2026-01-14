package com.example.notifications_service.listener;

import com.example.notifications_service.dao.BorrowingConfirmation;
import com.example.notifications_service.dao.ExpiredBorrowingConfirmation;
import com.example.notifications_service.dao.PaymentConfirmation;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.Credentials;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.UserCredentials;
import io.nayuki.qrcodegen.QrCode;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import java.util.Properties;

@Slf4j
@Component
public class EmailSender {
    @Value("${google.api.email-from}")
    private String EMAIL_FROM;

    private String EMAIL_TO = "";

    @Value("${google.api.client-id}")
    private String clientId;

    @Value("${google.api.client-secret}")
    private String clientSecret;

    @Value("${google.api.refresh-token}")
    private String refreshToken;

    private static BufferedImage toImage(QrCode qr, int scale, int border) {
        return toImage(qr, scale, border, 0xFFFFFF, 0x000000);
    }

    private static BufferedImage toImage(QrCode qr, int scale, int border, int lightColor, int darkColor) {
        Objects.requireNonNull(qr);
        if (scale <= 0 || border < 0)
            throw new IllegalArgumentException("Value out of range");
        if (border > Integer.MAX_VALUE / 2 || qr.size + border * 2L > Integer.MAX_VALUE / scale)
            throw new IllegalArgumentException("Scale or border too large");

        BufferedImage result = new BufferedImage((qr.size + border * 2) * scale, (qr.size + border * 2) * scale, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < result.getHeight(); y++) {
            for (int x = 0; x < result.getWidth(); x++) {
                boolean color = qr.getModule(x / scale - border, y / scale - border);
                result.setRGB(x, y, color ? darkColor : lightColor);
            }
        }
        return result;
    }

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void receive(PaymentConfirmation paymentConfirmation) throws MessagingException, IOException {
        String QRCodePayload = paymentConfirmation.toString();
        this.EMAIL_TO = paymentConfirmation.getEmail();
        QrCode.Ecc errCorLvl = QrCode.Ecc.LOW;

        QrCode qr = QrCode.encodeText(QRCodePayload, errCorLvl);
        BufferedImage img = toImage(qr, 10, 4);
        File imgFile = new File("payment.png");
        ImageIO.write(img, "png", imgFile);

        this.EMAIL_TO = "alexpogan2003@gmail.com";
        Properties props = new Properties();
        props.setProperty("mail.transport.protocol", "smtp");
        props.setProperty("mail.smtp.host", "smtp.gmail.com");
        props.setProperty("mail.smtp.auth", "true");
        props.setProperty("mail.smtp.port", "587");
        props.setProperty("mail.smtp.starttls.enable", "true");
        props.setProperty("mail.smtp.starttls.required", "true");
        props.setProperty("mail.smtp.auth.mechanisms", "XOAUTH2");

        Session currentSession = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                try {
                    return new PasswordAuthentication(EMAIL_FROM, refreshAccessToken(refreshToken));
                } catch (IOException e) {
                    return null;
                }
            }
        });

        Message message = new MimeMessage(currentSession);
        message.setFrom(new InternetAddress(EMAIL_FROM));
        message.setRecipients(MimeMessage.RecipientType.TO, InternetAddress.parse(EMAIL_TO));
        message.setSubject("Payment Confirmation");

        String body =
                "<p> Your payment has been successful. Here is your confirmation QR code necessary to show to the librarian.</p>"+
                "<img src='cid:image1'></img>";

        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(body, "text/html; charset=utf-8");

        MimeBodyPart imagePart = new MimeBodyPart();
        imagePart.attachFile(imgFile);
        imagePart.setContentID("<image1>");
        imagePart.setDisposition(MimeBodyPart.INLINE);

        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(htmlPart);
        multipart.addBodyPart(imagePart);

        message.setContent(multipart);
        Transport.send(message);
    }

    @RabbitListener(queues = "${rabbitmq.borrow-queue.name}")
    public void receive(BorrowingConfirmation paymentConfirmation) throws MessagingException, IOException {
        String QRCodePayload = paymentConfirmation.toString();
        this.EMAIL_TO = paymentConfirmation.getEmail();
        QrCode.Ecc errCorLvl = QrCode.Ecc.LOW;

        QrCode qr = QrCode.encodeText(QRCodePayload, errCorLvl);
        BufferedImage img = toImage(qr, 10, 4);
        File imgFile = new File("payment.png");
        ImageIO.write(img, "png", imgFile);

        this.EMAIL_TO = "alexpogan2003@gmail.com";
        Properties props = new Properties();
        props.setProperty("mail.transport.protocol", "smtp");
        props.setProperty("mail.smtp.host", "smtp.gmail.com");
        props.setProperty("mail.smtp.auth", "true");
        props.setProperty("mail.smtp.port", "587");
        props.setProperty("mail.smtp.starttls.enable", "true");
        props.setProperty("mail.smtp.starttls.required", "true");
        props.setProperty("mail.smtp.auth.mechanisms", "XOAUTH2");

        Session currentSession = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                try {
                    return new PasswordAuthentication(EMAIL_FROM, refreshAccessToken(refreshToken));
                } catch (IOException e) {
                    return null;
                }
            }
        });

        Message message = new MimeMessage(currentSession);
        message.setFrom(new InternetAddress(EMAIL_FROM));
        message.setRecipients(MimeMessage.RecipientType.TO, InternetAddress.parse(EMAIL_TO));
        message.setSubject("Payment Confirmation");

        String body =
                "<p> Your payment has been successful. Here is your confirmation QR code necessary to show to the librarian.</p>"+
                        "<img src='cid:image1'></img>";

        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(body, "text/html; charset=utf-8");

        MimeBodyPart imagePart = new MimeBodyPart();
        imagePart.attachFile(imgFile);
        imagePart.setContentID("<image1>");
        imagePart.setDisposition(MimeBodyPart.INLINE);

        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(htmlPart);
        multipart.addBodyPart(imagePart);

        message.setContent(multipart);
        Transport.send(message);
    }

    @RabbitListener(queues = "${rabbitmq.expiration-queue.name}")
    public void receive(ExpiredBorrowingConfirmation expiredBorrowingConfirmation) throws MessagingException, IOException {
        String QRCodePayload = expiredBorrowingConfirmation.toString();
        this.EMAIL_TO = expiredBorrowingConfirmation.getEmail();
        QrCode.Ecc errCorLvl = QrCode.Ecc.LOW;

        QrCode qr = QrCode.encodeText(QRCodePayload, errCorLvl);
        BufferedImage img = toImage(qr, 10, 4);
        File imgFile = new File("payment.png");
        ImageIO.write(img, "png", imgFile);

        this.EMAIL_TO = "alexpogan2003@gmail.com";
        Properties props = new Properties();
        props.setProperty("mail.transport.protocol", "smtp");
        props.setProperty("mail.smtp.host", "smtp.gmail.com");
        props.setProperty("mail.smtp.auth", "true");
        props.setProperty("mail.smtp.port", "587");
        props.setProperty("mail.smtp.starttls.enable", "true");
        props.setProperty("mail.smtp.starttls.required", "true");
        props.setProperty("mail.smtp.auth.mechanisms", "XOAUTH2");

        Session currentSession = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                try {
                    return new PasswordAuthentication(EMAIL_FROM, refreshAccessToken(refreshToken));
                } catch (IOException e) {
                    return null;
                }
            }
        });

        Message message = new MimeMessage(currentSession);
        message.setFrom(new InternetAddress(EMAIL_FROM));
        message.setRecipients(MimeMessage.RecipientType.TO, InternetAddress.parse(EMAIL_TO));
        message.setSubject("Payment Confirmation");

        String body =
                "<p> Your borrowing time has expired! </p>"+
                        "<img src='cid:image1'></img>";

        MimeBodyPart htmlPart = new MimeBodyPart();
        htmlPart.setContent(body, "text/html; charset=utf-8");

        MimeBodyPart imagePart = new MimeBodyPart();
        imagePart.attachFile(imgFile);
        imagePart.setContentID("<image1>");
        imagePart.setDisposition(MimeBodyPart.INLINE);

        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(htmlPart);
        multipart.addBodyPart(imagePart);

        message.setContent(multipart);
        Transport.send(message);
    }

    public String refreshAccessToken(String refreshToken) throws IOException {
        UserCredentials userCredentials = UserCredentials.newBuilder()
                .setRefreshToken(refreshToken)
                .setClientId(clientId)
                .setClientSecret(clientSecret)
                .build();

        AccessToken token = userCredentials.refreshAccessToken();
        return token.getTokenValue();
    }
}
