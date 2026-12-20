package com.cse.sms.service;

import com.cse.sms.dto.UserRequest;
import com.cse.sms.dto.UserResponse;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.User;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.mapper.UserMapper;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests that new accounts are admin-only, BCrypt-hashed, and safely linked to profiles. */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private UserMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccessControlService accessControl;

    @InjectMocks
    private UserService service;

    private CustomUserDetails admin() {
        User user = new User();
        user.setId(1L);
        user.setEmail("admin@sms.local");
        user.setRole(Role.ADMIN);
        user.setEnabled(true);
        return new CustomUserDetails(user);
    }

    private UserRequest request(Role role) {
        UserRequest request = new UserRequest();
        request.setEmail("  New.User@Example.com  ");
        request.setPassword("Student@123");
        request.setRole(role);
        request.setEnabled(true);
        return request;
    }

    @Test
    void createAdminStoresHashedPasswordAndSafeResponse() {
        UserRequest request = request(Role.ADMIN);
        User entity = new User();
        entity.setId(9L);
        UserResponse response = UserResponse.builder().id(9L).email("new.user@example.com").role(Role.ADMIN).build();

        when(passwordEncoder.encode("Student@123")).thenReturn("bcrypt-hash");
        when(mapper.toEntity(any(UserRequest.class), any(), any(), anyString())).thenReturn(entity);
        when(userRepository.save(entity)).thenReturn(entity);
        when(mapper.toResponse(entity)).thenReturn(response);

        UserResponse result = service.create(request, admin());

        assertEquals(9L, result.getId());
        assertEquals("new.user@example.com", result.getEmail());

        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(mapper).toEntity(any(UserRequest.class), any(), any(), hash.capture());
        assertEquals("bcrypt-hash", hash.getValue());
        assertEquals("new.user@example.com", request.getEmail());
    }

    @Test
    void createStudentLinksProfileAndRejectsAlreadyLinkedProfile() {
        UserRequest request = request(Role.STUDENT);
        request.setStudentId(4L);

        Student student = new Student();
        student.setId(4L);
        User entity = new User();
        when(studentRepository.findById(4L)).thenReturn(Optional.of(student));
        when(userRepository.findByStudent_Id(4L)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("bcrypt-hash");
        when(mapper.toEntity(any(UserRequest.class), any(), any(), anyString())).thenReturn(entity);
        when(userRepository.save(entity)).thenReturn(entity);

        service.create(request, admin());

        ArgumentCaptor<Student> linked = ArgumentCaptor.forClass(Student.class);
        verify(mapper).toEntity(any(UserRequest.class), linked.capture(), any(), anyString());
        assertEquals(4L, linked.getValue().getId());

        when(userRepository.findByStudent_Id(4L)).thenReturn(Optional.of(new User()));
        assertThrows(DuplicateResourceException.class, () -> service.create(request, admin()));
    }

    @Test
    void createTeacherLinksProfile() {
        UserRequest request = request(Role.TEACHER);
        request.setTeacherId(6L);

        Teacher teacher = new Teacher();
        teacher.setId(6L);
        User entity = new User();
        when(teacherRepository.findById(6L)).thenReturn(Optional.of(teacher));
        when(passwordEncoder.encode(anyString())).thenReturn("bcrypt-hash");
        when(mapper.toEntity(any(UserRequest.class), any(), any(), anyString())).thenReturn(entity);
        when(userRepository.save(entity)).thenReturn(entity);

        service.create(request, admin());

        ArgumentCaptor<Teacher> linked = ArgumentCaptor.forClass(Teacher.class);
        verify(mapper).toEntity(any(UserRequest.class), any(), linked.capture(), anyString());
        assertEquals(6L, linked.getValue().getId());
        verify(userRepository).save(entity);
    }

    @Test
    void createWithDuplicateEmailIsRejectedBeforeHashing() {
        when(userRepository.existsByEmail("new.user@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.create(request(Role.ADMIN), admin()));

        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createStudentWithoutProfileIsRejected() {
        assertThrows(BadRequestException.class, () -> service.create(request(Role.STUDENT), admin()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createAdminWithProfileIsRejected() {
        UserRequest request = request(Role.ADMIN);
        request.setStudentId(3L);

        assertThrows(BadRequestException.class, () -> service.create(request, admin()));
    }

    @Test
    void createByNonAdminIsRejected() {
        doThrow(new ForbiddenException("Admin role is required"))
                .when(accessControl).requireAdmin(any());

        assertThrows(ForbiddenException.class, () -> service.create(request(Role.ADMIN), admin()));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createWithoutRoleIsRejected() {
        UserRequest request = request(null);

        assertThrows(BadRequestException.class, () -> service.create(request, admin()));
        verify(userRepository, never()).save(any(User.class));
    }
}
