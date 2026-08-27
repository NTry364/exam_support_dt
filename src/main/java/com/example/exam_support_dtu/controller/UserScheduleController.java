package com.example.exam_support_dtu.controller;

import com.example.exam_support_dtu.dto.RoomDto;
import com.example.exam_support_dtu.dto.ScheduleDto;
import com.example.exam_support_dtu.dto.UserExamResultDto;
import com.example.exam_support_dtu.entity.ExamRoom;
import com.example.exam_support_dtu.entity.ExamSchedule;
import com.example.exam_support_dtu.entity.ExamStudent;
import com.example.exam_support_dtu.repository.ExamRoomRepository;
import com.example.exam_support_dtu.repository.ExamScheduleRepository;
import com.example.exam_support_dtu.repository.ExamStudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class UserScheduleController {

    private final ExamScheduleRepository examScheduleRepository;
    private final ExamRoomRepository examRoomRepository;
    private final ExamStudentRepository examStudentRepository;
    private final com.example.exam_support_dtu.repository.ExamInterestRepository examInterestRepository;

    public UserScheduleController(ExamScheduleRepository examScheduleRepository,
            ExamRoomRepository examRoomRepository,
            ExamStudentRepository examStudentRepository,
            com.example.exam_support_dtu.repository.ExamInterestRepository examInterestRepository) {
        this.examScheduleRepository = examScheduleRepository;
        this.examRoomRepository = examRoomRepository;
        this.examStudentRepository = examStudentRepository;
        this.examInterestRepository = examInterestRepository;
    }

    // =========================================================
    // 1. HIỂN THỊ TRANG LỊCH THI USER
    // =========================================================
    @GetMapping("/user/schedules")
    public String showUserSchedulePage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String studentCode,
            @RequestParam(required = false) String courseFilter,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) Long scheduleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @org.springframework.security.core.annotation.AuthenticationPrincipal com.example.exam_support_dtu.entity.Users currentUser,
            Model model) {

        model.addAttribute("targetScheduleId", scheduleId);

        List<UserExamResultDto> examResults = new ArrayList<>();

        // Lấy danh sách ID đã quan tâm để hiển thị trạng thái nút
        java.util.Set<Long> followedScheduleIds = new java.util.HashSet<>();
        java.util.Set<Long> followedRoomIds = new java.util.HashSet<>();

        if (currentUser != null) {
            List<com.example.exam_support_dtu.entity.ExamInterest> interests = examInterestRepository
                    .findAllByUserId(currentUser.getId());
            for (com.example.exam_support_dtu.entity.ExamInterest ei : interests) {
                if (ei.getExamSchedule() != null) {
                    followedScheduleIds.add(ei.getExamSchedule().getId());
                }
                if (ei.getExamRoom() != null) {
                    followedRoomIds.add(ei.getExamRoom().getId());
                }
            }
        }
        model.addAttribute("followedScheduleIds", followedScheduleIds);
        model.addAttribute("followedRoomIds", followedRoomIds);

        // 1. Nếu có keyword tìm kiếm từ trang chủ (ô tìm kiếm đơn nhất)
        if (keyword != null && !keyword.trim().isEmpty()) {
            String trimmedKeyword = keyword.trim();
            Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
            Page<ExamSchedule> schedulePage;

            // Tìm kiếm theo mã môn hoặc tên môn dùng normalizeForSearch để có độ chính xác
            // cao nhất và linh hoạt nhất
            List<ExamSchedule> allSchedules = examScheduleRepository.findAll();
            String normalizedKeyword = com.example.exam_support_dtu.utils.SearchUtils
                    .normalizeForSearch(trimmedKeyword);
            List<ExamSchedule> filtered = new ArrayList<>();
            for (ExamSchedule schedule : allSchedules) {
                boolean match = false;
                if (schedule.getCourseCode() != null) {
                    String normalizedCourseCode = com.example.exam_support_dtu.utils.SearchUtils
                            .normalizeForSearch(schedule.getCourseCode());
                    if (normalizedCourseCode.contains(normalizedKeyword)) {
                        match = true;
                    }
                }
                if (!match && schedule.getCourseName() != null) {
                    String normalizedCourseName = com.example.exam_support_dtu.utils.SearchUtils
                            .normalizeForSearch(schedule.getCourseName());
                    if (normalizedCourseName.contains(normalizedKeyword)) {
                        match = true;
                    }
                }
                if (match) {
                    filtered.add(schedule);
                }
            }

            // Phân trang danh sách đã lọc
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), filtered.size());
            List<ExamSchedule> subList = (start <= end && start < filtered.size()) ? filtered.subList(start, end)
                    : new ArrayList<>();
            schedulePage = new org.springframework.data.domain.PageImpl<>(subList, pageable, filtered.size());

            model.addAttribute("schedulePage", schedulePage);
            model.addAttribute("examResults", examResults);
            model.addAttribute("currentPage", page);
            model.addAttribute("keyword", trimmedKeyword);
        }
        // 2. Nếu sinh viên nhập mã SV thì ưu tiên tra cứu theo mã SV (Logic cũ)
        else if (studentCode != null && !studentCode.trim().isEmpty()) {
            List<ExamStudent> students = examStudentRepository
                    .findByStudentCodeContainingIgnoreCase(studentCode.trim());

            for (ExamStudent student : students) {
                ExamRoom room = student.getExamRoom();

                if (room == null) {
                    continue;
                }

                ExamSchedule schedule = room.getExamSchedule();

                if (schedule == null) {
                    continue;
                }

                // Lọc theo môn học nếu người dùng nhập courseFilter dùng normalizeForSearch
                if (courseFilter != null && !courseFilter.trim().isEmpty()) {
                    String normalizedKw = com.example.exam_support_dtu.utils.SearchUtils
                            .normalizeForSearch(courseFilter);

                    boolean matchCourseCode = false;
                    if (schedule.getCourseCode() != null) {
                        String normCode = com.example.exam_support_dtu.utils.SearchUtils
                                .normalizeForSearch(schedule.getCourseCode());
                        if (normCode.contains(normalizedKw)) {
                            matchCourseCode = true;
                        }
                    }

                    boolean matchCourseName = false;
                    if (schedule.getCourseName() != null) {
                        String normName = com.example.exam_support_dtu.utils.SearchUtils
                                .normalizeForSearch(schedule.getCourseName());
                        if (normName.contains(normalizedKw)) {
                            matchCourseName = true;
                        }
                    }

                    if (!matchCourseCode && !matchCourseName) {
                        continue;
                    }
                }

                // Lọc theo học kỳ nếu có chọn semester
                if (semester != null && !semester.trim().isEmpty()) {
                    if (schedule.getSemester() == null
                            || !schedule.getSemester().toLowerCase().contains(semester.trim().toLowerCase())) {
                        continue;
                    }
                }

                UserExamResultDto dto = new UserExamResultDto(
                        schedule.getId(),
                        room.getId(),
                        student.getStudentCode(),
                        student.getLastName() + " " + student.getFirstName(),
                        student.getStudentClass(),
                        student.getClassCode(),
                        student.getSeatNumber(),
                        schedule.getCourseCode(),
                        schedule.getCourseName(),
                        schedule.getCredit(),
                        schedule.getSemester(),
                        schedule.getAttempt(),
                        room.getRoomName(),
                        room.getLocation(),
                        room.getExamDate(),
                        room.getExamTime(),
                        student.getNote());

                examResults.add(dto);
            }

            java.time.LocalDateTime now = java.time.LocalDateTime.now();

            // Sắp xếp kết quả theo khoảng cách thời gian so với hiện tại (từ gần nhất đến
            // xa nhất)
            examResults.sort((a, b) -> {
                java.time.LocalDateTime dtA = getExamDateTime(a);
                java.time.LocalDateTime dtB = getExamDateTime(b);

                if (dtA == null && dtB == null)
                    return 0;
                if (dtA == null)
                    return 1;
                if (dtB == null)
                    return -1;

                long diffA = Math.abs(java.time.Duration.between(now, dtA).toMinutes());
                long diffB = Math.abs(java.time.Duration.between(now, dtB).toMinutes());

                int cmp = Long.compare(diffA, diffB);
                if (cmp != 0)
                    return cmp;

                return dtA.compareTo(dtB);
            });

            model.addAttribute("examResults", examResults);
        } else {
            // Nếu chưa nhập mã SV, hiển thị danh sách lịch thi tổng quát có phân trang
            // (Logic cũ)
            int targetPage = page;
            if (scheduleId != null && page == 0) {
                long countBefore = examScheduleRepository.countBeforeIdWithFilter(scheduleId, semester, courseFilter);
                targetPage = (int) (countBefore / size);
            }

            Pageable pageable = PageRequest.of(targetPage, size, Sort.by("id").descending());
            Page<ExamSchedule> schedulePage = examScheduleRepository.findByFilter(semester, courseFilter, pageable);

            model.addAttribute("schedulePage", schedulePage);
            model.addAttribute("examResults", examResults);
            model.addAttribute("currentPage", targetPage);
        }

        model.addAttribute("studentCode", studentCode);
        model.addAttribute("courseFilter", courseFilter);
        model.addAttribute("semester", semester);
        model.addAttribute("totalResults", examResults.size());

        return "user-schedules";
    }

    // ==========================================
    // 2. READ - XEM CHI TIẾT LỊCH THI
    // ==========================================
    @GetMapping("/api/user/schedules/{id}")
    @ResponseBody
    public ResponseEntity<ScheduleDto> getUserScheduleDetail(@PathVariable Long id) {

        Optional<ExamSchedule> optionalSchedule = examScheduleRepository.findById(id);

        if (optionalSchedule.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ExamSchedule schedule = optionalSchedule.get();

        List<RoomDto> roomDtoList = new ArrayList<>();

        if (schedule.getRooms() != null) {
            for (ExamRoom examRoom : schedule.getRooms()) {
                RoomDto roomDto = new RoomDto(
                        examRoom.getId(),
                        examRoom.getRoomName(),
                        examRoom.getLocation(),
                        examRoom.getExamDate(),
                        examRoom.getExamTime(),
                        examRoom.getCapacity());

                roomDtoList.add(roomDto);
            }
        }

        ScheduleDto scheduleDto = new ScheduleDto(
                schedule.getId(),
                schedule.getCourseCode(),
                schedule.getCourseName(),
                schedule.getCredit(),
                schedule.getSemester(),
                schedule.getAttempt(),
                schedule.getTotalStudents(),
                schedule.getNotes(),
                roomDtoList);

        return ResponseEntity.ok(scheduleDto);
    }

    // ==========================================
    // 3. LẤY DANH SÁCH SINH VIÊN THEO PHÒNG THI
    // ==========================================
    @GetMapping("/api/user/rooms/{roomId}/students")
    @ResponseBody
    public ResponseEntity<?> getStudentsByRoom(@PathVariable Long roomId) {

        Optional<ExamRoom> optionalExamRoom = examRoomRepository.findById(roomId);

        if (optionalExamRoom.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        ExamRoom examRoom = optionalExamRoom.get();

        List<Object> studentList = new ArrayList<>();

        if (examRoom.getStudents() != null) {
            examRoom.getStudents().forEach(st -> {
                studentList.add(new Object() {
                    public final String studentCode = st.getStudentCode();
                    public final String fullName = st.getLastName() + " " + st.getFirstName();
                    public final String studentClass = st.getStudentClass();
                    public final String classCode = st.getClassCode();
                    public final String seatNumber = st.getSeatNumber();
                });
            });
        }

        return ResponseEntity.ok(studentList);
    }

    // ==========================================
    // 4. TÌM SINH VIÊN TRONG CÁC PHÒNG CỦA 1 LỊCH THI
    // ==========================================
    @GetMapping("/api/user/schedules/{scheduleId}/find-student")
    @ResponseBody
    public ResponseEntity<?> findStudentInSchedule(@PathVariable Long scheduleId, @RequestParam String studentCode) {
        if (studentCode == null || studentCode.trim().length() < 3) {
            return ResponseEntity.badRequest().body("Mã sinh viên quá ngắn");
        }

        // Tìm sinh viên theo mã
        List<ExamStudent> students = examStudentRepository.findByStudentCodeContainingIgnoreCase(studentCode.trim());

        for (ExamStudent student : students) {
            ExamRoom room = student.getExamRoom();
            // Kiểm tra xem sinh viên này có thuộc lịch thi đang xem không
            if (room != null && room.getExamSchedule() != null && room.getExamSchedule().getId().equals(scheduleId)) {
                return ResponseEntity.ok(new java.util.HashMap<String, Object>() {
                    {
                        put("roomId", room.getId());
                        put("roomName", room.getRoomName());
                        put("seatNumber", student.getSeatNumber());
                        put("fullName", student.getLastName() + " " + student.getFirstName());
                    }
                });
            }
        }

        return ResponseEntity.notFound().build();
    }

    // ==========================================
    // 5. API TÌM KIẾM NHANH (AJAX)
    // ==========================================
    @GetMapping("/api/user/quick-search")
    @ResponseBody
    public ResponseEntity<List<UserExamResultDto>> quickSearch(
            @RequestParam(required = false) String studentCode,
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) String courseFilter) {
        List<UserExamResultDto> results = new ArrayList<>();

        // 1. Trường hợp có mã sinh viên -> Tìm lịch thi cá nhân
        if (studentCode != null && studentCode.trim().length() >= 3) {
            List<ExamStudent> students = examStudentRepository
                    .findByStudentCodeContainingIgnoreCase(studentCode.trim());
            for (ExamStudent student : students) {
                ExamRoom room = student.getExamRoom();
                if (room != null && room.getExamSchedule() != null) {
                    ExamSchedule schedule = room.getExamSchedule();

                    // Lọc theo semester
                    if (semester != null && !semester.trim().isEmpty()) {
                        if (schedule.getSemester() == null
                                || !schedule.getSemester().toLowerCase().contains(semester.trim().toLowerCase())) {
                            continue;
                        }
                    }

                    // Lọc theo môn học
                    if (courseFilter != null && !courseFilter.trim().isEmpty()) {
                        String normalizedKw = com.example.exam_support_dtu.utils.SearchUtils
                                .normalizeForSearch(courseFilter);
                        boolean match = false;
                        if (schedule.getCourseCode() != null) {
                            String normCode = com.example.exam_support_dtu.utils.SearchUtils
                                    .normalizeForSearch(schedule.getCourseCode());
                            if (normCode.contains(normalizedKw)) {
                                match = true;
                            }
                        }
                        if (!match && schedule.getCourseName() != null) {
                            String normName = com.example.exam_support_dtu.utils.SearchUtils
                                    .normalizeForSearch(schedule.getCourseName());
                            if (normName.contains(normalizedKw)) {
                                match = true;
                            }
                        }
                        if (!match) continue;
                    }
                    results.add(new UserExamResultDto(
                            schedule.getId(), room.getId(), student.getStudentCode(),
                            student.getLastName() + " " + student.getFirstName(),
                            student.getStudentClass(), student.getClassCode(), student.getSeatNumber(),
                            schedule.getCourseCode(), schedule.getCourseName(), schedule.getCredit(),
                            schedule.getSemester(), schedule.getAttempt(),
                            room.getRoomName(), room.getLocation(), room.getExamDate(), room.getExamTime(),
                            student.getNote()));
                }
            }
        }
        // 2. Trường hợp không có mã sinh viên -> Tìm kiếm môn thi tổng quát
        else if ((semester != null && !semester.isEmpty()) || (courseFilter != null && !courseFilter.isEmpty())) {
            List<ExamSchedule> schedules = examScheduleRepository.findAll();

            for (ExamSchedule schedule : schedules) {
                // Lọc theo semester
                if (semester != null && !semester.trim().isEmpty()) {
                    if (schedule.getSemester() == null
                            || !schedule.getSemester().toLowerCase().contains(semester.trim().toLowerCase())) {
                        continue;
                    }
                }
                // Lọc theo courseFilter dùng normalizeForSearch để khớp hoàn hảo
                if (courseFilter != null && !courseFilter.trim().isEmpty()) {
                    String normalizedKw = com.example.exam_support_dtu.utils.SearchUtils
                            .normalizeForSearch(courseFilter);
                    boolean match = false;
                    if (schedule.getCourseCode() != null) {
                        String normCode = com.example.exam_support_dtu.utils.SearchUtils
                                .normalizeForSearch(schedule.getCourseCode());
                        if (normCode.contains(normalizedKw)) {
                            match = true;
                        }
                    }
                    if (!match && schedule.getCourseName() != null) {
                        String normName = com.example.exam_support_dtu.utils.SearchUtils
                                .normalizeForSearch(schedule.getCourseName());
                        if (normName.contains(normalizedKw)) {
                            match = true;
                        }
                    }
                    if (!match) {
                        continue;
                    }
                }

                // Thống nhất: Trả về 1 record duy nhất cho mỗi môn học
                results.add(new UserExamResultDto(
                        schedule.getId(),
                        null,
                        null, null, null, null,
                        String.valueOf(schedule.getRooms() != null ? schedule.getRooms().size() : 0),
                        schedule.getCourseCode(), schedule.getCourseName(), schedule.getCredit(),
                        schedule.getSemester(), schedule.getAttempt(),
                        null, null, null, null,
                        "Lịch thi chung"));
            }
        }

        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        // Sắp xếp kết quả theo khoảng cách thời gian so với hiện tại (từ gần nhất đến
        // xa nhất)
        results.sort((a, b) -> {
            java.time.LocalDateTime dtA = getExamDateTime(a);
            java.time.LocalDateTime dtB = getExamDateTime(b);

            if (dtA == null && dtB == null)
                return 0;
            if (dtA == null)
                return 1;
            if (dtB == null)
                return -1;

            long diffA = Math.abs(java.time.Duration.between(now, dtA).toMinutes());
            long diffB = Math.abs(java.time.Duration.between(now, dtB).toMinutes());

            int cmp = Long.compare(diffA, diffB);
            if (cmp != 0)
                return cmp;

            return dtA.compareTo(dtB);
        });

        return ResponseEntity.ok(results);
    }

    private java.time.LocalTime parseExamTime(String timeStr) {
        if (timeStr == null || timeStr.trim().isEmpty()) {
            return java.time.LocalTime.of(0, 0);
        }
        try {
            String clean = timeStr.trim().toLowerCase().replace("h", ":");
            String[] parts = clean.split(":");
            int h = Integer.parseInt(parts[0].trim());
            int m = 0;
            if (parts.length > 1 && !parts[1].trim().isEmpty()) {
                m = Integer.parseInt(parts[1].trim());
            }
            return java.time.LocalTime.of(h, m);
        } catch (Exception e) {
            return java.time.LocalTime.of(0, 0);
        }
    }

    private java.time.LocalDateTime getExamDateTime(UserExamResultDto dto) {
        if (dto.getExamDate() == null)
            return null;
        return java.time.LocalDateTime.of(dto.getExamDate(), parseExamTime(dto.getExamTime()));
    }
}