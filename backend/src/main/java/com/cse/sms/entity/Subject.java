package com.cse.sms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/** Subject belonging to a course and semester. */
@Entity
@Table(
        name = "subjects",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_subjects_code", columnNames = "code"),
                @UniqueConstraint(name = "uk_subjects_course_code", columnNames = {"course_id", "code"}),
                @UniqueConstraint(name = "uk_subjects_course_semester_name",
                        columnNames = {"course_id", "semester", "name"})
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Subject extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "code", nullable = false, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "semester", nullable = false)
    private Integer semester;

    @Column(name = "credits", nullable = false)
    private Integer credits = 3;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AcademicStatus status = AcademicStatus.ACTIVE;

    @OneToMany(mappedBy = "subject")
    private List<TeacherSubject> teacherAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "subject")
    private List<StudentSubject> studentEnrollments = new ArrayList<>();

    @OneToMany(mappedBy = "subject")
    private List<Attendance> attendanceRecords = new ArrayList<>();

    @OneToMany(mappedBy = "subject")
    private List<Mark> marks = new ArrayList<>();
}
