package com.cse.sms.service;

import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.StudentRequest;
import com.cse.sms.dto.StudentResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Student;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.StudentMapper;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** Student CRUD with validated pagination, uniqueness checks, and role-aware reads. */
@Service
@Transactional
public class StudentService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "rollNumber", "fullName", "email", "admissionDate", "createdAt"
    );

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper mapper;
    private final AccessControlService accessControl;

    public StudentService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            StudentMapper mapper,
            AccessControlService accessControl
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.mapper = mapper;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> search(
            String search, int page, int size, String sortBy, String direction,
            CustomUserDetails principal
    ) {
        accessControl.requireAdminOrTeacher(principal);

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field)
        );

        return PageResponse.from(studentRepository.search(search, pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public StudentResponse getById(Long id, CustomUserDetails principal) {
        Student student = findStudent(id);
        accessControl.canAccessStudent(principal, id);
        return mapper.toResponse(student);
    }

    public StudentResponse create(StudentRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        if (studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateResourceException(
                    "Student with roll number " + request.getRollNumber() + " already exists"
            );
        }
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Student with email " + request.getEmail() + " already exists"
            );
        }

        Course course = findCourse(request.getCourseId());
        Student student = mapper.toEntity(request, course);
        return mapper.toResponse(studentRepository.save(student));
    }

    public StudentResponse update(Long id, StudentRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        Student student = findStudent(id);
        if (!student.getRollNumber().equals(request.getRollNumber())
                && studentRepository.existsByRollNumber(request.getRollNumber())) {
            throw new DuplicateResourceException(
                    "Student with roll number " + request.getRollNumber() + " already exists"
            );
        }
        if (!student.getEmail().equals(request.getEmail())
                && studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Student with email " + request.getEmail() + " already exists"
            );
        }

        mapper.updateEntity(student, request, findCourse(request.getCourseId()));
        return mapper.toResponse(studentRepository.save(student));
    }

    public void delete(Long id, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        studentRepository.delete(findStudent(id));
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
    }
}
