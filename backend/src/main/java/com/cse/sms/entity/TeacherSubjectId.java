package com.cse.sms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

/** Composite primary key for teacher_subjects. */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class TeacherSubjectId implements Serializable {

    @Column(name = "teacher_id", nullable = false)
    private Long teacherId;

    @Column(name = "subject_id", nullable = false)
    private Long subjectId;

    @Column(name = "academic_year", nullable = false, length = 9)
    private String academicYear;

    public TeacherSubjectId(Long teacherId, Long subjectId, String academicYear) {
        this.teacherId = teacherId;
        this.subjectId = subjectId;
        this.academicYear = academicYear;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TeacherSubjectId that)) {
            return false;
        }
        return Objects.equals(teacherId, that.teacherId)
                && Objects.equals(subjectId, that.subjectId)
                && Objects.equals(academicYear, that.academicYear);
    }

    @Override
    public int hashCode() {
        return Objects.hash(teacherId, subjectId, academicYear);
    }
}
