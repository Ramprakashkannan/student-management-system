package com.cse.sms.mapper;

import com.cse.sms.dto.UserRequest;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.User;
import org.springframework.stereotype.Component;

/** Manual mapping between User entities and API DTOs. Password hash is never exposed. */
@Component
public class UserMapper {

    public User toEntity(UserRequest request, Student student, Teacher teacher, String passwordHash) {
        if (request == null) {
            return null;
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordHash);
        user.setRole(request.getRole());
        user.setStudent(student);
        user.setTeacher(teacher);
        user.setEnabled(request.getEnabled() == null || request.getEnabled());
        return user;
    }

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        Student student = user.getStudent();
        Teacher teacher = user.getTeacher();

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .studentId(student == null ? null : student.getId())
                .teacherId(teacher == null ? null : teacher.getId())
                .fullName(student != null ? student.getFullName()
                        : teacher != null ? teacher.getFullName() : null)
                .rollNumber(student == null ? null : student.getRollNumber())
                .teacherCode(teacher == null ? null : teacher.getTeacherCode())
                .phone(student != null ? student.getPhone()
                        : teacher != null ? teacher.getPhone() : null)
                .address(student == null ? null : student.getAddress())
                .department(teacher == null ? null : teacher.getDepartment())
                .lastLoginAt(user.getLastLoginAt())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
