package com.example.exam_support_dtu.service;

import com.example.exam_support_dtu.entity.EmailLog;
import com.example.exam_support_dtu.repository.EmailLogRepository;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class AsyncEmailSender {

    private final JavaMailSender javaMailSender;
    private final EmailLogRepository emailLogRepository;

    public AsyncEmailSender(JavaMailSender javaMailSender, EmailLogRepository emailLogRepository) {
        this.javaMailSender = javaMailSender;
        this.emailLogRepository = emailLogRepository;
    }

    @Async
    public void sendHtmlEmailAsync(String toEmail, String subject, String body, Long templateId) {
        EmailLog log = new EmailLog();
        log.setToEmail(toEmail);
        log.setSubject(subject);
        
        String snippet = body.replaceAll("<[^>]*>", ""); 
        log.setBodySnippet(snippet.length() > 250 ? snippet.substring(0, 250) + "..." : snippet);
        log.setSentAt(OffsetDateTime.now());
        
        if (templateId != null) {
            log.setTemplateId(templateId);
        }
        
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(body, true);

            javaMailSender.send(message);

            log.setStatus("sent");
            emailLogRepository.save(log);
        } catch (Exception e) {
            log.setStatus("failed");
            log.setErrorMessage(e.getMessage());
            emailLogRepository.save(log);
            System.err.println("Lỗi gửi mail: " + e.getMessage());
        }
    }

    @Async
    public void resendEmailLogAsync(EmailLog existingLog) {
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(existingLog.getToEmail());
            helper.setSubject(existingLog.getSubject());
            helper.setText(existingLog.getBodySnippet(), true);

            javaMailSender.send(message);

            existingLog.setStatus("sent");
            existingLog.setErrorMessage(null);
            existingLog.setSentAt(OffsetDateTime.now());
            emailLogRepository.save(existingLog);

        } catch (Exception e) {
            existingLog.setStatus("failed");
            existingLog.setErrorMessage("Gửi lại thất bại: " + e.getMessage());
            existingLog.setSentAt(OffsetDateTime.now());
            emailLogRepository.save(existingLog);
            System.err.println("Lỗi gửi lại mail: " + e.getMessage());
        }
    }
}
