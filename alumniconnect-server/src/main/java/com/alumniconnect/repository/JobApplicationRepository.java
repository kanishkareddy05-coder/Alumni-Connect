package com.alumniconnect.repository;

import com.alumniconnect.entity.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.applicant JOIN FETCH a.job WHERE a.job.id = :jobId ORDER BY a.createdAt DESC")
    List<JobApplication> findByJobIdOrderByCreatedAtDesc(@Param("jobId") Long jobId);

    @Query("SELECT a FROM JobApplication a JOIN FETCH a.job j JOIN FETCH j.postedBy WHERE a.applicant.id = :applicantId ORDER BY a.createdAt DESC")
    List<JobApplication> findByApplicantIdOrderByCreatedAtDesc(@Param("applicantId") Long applicantId);

    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);

    long countByJobId(Long jobId);

    @Modifying
    @Query("DELETE FROM JobApplication a WHERE a.job.id = :jobId")
    void deleteByJobId(@Param("jobId") Long jobId);
}
