package com.cse.sms.repository;

import com.cse.sms.entity.Subject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    Optional<Subject> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByCourse_IdAndCode(Long courseId, String code);

    List<Subject> findByCourse_Id(Long courseId);

    List<Subject> findByCourse_IdAndSemester(Long courseId, Integer semester);

    @Query("""
            SELECT s FROM Subject s
            WHERE :search IS NULL OR :search = ''
               OR LOWER(s.code) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Subject> search(@Param("search") String search, Pageable pageable);
}
