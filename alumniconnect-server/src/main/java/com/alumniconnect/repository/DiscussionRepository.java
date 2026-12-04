package com.alumniconnect.repository;

import com.alumniconnect.entity.Discussion;
import com.alumniconnect.entity.DiscussionCategory;
import com.alumniconnect.entity.ModerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DiscussionRepository extends JpaRepository<Discussion, Long> {

    @Query("""
            SELECT d FROM Discussion d
            JOIN FETCH d.author
            WHERE d.moderationStatus = com.alumniconnect.entity.ModerationStatus.VISIBLE
              AND (:category IS NULL OR d.category = :category)
              AND (:query IS NULL OR LOWER(d.title) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(d.content) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY d.createdAt DESC
            """)
    List<Discussion> searchVisibleDiscussions(@Param("category") DiscussionCategory category,
                                              @Param("query") String query);

    long countByModerationStatus(ModerationStatus status);
}
