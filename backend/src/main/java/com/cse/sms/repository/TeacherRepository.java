package com.cse.sms.repository;

import com.cse.sms.entity.EmploymentStatus;
import com.cse.sms.entity.Teacher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByTeacherCode(String teacherCode);

    Optional<Teacher> findByEmail(String email);

    boolean existsByTeacherCode(String teacherCode);

    boolean existsByEmail(String email);

    long countByEmploymentStatus(EmploymentStatus status);

    @Query("""
            SELECT t FROM Teacher t
            WHERE :search IS NULL OR :search = ''
               OR LOWER(t.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(t.teacherCode) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(t.department) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Teacher> search(@Param("search") String search, Pageable pageable);
}
