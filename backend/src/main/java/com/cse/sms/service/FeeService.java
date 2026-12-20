package com.cse.sms.service;

import com.cse.sms.dto.FeeRequest;
import com.cse.sms.dto.FeeResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.entity.Fee;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.FeeMapper;
import com.cse.sms.repository.FeeRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** Fee management with Admin writes and read access limited to the owning student. */
@Service
@Transactional
public class FeeService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "feeType", "amount", "dueDate", "status", "invoiceNumber", "createdAt"
    );

    private final FeeRepository feeRepository;
    private final StudentRepository studentRepository;
    private final FeeMapper mapper;
    private final NotificationService notificationService;

    public FeeService(
            FeeRepository feeRepository,
            StudentRepository studentRepository,
            FeeMapper mapper,
            NotificationService notificationService
    ) {
        this.feeRepository = feeRepository;
        this.studentRepository = studentRepository;
        this.mapper = mapper;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public PageResponse<FeeResponse> search(
            String search, int page, int size, String sortBy, String direction,
            CustomUserDetails principal
    ) {
        Pageable pageable = pageable(page, size, sortBy, direction);

        if (isStudent(principal)) {
            Long studentId = principal.getStudentId();
            if (studentId == null) {
                throw new ForbiddenException("Your account is not linked to a student record");
            }
            return PageResponse.from(
                    feeRepository.findByStudent_Id(studentId, pageable).map(mapper::toResponse)
            );
        }
        if (!isAdmin(principal)) {
            throw new ForbiddenException("Fee records are available to admins and the owning student only");
        }
        return PageResponse.from(feeRepository.search(search, pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public FeeResponse getById(Long id, CustomUserDetails principal) {
        Fee fee = findFee(id);
        requireOwnerOrAdmin(principal, fee);
        return mapper.toResponse(fee);
    }

    public FeeResponse create(FeeRequest request, CustomUserDetails principal) {
        requireAdmin(principal);
        if (feeRepository.existsByInvoiceNumber(request.getInvoiceNumber())) {
            throw new DuplicateResourceException(
                    "Invoice number " + request.getInvoiceNumber() + " already exists"
            );
        }

        Fee fee = feeRepository.save(mapper.toEntity(request, findStudent(request.getStudentId())));
        notificationService.notifyStudent(
                request.getStudentId(),
                "FEE",
                "New fee invoice",
                "Invoice " + fee.getInvoiceNumber() + " for " + fee.getFeeType() + " is due "
                        + fee.getDueDate() + ".",
                fee.getId()
        );
        return mapper.toResponse(fee);
    }

    public FeeResponse update(Long id, FeeRequest request, CustomUserDetails principal) {
        requireAdmin(principal);
        Fee fee = findFee(id);
        if (!fee.getInvoiceNumber().equals(request.getInvoiceNumber())
                && feeRepository.existsByInvoiceNumber(request.getInvoiceNumber())) {
            throw new DuplicateResourceException(
                    "Invoice number " + request.getInvoiceNumber() + " already exists"
            );
        }

        mapper.updateEntity(fee, request, findStudent(request.getStudentId()));
        return mapper.toResponse(feeRepository.save(fee));
    }

    public void delete(Long id, CustomUserDetails principal) {
        requireAdmin(principal);
        feeRepository.delete(findFee(id));
    }

    private Pageable pageable(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        return PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field));
    }

    private void requireOwnerOrAdmin(CustomUserDetails principal, Fee fee) {
        if (isAdmin(principal)) {
            return;
        }
        if (isStudent(principal)
                && fee.getStudent() != null
                && principal.getStudentId() != null
                && principal.getStudentId().equals(fee.getStudent().getId())) {
            return;
        }
        throw new ForbiddenException("You cannot access this fee record");
    }

    private void requireAdmin(CustomUserDetails principal) {
        if (!isAdmin(principal)) {
            throw new ForbiddenException("Admin role is required");
        }
    }

    private boolean isAdmin(CustomUserDetails principal) {
        return principal != null && principal.getRole() == Role.ADMIN;
    }

    private boolean isStudent(CustomUserDetails principal) {
        return principal != null && principal.getRole() == Role.STUDENT;
    }

    private Fee findFee(Long id) {
        return feeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Fee", id));
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }
}
