package com.alumniconnect.repository;

import com.alumniconnect.entity.ConnectionRequest;
import com.alumniconnect.entity.ConnectionRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConnectionRequestRepository extends JpaRepository<ConnectionRequest, Long> {

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            JOIN FETCH cr.sender
            JOIN FETCH cr.receiver
            WHERE cr.receiver.id = :receiverId AND cr.status = :status
            ORDER BY cr.createdAt DESC
            """)
    List<ConnectionRequest> findIncomingByStatus(@Param("receiverId") Long receiverId,
                                                 @Param("status") ConnectionRequestStatus status);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            JOIN FETCH cr.sender
            JOIN FETCH cr.receiver
            WHERE cr.sender.id = :senderId AND cr.status = :status
            ORDER BY cr.createdAt DESC
            """)
    List<ConnectionRequest> findOutgoingByStatus(@Param("senderId") Long senderId,
                                                 @Param("status") ConnectionRequestStatus status);

    @Query("""
            SELECT cr FROM ConnectionRequest cr
            WHERE cr.status = com.alumniconnect.entity.ConnectionRequestStatus.PENDING
              AND ((cr.sender.id = :userA AND cr.receiver.id = :userB)
                   OR (cr.sender.id = :userB AND cr.receiver.id = :userA))
            """)
    Optional<ConnectionRequest> findPendingBetween(@Param("userA") Long userA,
                                                   @Param("userB") Long userB);

    long countByReceiverIdAndStatus(Long receiverId, ConnectionRequestStatus status);
}
