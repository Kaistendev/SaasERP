package dev.kaisten.SaasErp.controller.inventory;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.inventory.WarehouseDto;
import dev.kaisten.SaasErp.service.inventory.warehouse.WarehouseService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.kaisten.SaasErp.security.CustomUserDetailsService;
import dev.kaisten.SaasErp.security.JwtAuthenticationEntryPoint;
import dev.kaisten.SaasErp.security.JwtAuthenticationFilter;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WarehouseController.class)
@AutoConfigureMockMvc(addFilters = false)
class WarehouseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WarehouseService warehouseService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private WarehouseDto warehouseDto;

    @BeforeEach
    void setUp() {
        warehouseDto = WarehouseDto.builder()
                .id(1L)
                .name("Main Warehouse")
                .location("New York")
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/warehouses - Should return list of warehouses")
    void shouldReturnAllWarehouses() throws Exception {
        when(warehouseService.findAll()).thenReturn(List.of(warehouseDto));

        mockMvc.perform(get("/api/v1/warehouses"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].name").value("Main Warehouse"));

        verify(warehouseService, times(1)).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/warehouses/{id} - Should return a warehouse")
    void shouldReturnWarehouseById() throws Exception {
        when(warehouseService.findById(1L)).thenReturn(warehouseDto);

        mockMvc.perform(get("/api/v1/warehouses/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Main Warehouse"));

        verify(warehouseService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("POST /api/v1/warehouses - Should create a new warehouse")
    void shouldCreateWarehouse() throws Exception {
        when(warehouseService.create(any(WarehouseDto.class))).thenReturn(warehouseDto);

        mockMvc.perform(post("/api/v1/warehouses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(warehouseDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Main Warehouse"));

        verify(warehouseService, times(1)).create(any(WarehouseDto.class));
    }

    @Test
    @DisplayName("PUT /api/v1/warehouses/{id} - Should update a warehouse")
    void shouldUpdateWarehouse() throws Exception {
        when(warehouseService.update(eq(1L), any(WarehouseDto.class))).thenReturn(warehouseDto);

        mockMvc.perform(put("/api/v1/warehouses/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(warehouseDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Main Warehouse"));

        verify(warehouseService, times(1)).update(eq(1L), any(WarehouseDto.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/warehouses/{id} - Should delete a warehouse")
    void shouldDeleteWarehouse() throws Exception {
        doNothing().when(warehouseService).delete(1L);

        mockMvc.perform(delete("/api/v1/warehouses/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(warehouseService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("POST /api/v1/warehouses - Should fail validation if name is blank")
    void shouldFailValidation() throws Exception {
        warehouseDto.setName(""); // Invalid name

        mockMvc.perform(post("/api/v1/warehouses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(warehouseDto)))
                .andExpect(status().isBadRequest());

        verify(warehouseService, never()).create(any(WarehouseDto.class));
    }
}
