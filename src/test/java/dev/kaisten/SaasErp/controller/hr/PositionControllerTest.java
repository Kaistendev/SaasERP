package dev.kaisten.SaasErp.controller.hr;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.hr.request.PositionRequest;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import dev.kaisten.SaasErp.security.CustomUserDetailsService;
import dev.kaisten.SaasErp.security.JwtAuthenticationEntryPoint;
import dev.kaisten.SaasErp.security.JwtAuthenticationFilter;
import dev.kaisten.SaasErp.service.hr.PositionService;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PositionController.class)
@AutoConfigureMockMvc(addFilters = false)
class PositionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PositionService positionService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private PositionRequest validRequest;
    private PositionResponse positionResponse;

    @BeforeEach
    void setUp() {
        validRequest = PositionRequest.builder()
                .title("Software Engineer")
                .description("Develops software solutions")
                .baseSalary(new BigDecimal("5000.00"))
                .build();

        positionResponse = PositionResponse.builder()
                .id(1L)
                .title("Software Engineer")
                .description("Develops software solutions")
                .baseSalary(new BigDecimal("5000.00"))
                .build();
    }

    @Test
    @DisplayName("POST /api/v1/hr/positions - Should create a position and return 201")
    void shouldCreatePosition() throws Exception {
        when(positionService.createPosition(any(PositionRequest.class))).thenReturn(positionResponse);

        mockMvc.perform(post("/api/v1/hr/positions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Software Engineer"))
                .andExpect(jsonPath("$.baseSalary").value(5000.00));

        verify(positionService, times(1)).createPosition(any(PositionRequest.class));
    }

    @Test
    @DisplayName("GET /api/v1/hr/positions/{id} - Should return a position")
    void shouldReturnPositionById() throws Exception {
        when(positionService.getPositionById(1L)).thenReturn(positionResponse);

        mockMvc.perform(get("/api/v1/hr/positions/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Software Engineer"));

        verify(positionService, times(1)).getPositionById(1L);
    }

    @Test
    @DisplayName("GET /api/v1/hr/positions - Should return a page of positions")
    void shouldReturnAllPositions() throws Exception {
        when(positionService.getAllPositions(any())).thenReturn(new PageImpl<>(List.of(positionResponse)));

        mockMvc.perform(get("/api/v1/hr/positions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Software Engineer"));
    }

    @Test
    @DisplayName("PUT /api/v1/hr/positions/{id} - Should update a position")
    void shouldUpdatePosition() throws Exception {
        when(positionService.updatePosition(eq(1L), any(PositionRequest.class))).thenReturn(positionResponse);

        mockMvc.perform(put("/api/v1/hr/positions/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Software Engineer"));

        verify(positionService, times(1)).updatePosition(eq(1L), any(PositionRequest.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/hr/positions/{id} - Should return 204 No Content")
    void shouldDeletePosition() throws Exception {
        doNothing().when(positionService).deletePosition(1L);

        mockMvc.perform(delete("/api/v1/hr/positions/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(positionService, times(1)).deletePosition(1L);
    }

    @Test
    @DisplayName("POST /api/v1/hr/positions - Should return 400 when title is blank")
    void shouldFailValidationWhenTitleIsBlank() throws Exception {
        PositionRequest invalidRequest = PositionRequest.builder()
                .title("")
                .baseSalary(new BigDecimal("5000.00"))
                .build();

        mockMvc.perform(post("/api/v1/hr/positions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(positionService, never()).createPosition(any());
    }

    @Test
    @DisplayName("POST /api/v1/hr/positions - Should return 400 when baseSalary is null")
    void shouldFailValidationWhenBaseSalaryIsNull() throws Exception {
        PositionRequest invalidRequest = PositionRequest.builder()
                .title("Software Engineer")
                .baseSalary(null)
                .build();

        mockMvc.perform(post("/api/v1/hr/positions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(positionService, never()).createPosition(any());
    }
}
