package dev.kaisten.SaasErp.service.hr;

import dev.kaisten.SaasErp.domain.hr.Department;
import dev.kaisten.SaasErp.dto.hr.request.DepartmentRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.hr.DepartmentMapper;
import dev.kaisten.SaasErp.repository.hr.DepartmentRepository;
import dev.kaisten.SaasErp.service.hr.impl.DepartmentServiceImpl;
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

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private DepartmentMapper departmentMapper;

    @InjectMocks
    private DepartmentServiceImpl departmentService;

    private Department department;
    private DepartmentRequest departmentRequest;
    private DepartmentResponse departmentResponse;

    @BeforeEach
    void setUp() {
        departmentRequest = DepartmentRequest.builder()
                .name("Engineering")
                .description("Software engineering department")
                .build();

        department = Department.builder()
                .name("Engineering")
                .description("Software engineering department")
                .build();

        departmentResponse = DepartmentResponse.builder()
                .id(1L)
                .name("Engineering")
                .description("Software engineering department")
                .build();
    }

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create a department and return its response")
        void shouldCreateDepartment() {
            when(departmentMapper.toEntity(departmentRequest)).thenReturn(department);
            when(departmentRepository.save(any(Department.class))).thenReturn(department);
            when(departmentMapper.toResponse(department)).thenReturn(departmentResponse);

            DepartmentResponse result = departmentService.createDepartment(departmentRequest);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Engineering");
            verify(departmentRepository, times(1)).save(any(Department.class));
        }
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return a department by id")
        void shouldReturnDepartmentById() {
            when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
            when(departmentMapper.toResponse(department)).thenReturn(departmentResponse);

            DepartmentResponse result = departmentService.getDepartmentById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Engineering");
            verify(departmentRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when department not found")
        void shouldThrowWhenDepartmentNotFound() {
            when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> departmentService.getDepartmentById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("Should return a page of departments")
        void shouldReturnAllDepartments() {
            PageRequest pageable = PageRequest.of(0, 10);
            Page<Department> page = new PageImpl<>(List.of(department));
            when(departmentRepository.findAll(pageable)).thenReturn(page);
            when(departmentMapper.toResponse(any(Department.class))).thenReturn(departmentResponse);

            Page<DepartmentResponse> result = departmentService.getAllDepartments(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("Should update an existing department")
        void shouldUpdateDepartment() {
            when(departmentRepository.findById(1L)).thenReturn(Optional.of(department));
            when(departmentRepository.save(any(Department.class))).thenReturn(department);
            when(departmentMapper.toResponse(department)).thenReturn(departmentResponse);

            DepartmentResponse result = departmentService.updateDepartment(1L, departmentRequest);

            assertThat(result).isNotNull();
            verify(departmentMapper, times(1)).updateEntityFromRequest(departmentRequest, department);
            verify(departmentRepository, times(1)).save(department);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when updating a non-existing department")
        void shouldThrowWhenUpdatingNonExisting() {
            when(departmentRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> departmentService.updateDepartment(99L, departmentRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete an existing department")
        void shouldDeleteDepartment() {
            when(departmentRepository.existsById(1L)).thenReturn(true);

            departmentService.deleteDepartment(1L);

            verify(departmentRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting a non-existing department")
        void shouldThrowWhenDeletingNonExisting() {
            when(departmentRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> departmentService.deleteDepartment(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");

            verify(departmentRepository, never()).deleteById(any());
        }
    }
}
