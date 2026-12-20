package com.cse.sms.service;

import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Provides lightweight foundation-level diagnostics.
 *
 * <p>This service establishes the unit-testing pattern for all Phase 4 services.
 * It is not a public controller endpoint.</p>
 */
@Service
@Transactional(readOnly = true)
public class SystemHealthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;

    public SystemHealthService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            SubjectRepository subjectRepository
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    public String getStatus() {
        return "UP";
    }

    public Map<String, Long> getEntityCounts() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("users", userRepository.count());
        counts.put("students", studentRepository.count());
        counts.put("teachers", teacherRepository.count());
        counts.put("courses", courseRepository.count());
        counts.put("subjects", subjectRepository.count());
        return counts;
    }
}
