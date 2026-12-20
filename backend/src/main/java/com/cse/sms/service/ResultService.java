package com.cse.sms.service;

import com.cse.sms.dto.GradeResult;
import com.cse.sms.dto.MarkResponse;
import com.cse.sms.dto.ReportCardResponse;
import com.cse.sms.dto.ReportCardSubjectResponse;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.repository.MarkRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Role-safe result listing and report-card assembly with central grade rules. */
@Service
@Transactional(readOnly = true)
public class ResultService {

    private final MarkRepository markRepository;
    private final StudentRepository studentRepository;
    private final AccessControlService accessControl;
    private final MarkService markService;
    private final GradeService gradeService;

    public ResultService(
            MarkRepository markRepository,
            StudentRepository studentRepository,
            AccessControlService accessControl,
            MarkService markService,
            GradeService gradeService
    ) {
        this.markRepository = markRepository;
        this.studentRepository = studentRepository;
        this.accessControl = accessControl;
        this.markService = markService;
        this.gradeService = gradeService;
    }

    public List<MarkResponse> getMarks(Long studentId, CustomUserDetails principal) {
        accessControl.canAccessStudent(principal, studentId);
        return markService.getByStudent(studentId, principal);
    }

    public ReportCardResponse getReportCard(
            Long studentId, String academicYear, Integer semester, CustomUserDetails principal
    ) {
        requireAdminOrOwnerStudent(principal, studentId);
        Student student = findStudent(studentId);

        String year = academicYear == null || academicYear.isBlank()
                ? latestAcademicYear(studentId)
                : academicYear;

        List<Mark> marks = year == null
                ? List.of()
                : markRepository.findByStudent_IdAndAcademicYear(studentId, year);
        if (semester != null) {
            marks = marks.stream()
                    .filter(mark -> semester.equals(mark.getSemester()))
                    .toList();
        }

        Map<Long, SubjectTotals> totalsBySubject = new LinkedHashMap<>();
        BigDecimal totalObtained = BigDecimal.ZERO;
        BigDecimal totalMaximum = BigDecimal.ZERO;

        for (Mark mark : marks) {
            if (mark.getSubject() == null || mark.getSubject().getId() == null) {
                continue;
            }
            BigDecimal obtained = valueOrZero(mark.getMarksObtained());
            BigDecimal maximum = valueOrZero(mark.getMaximumMarks());
            totalsBySubject
                    .computeIfAbsent(mark.getSubject().getId(), id -> new SubjectTotals(mark))
                    .add(obtained, maximum);
            totalObtained = totalObtained.add(obtained);
            totalMaximum = totalMaximum.add(maximum);
        }

        List<ReportCardSubjectResponse> rows = new ArrayList<>();
        for (SubjectTotals totals : totalsBySubject.values()) {
            GradeResult grade = gradeService.calculate(totals.obtained, totals.maximum);
            rows.add(ReportCardSubjectResponse.builder()
                    .subjectId(totals.subjectId)
                    .subjectCode(totals.subjectCode)
                    .subjectName(totals.subjectName)
                    .credits(totals.credits)
                    .examinationType(null)
                    .marksObtained(scale2(totals.obtained))
                    .maximumMarks(scale2(totals.maximum))
                    .percentage(grade.getPercentage())
                    .grade(grade.getGrade())
                    .gradePoints(grade.getGradePoints())
                    .build());
        }

        GradeResult overall = gradeService.calculate(totalObtained, totalMaximum);
        return ReportCardResponse.builder()
                .studentId(student.getId())
                .studentName(student.getFullName())
                .rollNumber(student.getRollNumber())
                .courseName(student.getCourse() == null ? null : student.getCourse().getName())
                .academicYear(year)
                .semester(semester)
                .subjects(rows)
                .gpa(gradeService.calculateGpa(rows))
                .totalMarksObtained(scale2(totalObtained))
                .totalMaximumMarks(scale2(totalMaximum))
                .overallPercentage(overall.getPercentage())
                .overallGrade(overall.getGrade())
                .build();
    }

    private String latestAcademicYear(Long studentId) {
        return markRepository.findByStudent_IdOrderByAcademicYearDesc(studentId).stream()
                .map(Mark::getAcademicYear)
                .filter(year -> year != null && !year.isBlank())
                .findFirst()
                .orElse(null);
    }

    private void requireAdminOrOwnerStudent(CustomUserDetails principal, Long studentId) {
        if (principal == null) {
            throw new ForbiddenException("Report cards require authentication");
        }
        if (principal.getRole() == Role.ADMIN) {
            return;
        }
        if (principal.getRole() == Role.STUDENT
                && principal.getStudentId() != null
                && principal.getStudentId().equals(studentId)) {
            return;
        }
        throw new ForbiddenException("You cannot access this report card");
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal scale2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** One report-card line per subject; all examination components are summed. */
    private static class SubjectTotals {

        private final Long subjectId;
        private final String subjectCode;
        private final String subjectName;
        private final Integer credits;
        private BigDecimal obtained = BigDecimal.ZERO;
        private BigDecimal maximum = BigDecimal.ZERO;

        private SubjectTotals(Mark mark) {
            this.subjectId = mark.getSubject().getId();
            this.subjectCode = mark.getSubject().getCode();
            this.subjectName = mark.getSubject().getName();
            this.credits = mark.getSubject().getCredits();
        }

        private void add(BigDecimal obtainedMarks, BigDecimal maximumMarks) {
            this.obtained = this.obtained.add(obtainedMarks);
            this.maximum = this.maximum.add(maximumMarks);
        }
    }
}
