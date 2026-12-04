package com.alumniconnect.repository;

import com.alumniconnect.entity.JobPosting;
import com.alumniconnect.entity.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobPostingRepository extends JpaRepository<JobPosting, Long> {

    @Query("""
            SELECT j FROM JobPosting j
            JOIN FETCH j.postedBy
            WHERE (:title IS NULL OR LOWER(j.jobTitle) LIKE LOWER(CONCAT('%', :title, '%')))
              AND (:company IS NULL OR LOWER(j.companyName) LIKE LOWER(CONCAT('%', :company, '%')))
              AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:status IS NULL OR j.status = :status)
            ORDER BY j.createdAt DESC
            """)
    List<JobPosting> searchJobs(@Param("title") String title,
                                @Param("company") String company,
                                @Param("location") String location,
                                @Param("status") JobStatus status);

    @Query("SELECT j FROM JobPosting j JOIN FETCH j.postedBy WHERE j.postedBy.id = :userId ORDER BY j.createdAt DESC")
    List<JobPosting> findByPostedByIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    long countByStatus(JobStatus status);

    long countByPostedById(Long postedById);
}
