package com.alumniconnect.repository;

import com.alumniconnect.entity.ModerationStatus;
import com.alumniconnect.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {

    @Query("""
            SELECT p FROM Post p
            JOIN FETCH p.author
            WHERE p.moderationStatus = :status
            ORDER BY p.createdAt DESC
            """)
    List<Post> findByModerationStatusOrderByCreatedAtDesc(@Param("status") ModerationStatus status);

    @Query("SELECT p FROM Post p JOIN FETCH p.author ORDER BY p.createdAt DESC")
    List<Post> findAllWithAuthorOrderByCreatedAtDesc();

    long countByModerationStatus(ModerationStatus status);
}
