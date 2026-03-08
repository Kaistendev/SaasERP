package dev.kaisten.SaasErp.controller.hr;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.hr.request.EmployeeRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import dev.kaisten.SaasErp.dto.hr.response.EmployeeResponse;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import dev.kaisten.SaasErp.security.CustomUserDetailsService;
import dev.kaisten.SaasErp.security.JwtAuthenticationEntryPoint;
import dev.kaisten.SaasErp.security.JwtAuthenticationFilter;
import dev.kaisten.SaasErp.service.hr.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EmployeeService employeeService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeeRequest validRequest;
    private EmployeeResponse employeeResponse;

    @BeforeEach
    void setUp() {
        validRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .phone("+1-555-1234")
                .hireDate(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("4500.00"))
                .departmentId(1L)
                .positionId(1L)
                .build();

        employeeResponse = EmployeeResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .salary(new BigDecimal("4500.00"))
                .active(true)
                .department(DepartmentResponse.builder().id(1L).name("Engineering").build())
                .position(PositionResponse.builder().id(1L).title("Software Engineer").build())
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/hr/employees - Should create an employee and return 201")
    void shouldCreateEmployee() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequest.class))).thenReturn(employeeResponse);

        mockMvc.perform(post("/api/v1/hr/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.active").value(true));

        verify(employeeService, times(1)).createEmployee(any(EmployeeRequest.class));
    }

    @Test
    @DisplayName("GET /api/v1/hr/employees/{id} - Should return an employee")
    void shouldReturnEmployeeById() throws Exception {
        when(employeeService.getEmployeeById(1L)).thenReturn(employeeResponse);

        mockMvc.perform(get("/api/v1/hr/employees/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.department.name").value("Engineering"));

        verify(employeeService, times(1)).getEmployeeById(1L);
    }

    @Test
    @DisplayName("GET /api/v1/hr/employees - Should return a page of employees")
    void shouldReturnAllEmployees() throws Exception {
        when(employeeService.getAllEmployees(any())).thenReturn(new PageImpl<>(List.of(employeeResponse)));

        mockMvc.perform(get("/api/v1/hr/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("john.doe@example.com"));
    }

    @Test
    @DisplayName("PUT /api/v1/hr/employees/{id} - Should update an employee")
    void shouldUpdateEmployee() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any(EmployeeRequest.class))).thenReturn(employeeResponse);

        mockMvc.perform(put("/api/v1/hr/employees/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("John"));

        verify(employeeService, times(1)).updateEmployee(eq(1L), any(EmployeeRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/hr/employees/{id} - Should return 204 No Content")
    void shouldDeleteEmployee() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/v1/hr/employees/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(employeeService, times(1)).deleteEmployee(1L);
    }

    @Test
    @DisplayName("POST /api/v1/hr/employees - Should return 400 when email is invalid")
    void shouldFailValidationWhenEmailIsInvalid() throws Exception {
        EmployeeRequest invalidRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("not-a-valid-email")
                .hireDate(LocalDate.of(2024, 1, 15))
                .salary(new BigDecimal("4500.00"))
                .departmentId(1L)
                .positionId(1L)
                .build();

        mockMvc.perform(post("/api/v1/hr/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any());
    }

    @Test
    @DisplayName("POST /api/v1/hr/employees - Should return 400 when required fields are missing")
    void shouldFailValidationWhenRequiredFieldsMissing() throws Exception {
        EmployeeRequest invalidRequest = EmployeeRequest.builder()
                .firstName("")      // @NotBlank
                .email("a@b.com")
                .build();           // lastName, hireDate, salary, departmentId, positionId all null

        mockMvc.perform(post("/api/v1/hr/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(employeeService, never()).createEmployee(any());
    }
}
