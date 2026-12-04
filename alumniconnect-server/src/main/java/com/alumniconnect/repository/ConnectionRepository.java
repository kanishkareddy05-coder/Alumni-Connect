package com.alumniconnect.repository;

import com.alumniconnect.entity.Connection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConnectionRepository extends JpaRepository<Connection, Long> {

    @Query("""
            SELECT c FROM Connection c
            JOIN FETCH c.userOne
            JOIN FETCH c.userTwo
            WHERE c.userOne.id = :userId OR c.userTwo.id = :userId
            ORDER BY c.createdAt DESC
            """)
    List<Connection> findAllForUser(@Param("userId") Long userId);

    @Query("""
            SELECT c FROM Connection c
            WHERE c.userOne.id = :userOneId AND c.userTwo.id = :userTwoId
            """)
    Optional<Connection> findByCanonicalPair(@Param("userOneId") Long userOneId,
                                             @Param("userTwoId") Long userTwoId);

    boolean existsByUserOneIdAndUserTwoId(Long userOneId, Long userTwoId);

    @Query("SELECT COUNT(c) FROM Connection c WHERE c.userOne.id = :userId OR c.userTwo.id = :userId")
    long countConnectionsForUser(@Param("userId") Long userId);
}
