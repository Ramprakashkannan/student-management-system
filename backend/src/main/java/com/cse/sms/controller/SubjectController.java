package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.StudentEnrollmentRequest;
import com.cse.sms.dto.StudentSubjectResponse;
import com.cse.sms.dto.SubjectRequest;
import com.cse.sms.dto.SubjectResponse;
import com.cse.sms.dto.TeacherAssignmentRequest;
import com.cse.sms.dto.TeacherSubjectResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.SubjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Subject CRUD plus teacher assignment and student enrollment endpoints. */
@RestController
@RequestMapping("/api/subjects")
@Tag(name = "Subjects", description = "Subjects, teacher assignments, and student enrollments")
public class SubjectController {

    private final SubjectService service;

    public SubjectController(SubjectService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List subjects", description = "Admin sees all; Teacher sees assigned subjects; Student sees enrolled subjects.")
    public ApiResponse<PageResponse<SubjectResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.search(search, page, size, sortBy, direction, principal));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get subject by id", description = "Admin, assigned Teacher, or enrolled Student.")
    public ApiResponse<SubjectResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getById(id, principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create subject", description = "Admin only.")
    public ApiResponse<SubjectResponse> create(
            @Valid @RequestBody SubjectRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.create(request, principal), "Subject created");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update subject", description = "Admin only.")
    public ApiResponse<SubjectResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SubjectRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Subject updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete subject", description = "Admin only.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Subject deleted");
    }

    @PostMapping("/{subjectId}/teachers/{teacherId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Assign teacher to subject", description = "Admin only.")
    public ApiResponse<TeacherSubjectResponse> assignTeacher(
            @PathVariable Long subjectId,
            @PathVariable Long teacherId,
            @Valid @RequestBody TeacherAssignmentRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(
                service.assignTeacher(subjectId, teacherId, request, principal),
                "Teacher assigned to subject"
        );
    }

    @PostMapping("/{subjectId}/students/{studentId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Enroll student in subject", description = "Admin only. Student and subject must be in the same course.")
    public ApiResponse<StudentSubjectResponse> enrollStudent(
            @PathVariable Long subjectId,
            @PathVariable Long studentId,
            @Valid @RequestBody StudentEnrollmentRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(
                service.enrollStudent(subjectId, studentId, request, principal),
                "Student enrolled in subject"
        );
    }

    @GetMapping("/{subjectId}/teachers")
    @Operation(summary = "List assigned teachers", description = "Admin, assigned Teacher, or enrolled Student.")
    public ApiResponse<List<TeacherSubjectResponse>> getAssignedTeachers(
            @PathVariable Long subjectId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getAssignedTeachers(subjectId, principal));
    }

    @GetMapping("/{subjectId}/students")
    @Operation(summary = "List enrolled students", description = "Admin, assigned Teacher, or enrolled Student.")
    public ApiResponse<List<StudentSubjectResponse>> getEnrolledStudents(
            @PathVariable Long subjectId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getEnrolledStudents(subjectId, principal));
    }

    @DeleteMapping("/{subjectId}/teachers/{teacherId}")
    @Operation(summary = "Unassign teacher", description = "Admin only.")
    public ApiResponse<Void> unassignTeacher(
            @PathVariable Long subjectId,
            @PathVariable Long teacherId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.unassignTeacher(subjectId, teacherId, principal);
        return ApiResponse.<Void>ok(null, "Teacher unassigned");
    }

    @DeleteMapping("/{subjectId}/students/{studentId}")
    @Operation(summary = "Unenroll student", description = "Admin only.")
    public ApiResponse<Void> unenrollStudent(
            @PathVariable Long subjectId,
            @PathVariable Long studentId,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.unenrollStudent(subjectId, studentId, principal);
        return ApiResponse.<Void>ok(null, "Student unenrolled");
    }
}
