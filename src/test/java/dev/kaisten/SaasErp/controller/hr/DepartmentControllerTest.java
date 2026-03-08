package dev.kaisten.SaasErp.controller.hr;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.hr.request.DepartmentRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import dev.kaisten.SaasErp.security.CustomUserDetailsService;
import dev.kaisten.SaasErp.security.JwtAuthenticationEntryPoint;
import dev.kaisten.SaasErp.security.JwtAuthenticationFilter;
import dev.kaisten.SaasErp.service.hr.DepartmentService;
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

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DepartmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService departmentService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private DepartmentRequest validRequest;
    private DepartmentResponse departmentResponse;

    @BeforeEach
    void setUp() {
        validRequest = DepartmentRequest.builder()
                .name("Engineering")
                .description("Software engineering department")
                .build();

        departmentResponse = DepartmentResponse.builder()
                .id(1L)
                .name("Engineering")
                .description("Software engineering department")
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/hr/departments - Should create a department and return 201")
    void shouldCreateDepartment() throws Exception {
        when(departmentService.createDepartment(any(DepartmentRequest.class))).thenReturn(departmentResponse);

        mockMvc.perform(post("/api/v1/hr/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Engineering"))
                .andExpect(jsonPath("$.id").value(1));

        verify(departmentService, times(1)).createDepartment(any(DepartmentRequest.class));
    }

    @Test
    @DisplayName("GET /api/v1/hr/departments/{id} - Should return a department")
    void shouldReturnDepartmentById() throws Exception {
        when(departmentService.getDepartmentById(1L)).thenReturn(departmentResponse);

        mockMvc.perform(get("/api/v1/hr/departments/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Engineering"));

        verify(departmentService, times(1)).getDepartmentById(1L);
    }

    @Test
    @DisplayName("GET /api/v1/hr/departments - Should return a page of departments")
    void shouldReturnAllDepartments() throws Exception {
        when(departmentService.getAllDepartments(any())).thenReturn(new PageImpl<>(List.of(departmentResponse)));

        mockMvc.perform(get("/api/v1/hr/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Engineering"));
    }

    @Test
    @DisplayName("PUT /api/v1/hr/departments/{id} - Should update a department")
    void shouldUpdateDepartment() throws Exception {
        when(departmentService.updateDepartment(eq(1L), any(DepartmentRequest.class))).thenReturn(departmentResponse);

        mockMvc.perform(put("/api/v1/hr/departments/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Engineering"));

        verify(departmentService, times(1)).updateDepartment(eq(1L), any(DepartmentRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/hr/departments/{id} - Should return 204 No Content")
    void shouldDeleteDepartment() throws Exception {
        doNothing().when(departmentService).deleteDepartment(1L);

        mockMvc.perform(delete("/api/v1/hr/departments/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(departmentService, times(1)).deleteDepartment(1L);
    }

    @Test
    @DisplayName("POST /api/v1/hr/departments - Should return 400 when name is blank")
    void shouldFailValidationWhenNameIsBlank() throws Exception {
        DepartmentRequest invalidRequest = DepartmentRequest.builder()
                .name("")
                .build();

        mockMvc.perform(post("/api/v1/hr/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(departmentService, never()).createDepartment(any());
    }
}
