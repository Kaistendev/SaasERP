package dev.kaisten.SaasErp.service.hr.impl;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.hr.Department;
import dev.kaisten.SaasErp.domain.hr.Employee;
import dev.kaisten.SaasErp.domain.hr.Position;
import dev.kaisten.SaasErp.dto.hr.request.EmployeeRequest;
import dev.kaisten.SaasErp.dto.hr.response.EmployeeResponse;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.hr.EmployeeMapper;
import dev.kaisten.SaasErp.repository.hr.DepartmentRepository;
import dev.kaisten.SaasErp.repository.hr.EmployeeRepository;
import dev.kaisten.SaasErp.repository.hr.PositionRepository;
import dev.kaisten.SaasErp.service.hr.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final EmployeeMapper employeeMapper;

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES_CACHE, allEntries = true)
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.getDepartmentId()));

        Position position = positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new ResourceNotFoundException("Position not found with id: " + request.getPositionId()));

        Employee employee = employeeMapper.toEntity(request);
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setActive(true);

        employee = employeeRepository.save(employee);
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.EMPLOYEES_CACHE, key = "#id")
    public EmployeeResponse getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .map(employeeMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toResponse);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES_CACHE, allEntries = true)
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        Department department = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + request.getDepartmentId()));

        Position position = positionRepository.findById(request.getPositionId())
                .orElseThrow(() -> new ResourceNotFoundException("Position not found with id: " + request.getPositionId()));

        employeeMapper.updateEntityFromRequest(request, employee);
        employee.setDepartment(department);
        employee.setPosition(position);

        employee = employeeRepository.save(employee);
        return employeeMapper.toResponse(employee);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.EMPLOYEES_CACHE, allEntries = true)
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }
}
