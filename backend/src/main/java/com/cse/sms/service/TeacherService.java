package com.cse.sms.service;

import com.cse.sms.dto.PageResponse;
import com.cse.sms.dto.TeacherRequest;
import com.cse.sms.dto.TeacherResponse;
import com.cse.sms.entity.Teacher;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.TeacherMapper;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** Teacher CRUD with uniqueness checks and owner-aware reads. */
@Service
@Transactional
public class TeacherService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "teacherCode", "fullName", "email", "department", "hireDate", "createdAt"
    );

    private final TeacherRepository teacherRepository;
    private final TeacherMapper mapper;
    private final AccessControlService accessControl;

    public TeacherService(
            TeacherRepository teacherRepository,
            TeacherMapper mapper,
            AccessControlService accessControl
    ) {
        this.teacherRepository = teacherRepository;
        this.mapper = mapper;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public PageResponse<TeacherResponse> search(
            String search, int page, int size, String sortBy, String direction,
            CustomUserDetails principal
    ) {
        accessControl.requireAdmin(principal);

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field)
        );

        return PageResponse.from(teacherRepository.search(search, pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public TeacherResponse getById(Long id, CustomUserDetails principal) {
        Teacher teacher = findTeacher(id);
        accessControl.canAccessTeacher(principal, id);
        return mapper.toResponse(teacher);
    }

    public TeacherResponse create(TeacherRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        if (teacherRepository.existsByTeacherCode(request.getTeacherCode())) {
            throw new DuplicateResourceException(
                    "Teacher with code " + request.getTeacherCode() + " already exists"
            );
        }
        if (teacherRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Teacher with email " + request.getEmail() + " already exists"
            );
        }

        return mapper.toResponse(teacherRepository.save(mapper.toEntity(request)));
    }

    public TeacherResponse update(Long id, TeacherRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        Teacher teacher = findTeacher(id);
        if (!teacher.getTeacherCode().equals(request.getTeacherCode())
                && teacherRepository.existsByTeacherCode(request.getTeacherCode())) {
            throw new DuplicateResourceException(
                    "Teacher with code " + request.getTeacherCode() + " already exists"
            );
        }
        if (!teacher.getEmail().equals(request.getEmail())
                && teacherRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "Teacher with email " + request.getEmail() + " already exists"
            );
        }

        mapper.updateEntity(teacher, request);
        return mapper.toResponse(teacherRepository.save(teacher));
    }

    public void delete(Long id, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        teacherRepository.delete(findTeacher(id));
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", id));
    }
}
