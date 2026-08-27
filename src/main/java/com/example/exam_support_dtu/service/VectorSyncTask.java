package com.example.exam_support_dtu.service;

import com.example.exam_support_dtu.entity.Documents;
import com.example.exam_support_dtu.entity.ExamRoom;
import com.example.exam_support_dtu.entity.ExamSchedule;
import com.example.exam_support_dtu.repository.DocumentRepository;
import com.example.exam_support_dtu.repository.ExamRoomRepository;
import com.example.exam_support_dtu.repository.ExamScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VectorSyncTask {

    // Tiêm các thư viện (Inject Repositories & API Client)
    private final ExamScheduleRepository scheduleRepository;
    private final ExamRoomRepository roomRepository;
    private final DocumentRepository documentRepository; // Thay tên đúng với file của bạn nếu khác
    private final GeminiEmbeddingClient embeddingClient;

    // Chạy ngầm lặp lại mỗi 60 giây (60000 mili-giây)
    @Scheduled(fixedDelay = 60000)
    public void syncAllVectors() {
        System.out.println("[AI-JOB] Bắt đầu quét dữ liệu để nhúng Vector...");

        // ==========================================
        // 1. NHÚNG VECTOR CHO TÀI LIỆU (DOCUMENTS)
        // ==========================================
        List<Documents> pendingDocs = documentRepository.findDocumentsWithoutEmbedding(3); // Lấy 3 dòng
        for (Documents doc : pendingDocs) {
            // Nặn data thành câu văn
            String text = String.format("Tài liệu ôn tập môn có mã %s, Tiêu đề tài liệu: %s",
                    doc.getCourseCode(), doc.getTitle());
            String vectorStr = embeddingClient.getEmbedding(text);
            if (vectorStr != null) {
                documentRepository.updateEmbedding(doc.getId(), vectorStr);
                System.out.println("✅ Đã nhúng Vector Tài liệu: " + doc.getTitle());
            }
            sleep(); // Tránh bị Google chửi vì spam API
        }

        // ==========================================
        // 2. NHÚNG VECTOR CHO MÔN HỌC (EXAM SCHEDULE)
        // ==========================================
        List<ExamSchedule> pendingSchedules = scheduleRepository.findSchedulesWithoutEmbedding(3);
        for (ExamSchedule schedule : pendingSchedules) {
            String text = String.format("Thông tin môn thi: Môn %s, Mã môn: %s, Học kỳ: %s",
                    schedule.getCourseName(), schedule.getCourseCode(), schedule.getSemester());
            String vectorStr = embeddingClient.getEmbedding(text);
            if (vectorStr != null) {
                scheduleRepository.updateEmbedding(schedule.getId(), vectorStr);
                System.out.println("✅ Đã nhúng Vector Môn thi: " + schedule.getCourseName());
            }
            sleep();
        }

        // ==========================================
        // 3. NHÚNG VECTOR CHO PHÒNG THI (EXAM ROOM)
        // ==========================================
        List<ExamRoom> pendingRooms = roomRepository.findRoomsWithoutEmbedding(3);
        for (ExamRoom room : pendingRooms) {
            String text = String.format("Thông tin phòng thi: Phòng %s, Cơ sở: %s, Ngày thi: %s, Giờ thi: %s",
                    room.getRoomName(), room.getLocation(), room.getExamDate(), room.getExamTime());
            String vectorStr = embeddingClient.getEmbedding(text);
            if (vectorStr != null) {
                roomRepository.updateEmbedding(room.getId(), vectorStr);
                System.out.println("✅ Đã nhúng Vector Phòng thi: " + room.getRoomName());
            }
            sleep();
        }
    }

    // Hàm tạm dừng 2 giây để tránh lỗi Rate Limit của Gemini API
    private void sleep() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}