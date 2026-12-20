package com.cse.sms.mapper;

import com.cse.sms.dto.TeacherRequest;
import com.cse.sms.dto.TeacherResponse;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.User;
import org.springframework.stereotype.Component;

/** Manual mapping between Teacher entities and API DTOs. */
@Component
public class TeacherMapper {

    public Teacher toEntity(TeacherRequest request) {
        if (request == null) {
            return null;
        }
        Teacher teacher = new Teacher();
        updateEntity(teacher, request);
        return teacher;
    }

    public void updateEntity(Teacher teacher, TeacherRequest request) {
        teacher.setTeacherCode(request.getTeacherCode());
        teacher.setFullName(request.getFullName());
        teacher.setEmail(request.getEmail());
        teacher.setPhone(request.getPhone());
        teacher.setDepartment(request.getDepartment());
        teacher.setEmploymentStatus(request.getEmploymentStatus());
        teacher.setHireDate(request.getHireDate());
    }

    public TeacherResponse toResponse(Teacher teacher) {
        if (teacher == null) {
            return null;
        }

        User user = teacher.getUser();

        return TeacherResponse.builder()
                .id(teacher.getId())
                .teacherCode(teacher.getTeacherCode())
                .fullName(teacher.getFullName())
                .email(teacher.getEmail())
                .phone(teacher.getPhone())
                .department(teacher.getDepartment())
                .employmentStatus(teacher.getEmploymentStatus())
                .hireDate(teacher.getHireDate())
                .userId(user == null ? null : user.getId())
                .createdAt(teacher.getCreatedAt())
                .updatedAt(teacher.getUpdatedAt())
                .build();
    }
}
