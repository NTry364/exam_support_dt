package com.example.exam_support_dtu.repository;

import com.example.exam_support_dtu.entity.Documents;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Documents, Long> {
    // Lấy danh sách tài liệu theo trạng thái, sắp xếp mới nhất lên đầu
    List<Documents> findByStatusOrderByCreatedAtDesc(String status);

    // Phân trang tài liệu theo trạng thái
    Page<Documents> findByStatus(String status, Pageable pageable);

    // Đếm số lượng tài liệu theo trạng thái
    long countByStatus(String status);

    // Lấy tài liệu của 1 user cụ thể
    List<Documents> findByUserIdOrderByCreatedAtDesc(Long userId);

    // Tính tổng lượt xem của tài liệu theo trạng thái
    @org.springframework.data.jpa.repository.Query("SELECT SUM(d.views) FROM Documents d WHERE d.status = :status")
    Long sumViewsByStatus(String status);

    // Tính tổng lượt tải của tài liệu theo trạng thái
    @org.springframework.data.jpa.repository.Query("SELECT SUM(d.downloads) FROM Documents d WHERE d.status = :status")
    Long sumDownloadsByStatus(String status);

    // 1. Lấy tài liệu chưa nhúng
    @Query(value = "SELECT * FROM exam_sp.documents WHERE embedding IS NULL LIMIT :limit", nativeQuery = true)
    List<Documents> findDocumentsWithoutEmbedding(@Param("limit") int limit);
    // 2. Cập nhật vector cho tài liệu
    @Modifying
    @Transactional
    @Query(value = "UPDATE exam_sp.documents SET embedding = cast(:vector as vector) WHERE id = :id", nativeQuery = true)
    void updateEmbedding(@Param("id") Long id, @Param("vector") String vector);
    // 3. Tìm kiếm tài liệu bằng RAG
    @Query(value = "SELECT * FROM exam_sp.documents ORDER BY embedding <-> cast(:vector as vector) LIMIT :limit", nativeQuery = true)
    List<Documents> findSimilarDocuments(@Param("vector") String vector, @Param("limit") int limit);
}
