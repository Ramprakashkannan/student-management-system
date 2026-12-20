package com.cse.sms.service;

import com.cse.sms.dto.FeeRequest;
import com.cse.sms.dto.FeeResponse;
import com.cse.sms.entity.Fee;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.mapper.FeeMapper;
import com.cse.sms.repository.FeeRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests admin-only fee writes and student ownership on fee reads. */
@ExtendWith(MockitoExtension.class)
class FeeServiceTest {

    @Mock
    private FeeRepository feeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private FeeMapper mapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private FeeService service;

    @Test
    void adminCanCreateFeeAndStudentIsNotified() {
        Student student = new Student();
        student.setId(2L);
        Fee fee = new Fee();
        fee.setId(9L);
        fee.setStudent(student);
        fee.setFeeType("Tuition");
        fee.setInvoiceNumber("INV-TEST-1");
        fee.setDueDate(LocalDate.of(2026, 12, 31));

        when(feeRepository.existsByInvoiceNumber("INV-TEST-1")).thenReturn(false);
        when(studentRepository.findById(2L)).thenReturn(Optional.of(student));
        when(mapper.toEntity(any(FeeRequest.class), eq(student))).thenReturn(fee);
        when(feeRepository.save(fee)).thenReturn(fee);
        when(mapper.toResponse(fee)).thenReturn(FeeResponse.builder().id(9L).build());

        assertEquals(9L, service.create(request(), principal(Role.ADMIN, null)).getId());
        verify(notificationService)
                .notifyStudent(eq(2L), eq("FEE"), anyString(), anyString(), eq(9L));
    }

    @Test
    void studentCannotCreateFee() {
        assertThrows(
                ForbiddenException.class,
                () -> service.create(request(), principal(Role.STUDENT, 2L))
        );
        verify(feeRepository, never()).save(any());
    }

    @Test
    void studentSearchIsLimitedToOwnInvoices() {
        CustomUserDetails student = principal(Role.STUDENT, 5L);
        when(feeRepository.findByStudent_Id(eq(5L), any(Pageable.class))).thenReturn(Page.empty());

        assertEquals(0, service.search(null, 0, 10, "id", "asc", student).getTotalElements());
        verify(feeRepository).findByStudent_Id(eq(5L), any(Pageable.class));
    }

    @Test
    void studentCannotOpenAnotherStudentsFee() {
        Student owner = new Student();
        owner.setId(2L);
        Fee fee = new Fee();
        fee.setId(9L);
        fee.setStudent(owner);
        when(feeRepository.findById(9L)).thenReturn(Optional.of(fee));

        assertThrows(
                ForbiddenException.class,
                () -> service.getById(9L, principal(Role.STUDENT, 5L))
        );
    }

    private FeeRequest request() {
        FeeRequest request = new FeeRequest();
        request.setStudentId(2L);
        request.setFeeType("Tuition");
        request.setAmount(java.math.BigDecimal.valueOf(100));
        request.setDueDate(LocalDate.of(2026, 12, 31));
        request.setStatus(com.cse.sms.entity.FeeStatus.PENDING);
        request.setInvoiceNumber("INV-TEST-1");
        return request;
    }

    private CustomUserDetails principal(Role role, Long studentId) {
        com.cse.sms.entity.User user = new com.cse.sms.entity.User();
        user.setId(7L);
        user.setEmail("user@example.com");
        user.setPasswordHash("unused");
        user.setRole(role);
        user.setEnabled(true);
        if (studentId != null) {
            Student student = new Student();
            student.setId(studentId);
            user.setStudent(student);
        }
        return new CustomUserDetails(user);
    }
}
