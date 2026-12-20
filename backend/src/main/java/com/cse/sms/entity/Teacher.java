package com.cse.sms.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Teacher profile. The login identity is owned by {@link User}. */
@Entity
@Table(
        name = "teachers",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_teachers_code", columnNames = "teacher_code"),
                @UniqueConstraint(name = "uk_teachers_email", columnNames = "email")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Teacher extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "teacher_code", nullable = false, length = 50)
    private String teacherCode;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "phone", length = 30)
    private String phone;

    @Column(name = "department", length = 150)
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_status", nullable = false, length = 20)
    private EmploymentStatus employmentStatus = EmploymentStatus.ACTIVE;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @OneToOne(mappedBy = "teacher", fetch = FetchType.LAZY)
    private User user;

    @OneToMany(mappedBy = "teacher")
    private List<TeacherSubject> subjectAssignments = new ArrayList<>();

    @OneToMany(mappedBy = "markedByTeacher")
    private List<Attendance> markedAttendance = new ArrayList<>();

    @OneToMany(mappedBy = "recordedByTeacher")
    private List<Mark> recordedMarks = new ArrayList<>();

    public void assign(TeacherSubject assignment) {
        subjectAssignments.add(assignment);
        assignment.setTeacher(this);
    }
}
