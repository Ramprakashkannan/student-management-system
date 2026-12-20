package com.cse.sms.repository;

import com.cse.sms.entity.TeacherSubject;
import com.cse.sms.entity.TeacherSubjectId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeacherSubjectRepository extends JpaRepository<TeacherSubject, TeacherSubjectId> {

    List<TeacherSubject> findByTeacher_Id(Long teacherId);

    List<TeacherSubject> findBySubject_Id(Long subjectId);

    boolean existsByTeacher_IdAndSubject_Id(Long teacherId, Long subjectId);

    boolean existsByTeacher_IdAndSubject_IdAndId_AcademicYear(
            Long teacherId, Long subjectId, String academicYear
    );

    void deleteByTeacher_IdAndSubject_Id(Long teacherId, Long subjectId);
}
