package com.cse.sms.repository;

import com.cse.sms.entity.AcademicStatus;
import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.AttendanceStatus;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.EmploymentStatus;
import com.cse.sms.entity.ExaminationType;
import com.cse.sms.entity.Gender;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.StudentStatus;
import com.cse.sms.entity.StudentSubject;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.TeacherSubject;
import com.cse.sms.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Verifies the JPA relationship mappings and repository queries with an
 * in-memory H2 database. Production still uses MySQL 8.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:sms-relationships;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect",
        "spring.jpa.open-in-view=false"
})
class RepositoryRelationshipTest {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeacherSubjectRepository teacherSubjectRepository;

    @Autowired
    private StudentSubjectRepository studentSubjectRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private MarkRepository markRepository;

    @Test
    void relatedRecordsCanBeSavedAndQueriedThroughRepositories() {
        Course course = courseRepository.saveAndFlush(
                new Course("CSE", "Computer Science", "Main program", 4)
        );

        Student student = new Student();
        student.setRollNumber("CSE-001");
        student.setFullName("Test Student");
        student.setEmail("student.relation@sms.local");
        student.setDateOfBirth(LocalDate.of(2004, 5, 10));
        student.setGender(Gender.MALE);
        student.setAdmissionDate(LocalDate.of(2026, 1, 10));
        student.setStatus(StudentStatus.ACTIVE);
        student.setCourse(course);
        student = studentRepository.saveAndFlush(student);

        Subject subject = new Subject();
        subject.setCode("CSE-301");
        subject.setName("Database Systems");
        subject.setCourse(course);
        subject.setSemester(3);
        subject.setCredits(3);
        subject.setStatus(AcademicStatus.ACTIVE);
        subject = subjectRepository.saveAndFlush(subject);

        Teacher teacher = new Teacher();
        teacher.setTeacherCode("T-001");
        teacher.setFullName("Test Teacher");
        teacher.setEmail("teacher.relation@sms.local");
        teacher.setDepartment("CSE");
        teacher.setEmploymentStatus(EmploymentStatus.ACTIVE);
        teacher.setHireDate(LocalDate.of(2020, 8, 1));
        teacher = teacherRepository.saveAndFlush(teacher);

        User user = new User();
        user.setEmail("student.relation@sms.local");
        user.setPasswordHash("test-only-hash");
        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        user.setStudent(student);
        userRepository.saveAndFlush(user);

        teacherSubjectRepository.saveAndFlush(
                new TeacherSubject(teacher, subject, "2026-2027")
        );

        StudentSubject enrollment = new StudentSubject(student, subject, "2026-2027", 3);
        enrollment.setSemester(3);
        studentSubjectRepository.saveAndFlush(enrollment);

        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setAttendanceDate(LocalDate.of(2026, 9, 15));
        attendance.setStatus(AttendanceStatus.PRESENT);
        attendance.setMarkedByTeacher(teacher);
        attendanceRepository.saveAndFlush(attendance);

        Mark mark = new Mark();
        mark.setStudent(student);
        mark.setSubject(subject);
        mark.setExaminationType(ExaminationType.MIDTERM);
        mark.setMarksObtained(new BigDecimal("78.50"));
        mark.setMaximumMarks(new BigDecimal("100.00"));
        mark.setExamDate(LocalDate.of(2026, 10, 2));
        mark.setAcademicYear("2026-2027");
        mark.setSemester(3);
        mark.setRecordedByTeacher(teacher);
        markRepository.saveAndFlush(mark);

        Long studentId = student.getId();
        Long subjectId = subject.getId();
        Long teacherId = teacher.getId();

        assertThat(courseRepository.findById(course.getId())).isPresent();
        assertThat(userRepository.findByStudent_Id(studentId)).isPresent();
        assertThat(userRepository.findByEmail("student.relation@sms.local")).isPresent();
        assertThat(teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(teacherId, subjectId)).isTrue();
        assertThat(studentSubjectRepository.existsByStudent_IdAndSubject_Id(studentId, subjectId)).isTrue();
        assertThat(attendanceRepository.findByStudent_IdOrderByAttendanceDateDesc(studentId)).hasSize(1);
        assertThat(markRepository.findByStudent_IdAndAcademicYear(studentId, "2026-2027")).hasSize(1);
    }

    @Test
    void duplicateAttendanceIsRejectedByUniqueConstraint() {
        Course course = courseRepository.saveAndFlush(
                new Course("EEE", "Electrical Engineering", "Second program", 4)
        );

        Student student = new Student();
        student.setRollNumber("EEE-001");
        student.setFullName("Duplicate Test Student");
        student.setEmail("student.duplicate@sms.local");
        student.setDateOfBirth(LocalDate.of(2005, 3, 20));
        student.setGender(Gender.FEMALE);
        student.setAdmissionDate(LocalDate.of(2026, 1, 12));
        student.setStatus(StudentStatus.ACTIVE);
        student.setCourse(course);
        student = studentRepository.saveAndFlush(student);

        Subject subject = new Subject();
        subject.setCode("EEE-201");
        subject.setName("Circuits");
        subject.setCourse(course);
        subject.setSemester(2);
        subject.setCredits(3);
        subject.setStatus(AcademicStatus.ACTIVE);
        subject = subjectRepository.saveAndFlush(subject);

        LocalDate date = LocalDate.of(2026, 11, 3);

        Attendance first = new Attendance();
        first.setStudent(student);
        first.setSubject(subject);
        first.setAttendanceDate(date);
        first.setStatus(AttendanceStatus.PRESENT);
        attendanceRepository.saveAndFlush(first);

        Attendance duplicate = new Attendance();
        duplicate.setStudent(student);
        duplicate.setSubject(subject);
        duplicate.setAttendanceDate(date);
        duplicate.setStatus(AttendanceStatus.ABSENT);

        assertThatThrownBy(() -> attendanceRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
