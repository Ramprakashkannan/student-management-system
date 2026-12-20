package com.cse.sms.service;

import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.ResetPasswordRequest;
import com.cse.sms.dto.UserRequest;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.User;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.UserMapper;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Set;

/**
 * Administrative account management.
 *
 * <p>Passwords are hashed with BCrypt before they reach the database and the
 * hash is never returned by any API response.</p>
 */
@Service
@Transactional
public class UserService {

    private static final Set<String> SORT_FIELDS = Set.of("id", "email", "role", "createdAt");

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final AccessControlService accessControl;

    public UserService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            UserMapper mapper,
            PasswordEncoder passwordEncoder,
            AccessControlService accessControl
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> search(
            String search, int page, int size, String sortBy, String direction,
            CustomUserDetails principal
    ) {
        accessControl.requireAdmin(principal);

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field)
        );

        return PageResponse.from(userRepository.search(search, pageable).map(mapper::toResponse));
    }

    public UserResponse create(UserRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty()) {
            throw new BadRequestException("Email is required");
        }
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("An account with email " + email + " already exists");
        }

        Student student = null;
        Teacher teacher = null;
        Role role = request.getRole();

        if (role == Role.STUDENT) {
            if (request.getStudentId() == null) {
                throw new BadRequestException("Select the student profile for this account");
            }
            if (request.getTeacherId() != null) {
                throw new BadRequestException("A student account cannot be linked to a teacher profile");
            }
            student = studentRepository.findById(request.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Student not found with id: " + request.getStudentId()
                    ));
            if (userRepository.findByStudent_Id(student.getId()).isPresent()) {
                throw new DuplicateResourceException(
                        "This student already has a login account"
                );
            }
        } else if (role == Role.TEACHER) {
            if (request.getTeacherId() == null) {
                throw new BadRequestException("Select the teacher profile for this account");
            }
            if (request.getStudentId() != null) {
                throw new BadRequestException("A teacher account cannot be linked to a student profile");
            }
            teacher = teacherRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Teacher not found with id: " + request.getTeacherId()
                    ));
            if (userRepository.findByTeacher_Id(teacher.getId()).isPresent()) {
                throw new DuplicateResourceException(
                        "This teacher already has a login account"
                );
            }
        } else if (role == Role.ADMIN) {
            if (request.getStudentId() != null || request.getTeacherId() != null) {
                throw new BadRequestException("An admin account must not be linked to a profile");
            }
        } else {
            throw new BadRequestException("Select a valid role");
        }

        request.setEmail(email);
        String passwordHash = passwordEncoder.encode(request.getPassword());
        User saved = userRepository.save(mapper.toEntity(request, student, teacher, passwordHash));
        return mapper.toResponse(saved);
    }

    public UserResponse resetPassword(Long id, ResetPasswordRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        return mapper.toResponse(userRepository.save(user));
    }
}
