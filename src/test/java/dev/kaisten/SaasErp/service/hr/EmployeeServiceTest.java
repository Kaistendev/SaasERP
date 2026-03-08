package dev.kaisten.SaasErp.service.hr;

import dev.kaisten.SaasErp.domain.hr.Department;
import dev.kaisten.SaasErp.domain.hr.Employee;
import dev.kaisten.SaasErp.domain.hr.Position;
import dev.kaisten.SaasErp.dto.hr.request.EmployeeRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import dev.kaisten.SaasErp.dto.hr.response.EmployeeResponse;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.hr.EmployeeMapper;
import dev.kaisten.SaasErp.repository.hr.DepartmentRepository;
import dev.kaisten.SaasErp.repository.hr.EmployeeRepository;
import dev.kaisten.SaasErp.repository.hr.PositionRepository;
import dev.kaisten.SaasErp.service.hr.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeRequest employeeRequest;
    private EmployeeResponse employeeResponse;
    private Department department;
    private Position position;

    @BeforeEach
    void setUp() {
        department = Department.builder()
                .name("Engineering")
                .build();

        position = Position.builder()
                .title("Software Engineer")
                .baseSalary(new BigDecimal("5000.00"))
                .build();

        employeeRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1-555-1234")
                .hireDate(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("4500.00"))
                .departmentId(1L)
                .positionId(1L)
                .build();

        employee = Employee.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .hireDate(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("4500.00"))
                .active(true)
                .department(department)
                .position(position)
                .build();

        employeeResponse = EmployeeResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .salary(new BigDecimal("4500.00"))
                .active(true)
                .department(DepartmentResponse.builder().name("Engineering").build())
                .position(PositionResponse.builder().title("Software Engineer").build())
                .build();
    }

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create an employee when department and position exist")
        void shouldCreateEmployee() {
            when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
            when(positionRepository.findById(1L)).thenReturn(Optional.of(position));
            when(employeeMapper.toEntity(employeeRequest)).thenReturn(employee);
            when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
            when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

            EmployeeResponse result = employeeService.createEmployee(employeeRequest);

            assertThat(result).isNotNull();
            assertThat(result.getFirstName()).isEqualTo("John");
            assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
            verify(employeeRepository, times(1)).save(any(Employee.class));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when department not found on create")
        void shouldThrowWhenDepartmentNotFound() {
            when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.createEmployee(employeeRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Department");

            verify(employeeRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when position not found on create")
        void shouldThrowWhenPositionNotFound() {
            when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
            when(positionRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.createEmployee(employeeRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Position");

            verify(employeeRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return an employee by id")
        void shouldReturnEmployeeById() {
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

            EmployeeResponse result = employeeService.getEmployeeById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
            verify(employeeRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when employee not found")
        void shouldThrowWhenEmployeeNotFound() {
            when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("Should return a page of employees")
        void shouldReturnAllEmployees() {
            PageRequest pageable = PageRequest.of(0, 10);
            Page<Employee> page = new PageImpl<>(List.of(employee));
            when(employeeRepository.findAll(pageable)).thenReturn(page);
            when(employeeMapper.toResponse(any(Employee.class))).thenReturn(employeeResponse);

            Page<EmployeeResponse> result = employeeService.getAllEmployees(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("Should update an existing employee")
        void shouldUpdateEmployee() {
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
            when(positionRepository.findById(1L)).thenReturn(Optional.of(position));
            when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
            when(employeeMapper.toResponse(employee)).thenReturn(employeeResponse);

            EmployeeResponse result = employeeService.updateEmployee(1L, employeeRequest);

            assertThat(result).isNotNull();
            verify(employeeMapper, times(1)).updateEntityFromRequest(employeeRequest, employee);
            verify(employeeRepository, times(1)).save(employee);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when updating a non-existing employee")
        void shouldThrowWhenEmployeeNotFound() {
            when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.updateEmployee(99L, employeeRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when department not found on update")
        void shouldThrowWhenDepartmentNotFound() {
            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(departmentRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.updateEmployee(1L, employeeRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Department");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete an existing employee")
        void shouldDeleteEmployee() {
            when(employeeRepository.existsById(1L)).thenReturn(true);

            employeeService.deleteEmployee(1L);

            verify(employeeRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting a non-existing employee")
        void shouldThrowWhenDeletingNonExisting() {
            when(employeeRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");

            verify(employeeRepository, never()).deleteById(any());
        }
    }
}
