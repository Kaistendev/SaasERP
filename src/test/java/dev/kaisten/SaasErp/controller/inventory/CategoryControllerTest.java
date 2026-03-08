package dev.kaisten.SaasErp.controller.inventory;

import tools.jackson.databind.ObjectMapper;
import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import dev.kaisten.SaasErp.service.inventory.category.CategoryService;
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

@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @Autowired
    private ObjectMapper objectMapper;

    private CategoryDto categoryDto;

    @BeforeEach
    void setUp() {
        categoryDto = CategoryDto.builder()
                .id(1L)
                .name("Electronics")
                .description("Electronic devices")
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/categories - Should return list of categories")
    void shouldReturnAllCategories() throws Exception {
        when(categoryService.findAll()).thenReturn(List.of(categoryDto));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].name").value("Electronics"));

        verify(categoryService, times(1)).findAll();
    }

    @Test
    @DisplayName("GET /api/v1/categories/{id} - Should return a category")
    void shouldReturnCategoryById() throws Exception {
        when(categoryService.findById(1L)).thenReturn(categoryDto);

        mockMvc.perform(get("/api/v1/categories/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Electronics"));

        verify(categoryService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("POST /api/v1/categories - Should create a new category")
    void shouldCreateCategory() throws Exception {
        when(categoryService.create(any(CategoryDto.class))).thenReturn(categoryDto);

        mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoryDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Electronics"));

        verify(categoryService, times(1)).create(any(CategoryDto.class));
    }

    @Test
    @DisplayName("PUT /api/v1/categories/{id} - Should update a category")
    void shouldUpdateCategory() throws Exception {
        when(categoryService.update(eq(1L), any(CategoryDto.class))).thenReturn(categoryDto);

        mockMvc.perform(put("/api/v1/categories/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoryDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Electronics"));

        verify(categoryService, times(1)).update(eq(1L), any(CategoryDto.class));
    }

    @Test
    @DisplayName("DELETE /api/v1/categories/{id} - Should delete a category")
    void shouldDeleteCategory() throws Exception {
        doNothing().when(categoryService).delete(1L);

        mockMvc.perform(delete("/api/v1/categories/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(categoryService, times(1)).delete(1L);
    }

    @Test
    @DisplayName("POST /api/v1/categories - Should fail validation if name is blank")
    void shouldFailValidation() throws Exception {
        categoryDto.setName(""); // Invalid name

        mockMvc.perform(post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoryDto)))
                .andExpect(status().isBadRequest());

        verify(categoryService, never()).create(any(CategoryDto.class));
    }
}
