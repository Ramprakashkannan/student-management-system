package com.cse.sms.service;

import com.cse.sms.dto.ProfileUpdateRequest;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.User;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.exception.UnauthorizedException;
import com.cse.sms.mapper.UserMapper;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Limited self-service profile editing. A user can only change contact details
 * on their own linked student or teacher record; role and academic data stay
 * under Admin control.
 */
@Service
@Transactional
public class ProfileService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final UserMapper mapper;

    public ProfileService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            UserMapper mapper
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.mapper = mapper;
    }

    public UserResponse update(ProfileUpdateRequest request, CustomUserDetails principal) {
        if (principal == null) {
            throw new UnauthorizedException("Authentication is required");
        }

        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with id: " + principal.getId()
                ));

        Student student = user.getStudent();
        Teacher teacher = user.getTeacher();

        if (student != null) {
            if (request.getPhone() != null) {
                student.setPhone(clean(request.getPhone()));
            }
            if (request.getAddress() != null) {
                student.setAddress(clean(request.getAddress()));
            }
            studentRepository.save(student);
        } else if (teacher != null) {
            if (request.getPhone() != null) {
                teacher.setPhone(clean(request.getPhone()));
            }
            if (request.getDepartment() != null) {
                teacher.setDepartment(clean(request.getDepartment()));
            }
            teacherRepository.save(teacher);
        } else {
            throw new BadRequestException("No student or teacher profile is linked to this account");
        }

        return mapper.toResponse(user);
    }

    private String clean(String value) {
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
