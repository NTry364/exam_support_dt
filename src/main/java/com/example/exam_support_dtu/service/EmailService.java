package com.example.exam_support_dtu.service;

import com.example.exam_support_dtu.entity.EmailLog;
import com.example.exam_support_dtu.entity.EmailTemplate;
import com.example.exam_support_dtu.repository.EmailLogRepository;
import com.example.exam_support_dtu.repository.EmailTemplateRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;

@Service
public class EmailService {

    private final EmailTemplateRepository emailTemplateRepository;
    private final AsyncEmailSender asyncEmailSender;

    public EmailService(EmailTemplateRepository emailTemplateRepository, AsyncEmailSender asyncEmailSender) {
        this.emailTemplateRepository = emailTemplateRepository;
        this.asyncEmailSender = asyncEmailSender;
    }

    /**
     * Hàm gửi email cơ bản với định dạng HTML.
     *
     * @param toEmail Email người nhận
     * @param subject Tiêu đề email
     * @param body    Nội dung email (có thể chứa HTML)
     */

    public void sendHtmlEmail(String toEmail, String subject, String body) throws MessagingException {
        sendHtmlEmail(toEmail, subject, body, null);
    }

    public void sendHtmlEmail(String toEmail, String subject, String body, Long templateId) {
        asyncEmailSender.sendHtmlEmailAsync(toEmail, subject, body, templateId);
    }

    public boolean sendEmailUsingTemplate(String toEmail, String templateCode, Map<String, String> variables) {
        try {
            // 1. Tìm template theo mã Code (VD: "OTP_REGISTER")
            Optional<EmailTemplate> optTemplate = emailTemplateRepository.findByCode(templateCode);
            if (optTemplate.isEmpty()) {
                System.err.println("Lỗi: Không tìm thấy mẫu email có mã " + templateCode);
                return false;
            }

            EmailTemplate template = optTemplate.get();
            String subject = template.getSubject();
            String body = template.getBodyHtml();

            // 2. Vòng lặp thay thế TẤT CẢ các biến động có trong Map
            // Ví dụ biến "[FULL_NAME]" -> "Nguyễn Văn A"
            for (Map.Entry<String, String> entry : variables.entrySet()) {
                String placeholder = "[" + entry.getKey() + "]";
                String realValue = entry.getValue();

                if (subject != null) {
                    subject = subject.replace(placeholder, realValue);
                }
                if (body != null) {
                    body = body.replace(placeholder, realValue);
                }
            }

            // 3. Gửi đi
            sendHtmlEmail(toEmail, subject, body,template.getId());
            return true;

        } catch (Exception e) {
            System.err.println("Lỗi khi gửi mail từ Template: " + e.getMessage());
            return false;
        }
    }

    // --- HÀM MỚI BỔ SUNG ĐỂ SỬA LỖI TRÙNG LOG KHI RESEND ---
    public void resendEmailLog(EmailLog existingLog) {
        asyncEmailSender.resendEmailLogAsync(existingLog);
    }



    /**
     * Hàm Test gửi mail sử dụng ID của Mẫu Email (Template).
     * Sẽ thay thế các biến giả lập trước khi gửi.
     */
    public boolean sendTestEmail(String toEmail, Long templateId) {
        try {
            // Lấy mẫu từ DB
            Optional<EmailTemplate> optTemplate = emailTemplateRepository.findById(templateId);
            if (optTemplate.isEmpty()) {
                System.out.println("Không tìm thấy mẫu email với ID: " + templateId);
                return false;
            }

            EmailTemplate template = optTemplate.get();
            String subject = template.getSubject();

            // Lấy nội dung HTML (nếu không có thì lấy Text thường)
            String body = template.getBodyHtml();
            if (body == null || body.isEmpty()) {
                body = template.getBodyText();
            }

            // --- BƯỚC THAY THẾ BIẾN (REPLACE PLACEHOLDERS) ---
            if (body != null) {
                body = body.replace("[TEN_SV]", "Sinh Viên Test")
                        .replace("[MA_SV]", "DTU123456")
                        .replace("[TEN_MON]", "Lập trình Web Test")
                        .replace("[PHONG_THI]", "P.302 Test")
                        .replace("[NGAY_THI]", "30/05/2026")
                        .replace("[GIO_THI]", "14:00");
            }

            // Gọi hàm gửi mail thực tế ở trên
            sendHtmlEmail(toEmail, subject, body,template.getId());

            System.out.println("Đã gửi mail test thành công tới: " + toEmail);
            return true;

        } catch (Exception e) {
            System.err.println("Lỗi khi gửi mail test: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
