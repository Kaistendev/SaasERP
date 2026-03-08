package dev.kaisten.SaasErp.controller.inventory;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import dev.kaisten.SaasErp.service.inventory.product.ProductService;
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

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductDto productDto;

    @BeforeEach
    void setUp() {
        productDto = ProductDto.builder()
                .id(1L)
                .name("Laptop")
                .sku("LAP-001")
                .price(new BigDecimal("1000.00"))
                .categoryId(1L)
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/products - Should return list of products")
    void shouldReturnAllProducts() throws Exception {
        when(productService.findAll()).thenReturn(List.of(productDto));

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].sku").value("LAP-001"));

        verify(productService, times(1)).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - Should return a product")
    void shouldReturnProductById() throws Exception {
        when(productService.findById(1L)).thenReturn(productDto);

        mockMvc.perform(get("/api/v1/products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laptop"));

        verify(productService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("POST /api/v1/products - Should create a new product")
    void shouldCreateProduct() throws Exception {
        when(productService.create(any(ProductDto.class))).thenReturn(productDto);

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sku").value("LAP-001"));

        verify(productService, times(1)).create(any(ProductDto.class));
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - Should update a product")
    void shouldUpdateProduct() throws Exception {
        when(productService.update(eq(1L), any(ProductDto.class))).thenReturn(productDto);

        mockMvc.perform(put("/api/v1/products/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("LAP-001"));

        verify(productService, times(1)).update(eq(1L), any(ProductDto.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} - Should delete a product")
    void shouldDeleteProduct() throws Exception {
        doNothing().when(productService).delete(1L);

        mockMvc.perform(delete("/api/v1/products/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("POST /api/v1/products - Should fail validation if name is blank")
    void shouldFailValidation() throws Exception {
        productDto.setName(""); // Invalid name

        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(productDto)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).create(any(ProductDto.class));
    }
}
