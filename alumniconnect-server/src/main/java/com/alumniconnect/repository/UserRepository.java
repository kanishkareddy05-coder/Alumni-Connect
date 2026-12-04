package com.alumniconnect.repository;

import com.alumniconnect.entity.AccountStatus;
import com.alumniconnect.entity.AlumniVerificationStatus;
import com.alumniconnect.entity.Role;
import com.alumniconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRole(Role role);

    long countByRoleAndAlumniVerificationStatus(Role role, AlumniVerificationStatus status);

    List<User> findByRoleOrderByCreatedAtDesc(Role role);

    List<User> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT u FROM User u
            WHERE u.accountStatus = :status
              AND u.id <> :excludeUserId
              AND (:query IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(u.department) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY u.fullName ASC
            """)
    List<User> searchActiveUsers(@Param("status") AccountStatus status,
                                 @Param("excludeUserId") Long excludeUserId,
                                 @Param("query") String query);
}
