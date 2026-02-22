package dev.kaisten.SaasErp.service.inventory.category;

import dev.kaisten.SaasErp.domain.inventory.Category;
import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.CategoryMapper;
import dev.kaisten.SaasErp.repository.inventory.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category;
    private CategoryDto categoryDto;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .description("Electronic devices")
                .build();

        categoryDto = CategoryDto.builder()
                .id(1L)
                .name("Electronics")
                .description("Electronic devices")
                .build();
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return a list of categories")
        void shouldReturnListOfCategories() {
            when(categoryRepository.findAll()).thenReturn(List.of(category));
            when(categoryMapper.toDto(any(Category.class))).thenReturn(categoryDto);

            List<CategoryDto> result = categoryService.findAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getName()).isEqualTo("Electronics");
            verify(categoryRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return a category by id")
        void shouldReturnCategoryById() {
            when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
            when(categoryMapper.toDto(category)).thenReturn(categoryDto);

            CategoryDto result = categoryService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Electronics");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when category not found by id")
        void shouldThrowExceptionWhenNotFound() {
            when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.findById(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create a new category")
        void shouldCreateCategory() {
            when(categoryRepository.findByName(categoryDto.getName())).thenReturn(Optional.empty());
            when(categoryMapper.toEntity(categoryDto)).thenReturn(category);
            when(categoryRepository.save(any(Category.class))).thenReturn(category);
            when(categoryMapper.toDto(category)).thenReturn(categoryDto);

            CategoryDto result = categoryService.create(categoryDto);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Electronics");
            verify(categoryRepository, times(1)).save(any(Category.class));
        }

        @Test
        @DisplayName("Should throw RuntimeException when name already exists")
        void shouldThrowExceptionWhenNameExists() {
            when(categoryRepository.findByName(categoryDto.getName())).thenReturn(Optional.of(category));

            assertThatThrownBy(() -> categoryService.create(categoryDto))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("already exists");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete category by id")
        void shouldDeleteCategory() {
            when(categoryRepository.existsById(1L)).thenReturn(true);

            categoryService.delete(1L);

            verify(categoryRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting non-existent category")
        void shouldThrowExceptionWhenDeletingNonExistent() {
            when(categoryRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> categoryService.delete(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
