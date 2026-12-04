package com.alumniconnect.repository;

import com.alumniconnect.entity.Report;
import com.alumniconnect.entity.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("SELECT r FROM Report r JOIN FETCH r.reporter LEFT JOIN FETCH r.reviewedBy WHERE r.status = :status ORDER BY r.createdAt DESC")
    List<Report> findByStatusOrderByCreatedAtDesc(@Param("status") ReportStatus status);

    @Query("SELECT r FROM Report r JOIN FETCH r.reporter LEFT JOIN FETCH r.reviewedBy ORDER BY r.createdAt DESC")
    List<Report> findAllWithUsersOrderByCreatedAtDesc();

    long countByStatus(ReportStatus status);
}
