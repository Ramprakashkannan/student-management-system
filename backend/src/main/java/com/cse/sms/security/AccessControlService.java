package com.cse.sms.security;

import com.cse.sms.entity.Role;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Central backend authorization checks.
 *
 * <p>URL rules in SecurityConfig answer "is this role allowed at all"; this service
 * answers "is this specific user allowed to see or change this specific record".</p>
 */
@Service
@Transactional(readOnly = true)
public class AccessControlService {

    private final TeacherSubjectRepository teacherSubjectRepository;
    private final StudentSubjectRepository studentSubjectRepository;

    public AccessControlService(
            TeacherSubjectRepository teacherSubjectRepository,
            StudentSubjectRepository studentSubjectRepository
    ) {
        this.teacherSubjectRepository = teacherSubjectRepository;
        this.studentSubjectRepository = studentSubjectRepository;
    }

    public void requireAdmin(CustomUserDetails principal) {
        if (!isAdmin(principal)) {
            throw new ForbiddenException("Admin role is required");
        }
    }

    public void requireAdminOrTeacher(CustomUserDetails principal) {
        if (!isAdmin(principal) && !isTeacher(principal)) {
            throw new ForbiddenException("Admin or Teacher role is required");
        }
    }

    public void canAccessStudent(CustomUserDetails principal, Long studentId) {
        if (isAdmin(principal)) {
            return;
        }

        if (isTeacher(principal)) {
            boolean assigned = studentSubjectRepository.findByStudent_Id(studentId).stream()
                    .anyMatch(enrollment -> enrollment.getSubject() != null
                            && teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(
                                    principal.getTeacherId(), enrollment.getSubject().getId()
                            ));
            if (assigned) {
                return;
            }
            throw new ForbiddenException("You are not assigned to this student");
        }

        if (isStudent(principal)
                && principal.getStudentId() != null
                && principal.getStudentId().equals(studentId)) {
            return;
        }

        throw new ForbiddenException("You cannot access this student record");
    }

    public void canAccessTeacher(CustomUserDetails principal, Long teacherId) {
        if (isAdmin(principal)) {
            return;
        }
        if (isTeacher(principal)
                && principal.getTeacherId() != null
                && principal.getTeacherId().equals(teacherId)) {
            return;
        }
        throw new ForbiddenException("You cannot access this teacher record");
    }

    public void canAccessSubject(CustomUserDetails principal, Long subjectId) {
        if (isAdmin(principal)) {
            return;
        }
        if (isTeacher(principal)
                && teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(
                        principal.getTeacherId(), subjectId
                )) {
            return;
        }
        if (isStudent(principal)
                && studentSubjectRepository.existsByStudent_IdAndSubject_Id(
                        principal.getStudentId(), subjectId
                )) {
            return;
        }
        throw new ForbiddenException("You cannot access this subject");
    }

    public void requireTeacherForSubject(CustomUserDetails principal, Long subjectId) {
        if (isAdmin(principal)) {
            return;
        }
        if (isTeacher(principal)
                && teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(
                        principal.getTeacherId(), subjectId
                )) {
            return;
        }
        throw new ForbiddenException("You are not assigned to this subject");
    }

    public void requireEnrolledStudentForSubject(CustomUserDetails principal, Long subjectId) {
        if (isAdmin(principal)) {
            return;
        }
        if (isStudent(principal)
                && studentSubjectRepository.existsByStudent_IdAndSubject_Id(
                        principal.getStudentId(), subjectId
                )) {
            return;
        }
        throw new ForbiddenException("You are not enrolled in this subject");
    }

    private boolean isAdmin(CustomUserDetails principal) {
        return principal != null && principal.getRole() == Role.ADMIN;
    }

    private boolean isTeacher(CustomUserDetails principal) {
        return principal != null && principal.getRole() == Role.TEACHER;
    }

    private boolean isStudent(CustomUserDetails principal) {
        return principal != null && principal.getRole() == Role.STUDENT;
    }
}
