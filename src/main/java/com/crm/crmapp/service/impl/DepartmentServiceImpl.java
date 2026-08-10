package com.crm.crmapp.service.impl;

import com.crm.crmapp.dto.request.DepartmentRequest;
import com.crm.crmapp.dto.response.DepartmentResponse;
import com.crm.crmapp.entity.Department;
import com.crm.crmapp.exception.BusinessRuleException;
import com.crm.crmapp.exception.ResourceNotFoundException;
import com.crm.crmapp.repository.DepartmentRepository;
import com.crm.crmapp.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public DepartmentResponse create(DepartmentRequest request) {
        if (departmentRepository.existsByName(request.getName())) {
            throw new BusinessRuleException("Department already exists: " + request.getName());
        }
        Department department = Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();
        return toResponse(departmentRepository.save(department));
    }

    @Override
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = findEntity(id);
        department.setName(request.getName());
        department.setDescription(request.getDescription());
        return toResponse(departmentRepository.save(department));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAll() {
        return departmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Override
    public void delete(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Department", id);
        }
        departmentRepository.deleteById(id);
    }

    private Department findEntity(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Department", id));
    }

    private DepartmentResponse toResponse(Department d) {
        return DepartmentResponse.builder().id(d.getId()).name(d.getName()).description(d.getDescription()).build();
    }
}
