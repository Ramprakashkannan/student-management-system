package com.cse.sms.service;

import com.cse.sms.dto.CsvImportResult;
import com.cse.sms.dto.StudentRequest;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Gender;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.StudentStatus;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Student CSV export and validated bulk import. Admin-only writes are enforced by the service. */
@Service
@Transactional
public class StudentCsvService {

    private static final String[] HEADERS = {
            "rollNumber", "fullName", "email", "dateOfBirth", "gender",
            "phone", "address", "admissionDate", "status", "courseId"
    };

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentService studentService;
    private final AccessControlService accessControl;

    public StudentCsvService(
            StudentRepository studentRepository,
            CourseRepository courseRepository,
            StudentService studentService,
            AccessControlService accessControl
    ) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.studentService = studentService;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public String exportStudents(CustomUserDetails principal) throws IOException {
        accessControl.requireAdminOrTeacher(principal);

        StringWriter writer = new StringWriter();
        CSVFormat format = CSVFormat.DEFAULT.builder().setHeader(HEADERS).build();
        try (CSVPrinter printer = new CSVPrinter(writer, format)) {
            for (Student student : studentRepository.findAll()) {
                printer.printRecord(
                        student.getRollNumber(),
                        student.getFullName(),
                        student.getEmail(),
                        student.getDateOfBirth(),
                        student.getGender(),
                        student.getPhone(),
                        student.getAddress(),
                        student.getAdmissionDate(),
                        student.getStatus(),
                        student.getCourse() == null ? "" : student.getCourse().getId()
                );
            }
        }
        return writer.toString();
    }

    public CsvImportResult importStudents(MultipartFile file, CustomUserDetails principal) throws IOException {
        accessControl.requireAdmin(principal);

        if (file == null || file.isEmpty()) {
            throw new com.cse.sms.exception.BadRequestException("Choose a CSV file first.");
        }

        int imported = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();

        try (InputStreamReader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser parser = format.parse(reader)) {

            if (parser.getHeaderMap() == null || !parser.getHeaderMap().containsKey("rollNumber")) {
                throw new com.cse.sms.exception.BadRequestException(
                        "CSV must have a header row starting with rollNumber."
                );
            }

            int lineNumber = 1;
            for (CSVRecord record : parser) {
                lineNumber++;
                try {
                    StudentRequest request = toRequest(record);
                    studentService.create(request, principal);
                    imported++;
                } catch (RuntimeException ex) {
                    skipped++;
                    if (errors.size() < 20) {
                        errors.add("Row " + lineNumber + ": " + safeMessage(ex));
                    }
                }
            }
        } catch (IllegalArgumentException ex) {
            throw new com.cse.sms.exception.BadRequestException("The CSV file could not be read: " + ex.getMessage());
        }

        return CsvImportResult.builder()
                .imported(imported)
                .skipped(skipped)
                .errors(errors)
                .build();
    }

    private StudentRequest toRequest(CSVRecord record) {
        StudentRequest request = new StudentRequest();
        request.setRollNumber(value(record, "rollNumber"));
        request.setFullName(value(record, "fullName"));
        request.setEmail(value(record, "email"));
        request.setDateOfBirth(date(record, "dateOfBirth"));
        request.setGender(enumValue(Gender.class, value(record, "gender"), "gender"));
        request.setPhone(blankToNull(value(record, "phone")));
        request.setAddress(blankToNull(value(record, "address")));
        request.setAdmissionDate(date(record, "admissionDate"));
        request.setStatus(enumValue(StudentStatus.class, value(record, "status"), "status"));
        request.setCourseId(courseId(value(record, "courseId")));
        return request;
    }

    private Long courseId(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new com.cse.sms.exception.BadRequestException("courseId is required");
        }
        try {
            return Long.valueOf(raw);
        } catch (NumberFormatException ignored) {
            // Allow a course code such as CSE instead of the numeric id.
            Course course = courseRepository.findByCode(raw.trim().toUpperCase(Locale.ROOT))
                    .orElseThrow(() -> new com.cse.sms.exception.BadRequestException(
                            "Unknown course: " + raw
                    ));
            return course.getId();
        }
    }

    private LocalDate date(CSVRecord record, String column) {
        String raw = value(record, column);
        if (raw == null || raw.isBlank()) {
            throw new com.cse.sms.exception.BadRequestException(column + " is required");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new com.cse.sms.exception.BadRequestException(column + " must be YYYY-MM-DD");
        }
    }

    private <T extends Enum<T>> T enumValue(Class<T> type, String raw, String column) {
        if (raw == null || raw.isBlank()) {
            throw new com.cse.sms.exception.BadRequestException(column + " is required");
        }
        try {
            return Enum.valueOf(type, raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new com.cse.sms.exception.BadRequestException("Invalid " + column + ": " + raw);
        }
    }

    private String value(CSVRecord record, String column) {
        if (!record.isMapped(column)) {
            throw new com.cse.sms.exception.BadRequestException("Missing CSV column: " + column);
        }
        return record.get(column);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? "Invalid row" : message;
    }
}
