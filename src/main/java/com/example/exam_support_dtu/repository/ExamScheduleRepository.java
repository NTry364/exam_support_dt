package com.example.exam_support_dtu.repository;

import com.example.exam_support_dtu.entity.ExamSchedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamScheduleRepository extends JpaRepository<ExamSchedule, Long> {
        // Tìm lịch thi theo ID của file gốc
        Optional<ExamSchedule> findByExamOriginalId(Long examOriginalId);

        List<ExamSchedule> findByFileId(Long fileId);

        org.springframework.data.domain.Page<ExamSchedule> findByCourseCodeIgnoreCase(
                        String courseCode,
                        org.springframework.data.domain.Pageable pageable);

        // tổng sinh viên dự thi
        @Query("SELECT COALESCE(SUM(e.totalStudents), 0) FROM ExamSchedule e")
        Long sumTotalStudents();

        @Query("SELECT e FROM ExamSchedule e WHERE " +
                        "(:semester IS NULL OR :semester = '' OR LOWER(e.semester) LIKE LOWER(CONCAT('%', :semester, '%'))) AND "
                        +
                        "(:courseFilter IS NULL OR :courseFilter = '' OR LOWER(e.courseCode) LIKE LOWER(CONCAT('%', :courseFilter, '%')) "
                        +
                        "OR LOWER(e.courseName) LIKE LOWER(CONCAT('%', :courseFilter, '%')))")
        org.springframework.data.domain.Page<ExamSchedule> findByFilter(
                        @Param("semester") String semester,
                        @Param("courseFilter") String courseFilter,
                        org.springframework.data.domain.Pageable pageable);

        @Query("SELECT COUNT(e) FROM ExamSchedule e WHERE " +
                        "e.id < :id AND " +
                        "(:semester IS NULL OR :semester = '' OR LOWER(e.semester) LIKE LOWER(CONCAT('%', :semester, '%'))) AND "
                        +
                        "(:courseFilter IS NULL OR :courseFilter = '' OR LOWER(e.courseCode) LIKE LOWER(CONCAT('%', :courseFilter, '%')) "
                        +
                        "OR LOWER(e.courseName) LIKE LOWER(CONCAT('%', :courseFilter, '%')))")
        long countBeforeIdWithFilter(@Param("id") Long id, @Param("semester") String semester,
                        @Param("courseFilter") String courseFilter);

        long countByIdLessThan(Long id);

    // 1. Lấy môn học chưa nhúng (IS NULL)
    @Query(value = "SELECT * FROM exam_sp.exam_schedule WHERE embedding IS NULL LIMIT :limit", nativeQuery = true)
    List<ExamSchedule> findSchedulesWithoutEmbedding(@Param("limit") int limit);

    // 2. Cập nhật vector vừa tạo
    @Modifying
    @Transactional
    @Query(value = "UPDATE exam_sp.exam_schedule SET embedding = cast(:vector as vector) WHERE id = :id", nativeQuery = true)
    void updateEmbedding(@Param("id") Long id, @Param("vector") String vector);

    // 3. Tìm kiếm ngữ nghĩa (Bí kíp RAG): Sắp xếp khoảng cách gần nhất bằng toán tử <->
    @Query(value = "SELECT * FROM exam_sp.exam_schedule ORDER BY embedding <-> cast(:vector as vector) LIMIT :limit", nativeQuery = true)
    List<ExamSchedule> findSimilarSchedules(@Param("vector") String vector, @Param("limit") int limit);


}
