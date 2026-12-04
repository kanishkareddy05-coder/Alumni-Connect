package com.alumniconnect.repository;

import com.alumniconnect.entity.DiscussionReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DiscussionReplyRepository extends JpaRepository<DiscussionReply, Long> {

    @Query("SELECT r FROM DiscussionReply r JOIN FETCH r.author WHERE r.discussion.id = :discussionId ORDER BY r.createdAt ASC")
    List<DiscussionReply> findByDiscussionIdOrderByCreatedAtAsc(@Param("discussionId") Long discussionId);

    long countByDiscussionId(Long discussionId);

    @Modifying
    @Query("DELETE FROM DiscussionReply r WHERE r.discussion.id = :discussionId")
    void deleteByDiscussionId(@Param("discussionId") Long discussionId);
}
