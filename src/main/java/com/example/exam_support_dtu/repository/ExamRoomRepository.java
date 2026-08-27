package com.example.exam_support_dtu.repository;

import com.example.exam_support_dtu.entity.ExamRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ExamRoomRepository extends JpaRepository<ExamRoom,Long> {

    @Transactional
    void deleteByExamScheduleId(Long examScheduleId);

    java.util.List<ExamRoom> findAllByExamScheduleIdOrderByExamDateAsc(Long examScheduleId);

    // 1. Lấy phòng thi chưa nhúng
    @Query(value = "SELECT * FROM exam_sp.exam_room WHERE embedding IS NULL LIMIT :limit", nativeQuery = true)
    List<ExamRoom> findRoomsWithoutEmbedding(@Param("limit") int limit);

    // 2. Cập nhật vector cho phòng thi
    @Modifying
    @Transactional
    @Query(value = "UPDATE exam_sp.exam_room SET embedding = cast(:vector as vector) WHERE id = :id", nativeQuery = true)
    void updateEmbedding(@Param("id") Long id, @Param("vector") String vector);

    // 3. Tìm kiếm phòng thi bằng RAG
    @Query(value = "SELECT * FROM exam_sp.exam_room ORDER BY embedding <-> cast(:vector as vector) LIMIT :limit", nativeQuery = true)
    List<ExamRoom> findSimilarRooms(@Param("vector") String vector, @Param("limit") int limit);
}
