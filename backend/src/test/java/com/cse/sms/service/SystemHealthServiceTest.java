package com.cse.sms.service;

import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** JUnit 5 + Mockito service test pattern for Phase 2+. */
@ExtendWith(MockitoExtension.class)
class SystemHealthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private SystemHealthService service;

    @Test
    void getStatusReturnsUp() {
        assertEquals("UP", service.getStatus());
    }

    @Test
    void getEntityCountsReadsEveryRepository() {
        when(userRepository.count()).thenReturn(5L);
        when(studentRepository.count()).thenReturn(20L);
        when(teacherRepository.count()).thenReturn(4L);
        when(courseRepository.count()).thenReturn(3L);
        when(subjectRepository.count()).thenReturn(12L);

        Map<String, Long> counts = service.getEntityCounts();

        assertEquals(5, counts.size());
        assertEquals(5L, counts.get("users"));
        assertEquals(20L, counts.get("students"));
        assertEquals(4L, counts.get("teachers"));
        assertEquals(3L, counts.get("courses"));
        assertEquals(12L, counts.get("subjects"));

        verify(userRepository).count();
        verify(studentRepository).count();
        verify(teacherRepository).count();
        verify(courseRepository).count();
        verify(subjectRepository).count();
    }
}
