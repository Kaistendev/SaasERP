package dev.kaisten.SaasErp.service.hr.impl;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.hr.Department;
import dev.kaisten.SaasErp.dto.hr.request.DepartmentRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.hr.DepartmentMapper;
import dev.kaisten.SaasErp.repository.hr.DepartmentRepository;
import dev.kaisten.SaasErp.service.hr.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.DEPARTMENTS_CACHE, allEntries = true)
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        Department department = departmentMapper.toEntity(request);
        department = departmentRepository.save(department);
        return departmentMapper.toResponse(department);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.DEPARTMENTS_CACHE, key = "#id")
    public DepartmentResponse getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .map(departmentMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentResponse> getAllDepartments(Pageable pageable) {
        return departmentRepository.findAll(pageable)
                .map(departmentMapper::toResponse);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.DEPARTMENTS_CACHE, allEntries = true)
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        departmentMapper.updateEntityFromRequest(request, department);
        department = departmentRepository.save(department);

        return departmentMapper.toResponse(department);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.DEPARTMENTS_CACHE, allEntries = true)
    public void deleteDepartment(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department not found with id: " + id);
        }
        departmentRepository.deleteById(id);
    }
}
