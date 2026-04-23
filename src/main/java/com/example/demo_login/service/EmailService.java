package com.example.demo_login.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;

    @Value("${app.login-url:http://localhost:8080}")
    private String loginUrl;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /** Kiem tra SMTP da duoc cau hinh chua (spring.mail.username phai co gia tri thuc) */
    public boolean isConfigured() {
        return from != null && !from.isBlank();
    }

    /** Gui email HTML voi mat khau random cho user moi */
    public boolean sendNewAccountPassword(String to, String username, String rawPassword) {
        if (!isConfigured()) {
            System.out.println("[EmailService] Chua cau hinh SMTP, bo qua gui email.");
            return false;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject("Thong tin tai khoan moi - Demo Login System");
            helper.setText(buildHtml(username, rawPassword), true);
            mailSender.send(message);
            System.out.println("[EmailService] Gui email thanh cong -> " + to);
            return true;
        } catch (MessagingException | MailException ex) {
            System.err.println("[EmailService] Loi gui email -> " + to + ": " + ex.getMessage());
            return false;
        }
    }

    private String buildHtml(String username, String rawPassword) {
        String html = "<!DOCTYPE html>"
            + "<html lang='vi'><head><meta charset='UTF-8'></head>"
            + "<body style='margin:0;padding:0;background:#f4f6f9;"
            +   "font-family:Segoe UI,Arial,sans-serif;'>"
            + "<table width='100%' cellpadding='0' cellspacing='0'"
            +   " style='background:#f4f6f9;padding:40px 0;'>"
            + "<tr><td align='center'>"
            + "<table width='520' cellpadding='0' cellspacing='0'"
            +   " style='background:#fff;border-radius:12px;"
            +   "box-shadow:0 2px 12px rgba(0,0,0,0.08);overflow:hidden;'>"

            // HEADER
            + "<tr><td style='background:linear-gradient(135deg,#6366f1,#4f46e5);"
            +   "padding:32px 40px;text-align:center;'>"
            + "<h1 style='margin:0;color:#fff;font-size:22px;font-weight:700;'>"
            +   "Demo Login System</h1>"
            + "<p style='margin:6px 0 0;color:rgba(255,255,255,0.85);font-size:13px;'>"
            +   "Thong tin tai khoan moi cua ban</p>"
            + "</td></tr>"

            // BODY
            + "<tr><td style='padding:36px 40px;'>"
            + "<p style='margin:0 0 16px;color:#374151;font-size:15px;'>Xin chao "
            +   "<strong>" + username + "</strong>,</p>"
            + "<p style='margin:0 0 24px;color:#6b7280;font-size:14px;line-height:1.7;'>"
            +   "Tai khoan cua ban da duoc tao thanh cong. Duoi day la thong tin dang nhap:</p>"

            // Credentials box
            + "<table width='100%' cellpadding='0' cellspacing='0'"
            +   " style='background:#f8faff;border:1.5px solid #e0e7ff;"
            +   "border-radius:10px;margin-bottom:24px;'>"
            + "<tr><td style='padding:20px 24px;'>"
            + "<table width='100%' cellpadding='6' cellspacing='0'>"
            + "<tr>"
            +   "<td style='color:#6b7280;font-size:13px;width:140px;'>Ten dang nhap</td>"
            +   "<td style='color:#111827;font-size:14px;font-weight:600;'>" + username + "</td>"
            + "</tr>"
            + "<tr>"
            +   "<td style='color:#6b7280;font-size:13px;"
            +     "border-top:1px solid #e5e7eb;padding-top:12px;'>Mat khau tam thoi</td>"
            +   "<td style='border-top:1px solid #e5e7eb;padding-top:12px;'>"
            +   "<span style='font-family:Courier New,monospace;font-size:18px;"
            +     "font-weight:700;color:#6366f1;letter-spacing:2px;"
            +     "background:#ede9fe;padding:4px 10px;border-radius:6px;'>"
            +     rawPassword + "</span>"
            +   "</td>"
            + "</tr>"
            + "</table></td></tr></table>"

            // Warning
            + "<table width='100%' cellpadding='0' cellspacing='0'"
            +   " style='background:#fffbeb;border:1px solid #fde68a;"
            +   "border-radius:8px;margin-bottom:24px;'>"
            + "<tr><td style='padding:14px 18px;color:#92400e;font-size:13px;line-height:1.6;'>"
            +   "&#9888; <strong>Luu y:</strong> Vui long doi mat khau ngay sau khi dang nhap "
            +   "lan dau de bao mat tai khoan."
            + "</td></tr></table>"

            + "<div style='text-align:center;margin-bottom:24px;'>"
            + "<a href='" + loginUrl + "' style='display:inline-block;background:#4f46e5;color:#ffffff;"
            +   "text-decoration:none;padding:12px 20px;border-radius:8px;font-size:14px;font-weight:600;'>"
            +   "Dang nhap ngay"
            + "</a>"
            + "</div>"

            + "<p style='margin:0;color:#9ca3af;font-size:12px;'>"
            +   "Neu ban khong yeu cau tao tai khoan nay, vui long lien he quan tri vien.</p>"
            + "</td></tr>"

            // FOOTER
            + "<tr><td style='background:#f9fafb;border-top:1px solid #e5e7eb;"
            +   "padding:18px 40px;text-align:center;'>"
            + "<p style='margin:0;color:#9ca3af;font-size:12px;'>"
            +   "&copy; 2025 Demo Login System &mdash; Email tu dong, vui long khong reply.</p>"
            + "</td></tr>"

            + "</table></td></tr></table>"
            + "</body></html>";
        return html;
    }
}
