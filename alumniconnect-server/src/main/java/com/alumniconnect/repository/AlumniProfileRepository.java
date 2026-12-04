package com.alumniconnect.repository;

import com.alumniconnect.entity.AlumniProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AlumniProfileRepository extends JpaRepository<AlumniProfile, Long> {

    Optional<AlumniProfile> findByUserId(Long userId);

    @Query("""
            SELECT ap FROM AlumniProfile ap
            JOIN FETCH ap.user u
            WHERE u.role = com.alumniconnect.entity.Role.ALUMNI
              AND u.accountStatus = com.alumniconnect.entity.AccountStatus.ACTIVE
              AND (:name IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:graduationYear IS NULL OR u.graduationYear = :graduationYear)
              AND (:department IS NULL OR LOWER(u.department) LIKE LOWER(CONCAT('%', :department, '%')))
              AND (:company IS NULL OR LOWER(COALESCE(ap.currentCompany, '')) LIKE LOWER(CONCAT('%', :company, '%')))
              AND (:skill IS NULL OR LOWER(COALESCE(ap.skills, '')) LIKE LOWER(CONCAT('%', :skill, '%')))
            ORDER BY CASE WHEN u.alumniVerificationStatus = com.alumniconnect.entity.AlumniVerificationStatus.VERIFIED THEN 0 ELSE 1 END,
                     u.fullName ASC
            """)
    List<AlumniProfile> searchAlumni(@Param("name") String name,
                                     @Param("graduationYear") Integer graduationYear,
                                     @Param("department") String department,
                                     @Param("company") String company,
                                     @Param("skill") String skill);
}
