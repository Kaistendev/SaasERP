package dev.kaisten.SaasErp.controller.inventory;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.inventory.InventoryStockDto;
import dev.kaisten.SaasErp.service.inventory.stock.InventoryStockService;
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

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryStockController.class)
@AutoConfigureMockMvc(addFilters = false)
class InventoryStockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InventoryStockService inventoryStockService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private InventoryStockDto inventoryStockDto;

    @BeforeEach
    void setUp() {
        inventoryStockDto = InventoryStockDto.builder()
                .id(1L)
                .productId(1L)
                .warehouseId(1L)
                .quantity(new BigDecimal("50.00"))
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/inventory-stocks - Should return list of inventory stocks")
    void shouldReturnAllStocks() throws Exception {
        when(inventoryStockService.findAll()).thenReturn(List.of(inventoryStockDto));

        mockMvc.perform(get("/api/v1/inventory-stocks"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].quantity").value(50.0));

        verify(inventoryStockService, times(1)).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/inventory-stocks/{id} - Should return an inventory stock")
    void shouldReturnStockById() throws Exception {
        when(inventoryStockService.findById(1L)).thenReturn(inventoryStockDto);

        mockMvc.perform(get("/api/v1/inventory-stocks/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(50.0));

        verify(inventoryStockService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("POST /api/v1/inventory-stocks - Should create a new inventory stock")
    void shouldCreateStock() throws Exception {
        when(inventoryStockService.create(any(InventoryStockDto.class))).thenReturn(inventoryStockDto);

        mockMvc.perform(post("/api/v1/inventory-stocks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventoryStockDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(50.0));

        verify(inventoryStockService, times(1)).create(any(InventoryStockDto.class));
    }

    @Test
    @DisplayName("PUT /api/v1/inventory-stocks/{id} - Should update an inventory stock")
    void shouldUpdateStock() throws Exception {
        when(inventoryStockService.update(eq(1L), any(InventoryStockDto.class))).thenReturn(inventoryStockDto);

        mockMvc.perform(put("/api/v1/inventory-stocks/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventoryStockDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(50.0));

        verify(inventoryStockService, times(1)).update(eq(1L), any(InventoryStockDto.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/inventory-stocks/{id} - Should delete an inventory stock")
    void shouldDeleteStock() throws Exception {
        doNothing().when(inventoryStockService).delete(1L);

        mockMvc.perform(delete("/api/v1/inventory-stocks/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(inventoryStockService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("POST /api/v1/inventory-stocks - Should fail validation if quantity is negative")
    void shouldFailValidation() throws Exception {
        inventoryStockDto.setQuantity(new BigDecimal("-1.00")); // Invalid quantity

        mockMvc.perform(post("/api/v1/inventory-stocks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventoryStockDto)))
                .andExpect(status().isBadRequest());

        verify(inventoryStockService, never()).create(any(InventoryStockDto.class));
    }
}
