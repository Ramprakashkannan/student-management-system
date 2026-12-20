package com.cse.sms.controller;

import com.cse.sms.dto.ApiResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.StudentRequest;
import com.cse.sms.dto.StudentResponse;
import com.cse.sms.security.CustomUserDetails;
import com.cse.sms.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import com.cse.sms.dto.CsvImportResult;
import com.cse.sms.service.StudentCsvService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import org.springframework.web.multipart.MultipartFile;

/** Student profile HTTP endpoints. Business rules stay in {@link StudentService}. */
@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Student profile management")
public class StudentController {

    private final StudentService service;
    private final StudentCsvService csvService;

    public StudentController(StudentService service, StudentCsvService csvService) {
        this.service = service;
        this.csvService = csvService;
    }

    @GetMapping
    @Operation(summary = "List students", description = "Admin/Teacher only. Supports search, pagination, and sorting.")
    public ApiResponse<PageResponse<StudentResponse>> search(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.search(search, page, size, sortBy, direction, principal));
    }

    @GetMapping("/export")
    @Operation(summary = "Export students to CSV", description = "Admin/Teacher only. Returns a UTF-8 CSV file.")
    public ResponseEntity<byte[]> export(@AuthenticationPrincipal CustomUserDetails principal)
            throws java.io.IOException {
        byte[] csv = csvService.exportStudents(principal).getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"students.csv\"")
                .body(csv);
    }

    @PostMapping(value = "/import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Import students from CSV", description = "Admin only. Invalid rows are skipped and reported.")
    public ApiResponse<CsvImportResult> importStudents(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal CustomUserDetails principal
    ) throws java.io.IOException {
        return ApiResponse.ok(csvService.importStudents(file, principal), "CSV import finished");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by id", description = "Admin, assigned Teacher, or the owning Student.")
    public ApiResponse<StudentResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.getById(id, principal));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create student", description = "Admin only.")
    public ApiResponse<StudentResponse> create(
            @Valid @RequestBody StudentRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.create(request, principal), "Student created");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update student", description = "Admin only.")
    public ApiResponse<StudentResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody StudentRequest request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ApiResponse.ok(service.update(id, request, principal), "Student updated");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete student", description = "Admin only.")
    public ApiResponse<Void> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        service.delete(id, principal);
        return ApiResponse.<Void>ok(null, "Student deleted");
    }
}
