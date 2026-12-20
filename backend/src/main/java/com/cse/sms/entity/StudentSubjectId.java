package com.cse.sms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

/** Composite primary key for student_subjects. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class StudentSubjectId implements Serializable {

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "academic_year", nullable = false, length = 9)
    private String academicYear;

    public StudentSubjectId(Long studentId, Long subjectId, String academicYear) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.academicYear = academicYear;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof StudentSubjectId that)) {
            return false;
        }
        return Objects.equals(studentId, that.studentId)
                && Objects.equals(subjectId, that.subjectId)
                && Objects.equals(academicYear, that.academicYear);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, subjectId, academicYear);
    }
}
