package com.cse.sms.service;

import com.cse.sms.dto.MarkRequest;
import com.cse.sms.dto.MarkResponse;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.MarkMapper;
import com.cse.sms.repository.MarkRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Mark entry with validation, enrollment checks, duplicate prevention, and record-level RBAC. */
@Service
@Transactional
public class MarkService {

    private final MarkRepository markRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final StudentSubjectRepository studentSubjectRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final MarkMapper mapper;
    private final AccessControlService accessControl;
    private final NotificationService notificationService;

    public MarkService(
            MarkRepository markRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            TeacherRepository teacherRepository,
            StudentSubjectRepository studentSubjectRepository,
            TeacherSubjectRepository teacherSubjectRepository,
            MarkMapper mapper,
            AccessControlService accessControl,
            NotificationService notificationService
    ) {
        this.markRepository = markRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.studentSubjectRepository = studentSubjectRepository;
        this.teacherSubjectRepository = teacherSubjectRepository;
        this.mapper = mapper;
        this.accessControl = accessControl;
        this.notificationService = notificationService;
    }

    public MarkResponse record(MarkRequest request, CustomUserDetails principal) {
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, request.getSubjectId());
        validateMarks(request);
        ensureEnrolled(request.getStudentId(), request.getSubjectId());
        ensureNoDuplicate(null, request);

        Subject subject = findSubject(request.getSubjectId());
        Mark mark = mapper.toEntity(
                request,
                findStudent(request.getStudentId()),
                subject,
                resolveRecordedBy(request, principal)
        );
        Mark saved = markRepository.save(mark);
        notificationService.notifyStudent(
                request.getStudentId(),
                "MARK",
                "New mark recorded",
                "Marks for " + subject.getName() + " are now available.",
                saved.getId()
        );
        return mapper.toResponse(saved);
    }

    public MarkResponse update(Long id, MarkRequest request, CustomUserDetails principal) {
        Mark mark = findMark(id);
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, mark.getSubject().getId());
        if (!mark.getSubject().getId().equals(request.getSubjectId())) {
            accessControl.requireTeacherForSubject(principal, request.getSubjectId());
        }
        validateMarks(request);
        ensureEnrolled(request.getStudentId(), request.getSubjectId());
        ensureNoDuplicate(id, request);

        Subject subject = findSubject(request.getSubjectId());
        mapper.updateEntity(
                mark,
                request,
                findStudent(request.getStudentId()),
                subject,
                resolveRecordedBy(request, principal)
        );
        Mark saved = markRepository.save(mark);
        notificationService.notifyStudent(
                request.getStudentId(),
                "MARK",
                "Marks updated",
                "Marks for " + subject.getName() + " were updated.",
                saved.getId()
        );
        return mapper.toResponse(saved);
    }

    public void delete(Long id, CustomUserDetails principal) {
        Mark mark = findMark(id);
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, mark.getSubject().getId());
        markRepository.delete(mark);
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> getByStudent(Long studentId, CustomUserDetails principal) {
        accessControl.canAccessStudent(principal, studentId);
        return markRepository.findByStudent_IdOrderByAcademicYearDesc(studentId).stream()
                .filter(mark -> isVisibleToPrincipal(mark, principal))
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MarkResponse> getBySubject(Long subjectId, CustomUserDetails principal) {
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, subjectId);
        return markRepository.findBySubject_Id(subjectId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private boolean isVisibleToPrincipal(Mark mark, CustomUserDetails principal) {
        if (principal.getRole() != Role.TEACHER) {
            return true;
        }
        return mark.getSubject() != null
                && teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(
                        principal.getTeacherId(), mark.getSubject().getId()
                );
    }

    private void validateMarks(MarkRequest request) {
        BigDecimal obtained = request.getMarksObtained();
        BigDecimal maximum = request.getMaximumMarks();
        if (obtained != null && maximum != null && obtained.compareTo(maximum) > 0) {
            throw new BadRequestException("Marks obtained cannot be greater than maximum marks");
        }
    }

    private void ensureEnrolled(Long studentId, Long subjectId) {
        if (!studentSubjectRepository.existsByStudent_IdAndSubject_Id(studentId, subjectId)) {
            throw new BadRequestException("Student is not enrolled in this subject");
        }
    }

    private void ensureNoDuplicate(Long currentId, MarkRequest request) {
        boolean duplicate = markRepository.existsByStudent_IdAndSubject_IdAndExaminationTypeAndAcademicYear(
                request.getStudentId(), request.getSubjectId(),
                request.getExaminationType(), request.getAcademicYear()
        );
        if (duplicate && (currentId == null
                || !markRepository.findById(currentId)
                        .filter(existing -> hasSameIdentity(existing, request))
                        .isPresent())) {
            throw new DuplicateResourceException(
                    "Marks already recorded for this student, subject, examination type, and year"
            );
        }
    }

    private boolean hasSameIdentity(Mark mark, MarkRequest request) {
        return mark.getStudent() != null
                && mark.getStudent().getId().equals(request.getStudentId())
                && mark.getSubject() != null
                && mark.getSubject().getId().equals(request.getSubjectId())
                && mark.getExaminationType() == request.getExaminationType()
                && mark.getAcademicYear().equals(request.getAcademicYear());
    }

    private Teacher resolveRecordedBy(MarkRequest request, CustomUserDetails principal) {
        if (principal.getRole() == Role.TEACHER && principal.getTeacherId() != null) {
            return findTeacher(principal.getTeacherId());
        }
        return request.getRecordedByTeacherId() == null
                ? null
                : findTeacher(request.getRecordedByTeacherId());
    }

    private Mark findMark(Long id) {
        return markRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Mark", id));
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Subject", id));
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", id));
    }
}
