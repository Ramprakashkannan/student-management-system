package com.cse.sms.repository;

import com.cse.sms.entity.ExaminationType;
import com.cse.sms.entity.Mark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MarkRepository extends JpaRepository<Mark, Long> {

    boolean existsByStudent_IdAndSubject_IdAndExaminationTypeAndAcademicYear(
            Long studentId, Long subjectId, ExaminationType examinationType, String academicYear
    );

    List<Mark> findByStudent_IdOrderByAcademicYearDesc(Long studentId);

    List<Mark> findByStudent_IdAndAcademicYear(Long studentId, String academicYear);

    List<Mark> findBySubject_Id(Long subjectId);

    List<Mark> findBySubject_IdAndExaminationType(Long subjectId, ExaminationType examinationType);
}
