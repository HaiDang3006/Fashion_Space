package org.example.Fashion_Store.Sevice;


import jakarta.mail.*;
import jakarta.mail.internet.MimeMessage;

import jakarta.mail.internet.InternetAddress;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;


import java.util.*;


@Service
public class OtpService {



    public String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 100000); // Tạo 6 số ngẫu nhiên
    }



    public void sendOtpEmail(String recipient, String otp) {
        Properties pro = new Properties();
        pro.put("mail.smtp.auth", true);
        pro.put("mail.smtp.starttls.enable", "true");
        pro.put("mail.smtp.host", "smtp.gmail.com");
        pro.put("mail.smtp.port", "587");
        String Email = "firejack947@gmail.com";
        String Pass = "qhtgxawgypqywomh";

        Session session = Session.getInstance( pro, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(Email, Pass);
            }
        });

        try {
            Message myMessage = new MimeMessage(session);
            myMessage.setFrom(new InternetAddress(Email));
            myMessage.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipient));
            myMessage.setSubject("Mã OTP xác nhận đặt lại mật khẩu");
            myMessage.setText("Mã OTP của bạn là: " + otp);
            Transport.send(myMessage);
            System.out.println("Email đã gửi thành công: " + otp);
        } catch (Exception e) {
            System.out.println("Gửi email thất bại: " + e.getMessage());
        }
    }

    public String getCookieValue(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals(name)) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}

