package com.cse.sms.service;

import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.StudentEnrollmentRequest;
import com.cse.sms.dto.SubjectRequest;
import com.cse.sms.dto.SubjectResponse;
import com.cse.sms.dto.TeacherAssignmentRequest;
import com.cse.sms.dto.TeacherSubjectResponse;
import com.cse.sms.dto.StudentSubjectResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.StudentSubject;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.TeacherSubject;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.exception.UnauthorizedException;
import com.cse.sms.mapper.StudentSubjectMapper;
import com.cse.sms.mapper.SubjectMapper;
import com.cse.sms.mapper.TeacherSubjectMapper;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Subject CRUD, role-filtered listing, teacher assignment, and student enrollment. */
@Service
@Transactional
public class SubjectService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "code", "name", "semester", "credits", "createdAt"
    );

    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final StudentSubjectRepository studentSubjectRepository;
    private final SubjectMapper mapper;
    private final TeacherSubjectMapper teacherSubjectMapper;
    private final StudentSubjectMapper studentSubjectMapper;
    private final AccessControlService accessControl;

    public SubjectService(
            SubjectRepository subjectRepository,
            CourseRepository courseRepository,
            TeacherRepository teacherRepository,
            StudentRepository studentRepository,
            TeacherSubjectRepository teacherSubjectRepository,
            StudentSubjectRepository studentSubjectRepository,
            SubjectMapper mapper,
            TeacherSubjectMapper teacherSubjectMapper,
            StudentSubjectMapper studentSubjectMapper,
            AccessControlService accessControl
    ) {
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.teacherSubjectRepository = teacherSubjectRepository;
        this.studentSubjectRepository = studentSubjectRepository;
        this.mapper = mapper;
        this.teacherSubjectMapper = teacherSubjectMapper;
        this.studentSubjectMapper = studentSubjectMapper;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public PageResponse<SubjectResponse> search(
            String search, int page, int size, String sortBy, String direction,
            CustomUserDetails principal
    ) {
        requireAuthenticated(principal);

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field)
        );

        Page<Subject> subjects;
        if (principal.getRole() == Role.ADMIN) {
            subjects = subjectRepository.search(search, pageable);
        } else if (principal.getRole() == Role.TEACHER) {
            List<Long> ids = teacherSubjectRepository.findByTeacher_Id(principal.getTeacherId())
                    .stream().map(assignment -> assignment.getSubject().getId()).toList();
            List<Subject> filtered = subjectRepository.findAllById(ids).stream()
                    .filter(subject -> matchesSearch(subject, search))
                    .toList();
            subjects = paginate(filtered, pageable);
        } else {
            List<Long> ids = studentSubjectRepository.findByStudent_Id(principal.getStudentId())
                    .stream().map(enrollment -> enrollment.getSubject().getId()).toList();
            List<Subject> filtered = subjectRepository.findAllById(ids).stream()
                    .filter(subject -> matchesSearch(subject, search))
                    .toList();
            subjects = paginate(filtered, pageable);
        }

        return PageResponse.from(subjects.map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public SubjectResponse getById(Long id, CustomUserDetails principal) {
        Subject subject = findSubject(id);
        accessControl.canAccessSubject(principal, id);
        return mapper.toResponse(subject);
    }

    public SubjectResponse create(SubjectRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        ensureCodeAvailable(request.getCode(), null);

        Subject subject = mapper.toEntity(request, findCourse(request.getCourseId()));
        return mapper.toResponse(subjectRepository.save(subject));
    }

    public SubjectResponse update(Long id, SubjectRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        Subject subject = findSubject(id);
        ensureCodeAvailable(request.getCode(), id);
        mapper.updateEntity(subject, request, findCourse(request.getCourseId()));
        return mapper.toResponse(subjectRepository.save(subject));
    }

    public void delete(Long id, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        subjectRepository.delete(findSubject(id));
    }

    public TeacherSubjectResponse assignTeacher(
            Long subjectId, Long teacherId, TeacherAssignmentRequest request,
            CustomUserDetails principal
    ) {
        accessControl.requireAdmin(principal);

        Subject subject = findSubject(subjectId);
        Teacher teacher = findTeacher(teacherId);
        String year = request.getAcademicYear();

        if (teacherSubjectRepository.existsByTeacher_IdAndSubject_IdAndId_AcademicYear(
                teacherId, subjectId, year)) {
            throw new DuplicateResourceException(
                    "Teacher is already assigned to this subject for " + year
            );
        }

        TeacherSubject assignment = new TeacherSubject(teacher, subject, year);
        return teacherSubjectMapper.toResponse(teacherSubjectRepository.save(assignment));
    }

    public StudentSubjectResponse enrollStudent(
            Long subjectId, Long studentId, StudentEnrollmentRequest request,
            CustomUserDetails principal
    ) {
        accessControl.requireAdmin(principal);

        Subject subject = findSubject(subjectId);
        Student student = findStudent(studentId);
        ensureSameCourse(student, subject);

        String year = request.getAcademicYear();
        if (studentSubjectRepository.findByStudent_IdAndSubject_IdAndId_AcademicYear(
                studentId, subjectId, year).isPresent()) {
            throw new DuplicateResourceException(
                    "Student is already enrolled in this subject for " + year
            );
        }

        StudentSubject enrollment = new StudentSubject(
                student, subject, year, request.getSemester()
        );
        enrollment.setEnrollmentStatus(request.getEnrollmentStatus());
        return studentSubjectMapper.toResponse(studentSubjectRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<TeacherSubjectResponse> getAssignedTeachers(
            Long subjectId, CustomUserDetails principal
    ) {
        Subject subject = findSubject(subjectId);
        accessControl.canAccessSubject(principal, subjectId);
        return teacherSubjectRepository.findBySubject_Id(subject.getId()).stream()
                .map(teacherSubjectMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentSubjectResponse> getEnrolledStudents(
            Long subjectId, CustomUserDetails principal
    ) {
        Subject subject = findSubject(subjectId);
        accessControl.canAccessSubject(principal, subjectId);
        return studentSubjectRepository.findBySubject_Id(subject.getId()).stream()
                .map(studentSubjectMapper::toResponse)
                .toList();
    }

    public void unassignTeacher(Long subjectId, Long teacherId, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        findSubject(subjectId);
        findTeacher(teacherId);
        teacherSubjectRepository.deleteByTeacher_IdAndSubject_Id(teacherId, subjectId);
    }

    public void unenrollStudent(Long subjectId, Long studentId, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        findSubject(subjectId);
        findStudent(studentId);
        studentSubjectRepository.deleteByStudent_IdAndSubject_Id(studentId, subjectId);
    }

    private void ensureCodeAvailable(String code, Long currentSubjectId) {
        subjectRepository.findByCode(code)
                .filter(subject -> !subject.getId().equals(currentSubjectId))
                .ifPresent(subject -> {
                    throw new DuplicateResourceException(
                            "Subject with code " + code + " already exists"
                    );
                });
    }

    private void ensureSameCourse(Student student, Subject subject) {
        if (student.getCourse() == null || subject.getCourse() == null
                || !student.getCourse().getId().equals(subject.getCourse().getId())) {
            throw new BadRequestException("Student and subject must belong to the same course");
        }
    }

    private Page<Subject> paginate(List<Subject> subjects, Pageable pageable) {
        List<Subject> sorted = new ArrayList<>(subjects);
        if (pageable.getSort().isSorted()) {
            Sort.Order order = pageable.getSort().iterator().next();
            Comparator<Subject> comparator = subjectComparator(order.getProperty());
            sorted.sort(order.isDescending() ? comparator.reversed() : comparator);
        }

        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }

    private Comparator<Subject> subjectComparator(String field) {
        return switch (field) {
            case "code" -> Comparator.comparing(
                    Subject::getCode, Comparator.nullsLast(String::compareTo)
            );
            case "name" -> Comparator.comparing(
                    Subject::getName, Comparator.nullsLast(String::compareTo)
            );
            case "semester" -> Comparator.comparing(
                    Subject::getSemester, Comparator.nullsLast(Integer::compareTo)
            );
            case "credits" -> Comparator.comparing(
                    Subject::getCredits, Comparator.nullsLast(Integer::compareTo)
            );
            case "createdAt" -> Comparator.comparing(
                    Subject::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())
            );
            default -> Comparator.comparing(
                    Subject::getId, Comparator.nullsLast(Long::compareTo)
            );
        };
    }

    private boolean matchesSearch(Subject subject, String search) {
        if (search == null || search.isBlank()) {
            return true;
        }
        String value = search.toLowerCase();
        return subject.getCode().toLowerCase().contains(value)
                || subject.getName().toLowerCase().contains(value);
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Subject", id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", id));
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }

    private void requireAuthenticated(CustomUserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required");
        }
    }
}
