package com.cse.sms.repository;

import com.cse.sms.entity.StudentSubject;
import com.cse.sms.entity.StudentSubjectId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentSubjectRepository extends JpaRepository<StudentSubject, StudentSubjectId> {

    List<StudentSubject> findByStudent_Id(Long studentId);

    List<StudentSubject> findBySubject_Id(Long subjectId);

    boolean existsByStudent_IdAndSubject_Id(Long studentId, Long subjectId);

    Optional<StudentSubject> findByStudent_IdAndSubject_IdAndId_AcademicYear(
            Long studentId, Long subjectId, String academicYear
    );

    void deleteByStudent_IdAndSubject_Id(Long studentId, Long subjectId);
}
