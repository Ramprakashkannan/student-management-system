package com.cse.sms.mapper;

import com.cse.sms.dto.StudentRequest;
import com.cse.sms.dto.StudentResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.User;
import org.springframework.stereotype.Component;

/** Manual mapping between Student entities and API DTOs. */
@Component
public class StudentMapper {

    public Student toEntity(StudentRequest request, Course course) {
        if (request == null) {
            return null;
        }
        Student student = new Student();
        updateEntity(student, request, course);
        return student;
    }

    public void updateEntity(Student student, StudentRequest request, Course course) {
        student.setRollNumber(request.getRollNumber());
        student.setFullName(request.getFullName());
        student.setEmail(request.getEmail());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setGender(request.getGender());
        student.setPhone(request.getPhone());
        student.setAddress(request.getAddress());
        student.setAdmissionDate(request.getAdmissionDate());
        student.setStatus(request.getStatus());
        student.setCourse(course);
    }

    public StudentResponse toResponse(Student student) {
        if (student == null) {
            return null;
        }

        Course course = student.getCourse();
        User user = student.getUser();

        return StudentResponse.builder()
                .id(student.getId())
                .rollNumber(student.getRollNumber())
                .fullName(student.getFullName())
                .email(student.getEmail())
                .dateOfBirth(student.getDateOfBirth())
                .gender(student.getGender())
                .phone(student.getPhone())
                .address(student.getAddress())
                .admissionDate(student.getAdmissionDate())
                .status(student.getStatus())
                .courseId(course == null ? null : course.getId())
                .courseName(course == null ? null : course.getName())
                .userId(user == null ? null : user.getId())
                .createdAt(student.getCreatedAt())
                .updatedAt(student.getUpdatedAt())
                .build();
    }
}
