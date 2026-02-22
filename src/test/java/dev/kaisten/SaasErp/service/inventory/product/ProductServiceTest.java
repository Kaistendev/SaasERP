package dev.kaisten.SaasErp.service.inventory.product;

import dev.kaisten.SaasErp.domain.inventory.Category;
import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.ProductMapper;
import dev.kaisten.SaasErp.repository.inventory.CategoryRepository;
import dev.kaisten.SaasErp.repository.inventory.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product product;
    private ProductDto productDto;
    private Category category;

    @BeforeEach
    void setUp() {
        category = Category.builder().id(1L).name("Electronics").build();

        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .sku("LAP-001")
                .price(new BigDecimal("1000.00"))
                .category(category)
                .build();

        productDto = ProductDto.builder()
                .id(1L)
                .name("Laptop")
                .sku("LAP-001")
                .price(new BigDecimal("1000.00"))
                .categoryId(1L)
                .build();
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return a list of products")
        void shouldReturnListOfProducts() {
            when(productRepository.findAll()).thenReturn(List.of(product));
            when(productMapper.toDto(any(Product.class))).thenReturn(productDto);

            List<ProductDto> result = productService.findAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getSku()).isEqualTo("LAP-001");
            verify(productRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return a product by id")
        void shouldReturnProductById() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(productMapper.toDto(product)).thenReturn(productDto);

            ProductDto result = productService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Laptop");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when product not found")
        void shouldThrowExceptionWhenNotFound() {
            when(productRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.findById(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create a new product")
        void shouldCreateProduct() {
            when(productRepository.findBySku(productDto.getSku())).thenReturn(Optional.empty());
            when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
            when(productMapper.toEntity(productDto)).thenReturn(product);
            when(productRepository.save(any(Product.class))).thenReturn(product);
            when(productMapper.toDto(product)).thenReturn(productDto);

            ProductDto result = productService.create(productDto);

            assertThat(result).isNotNull();
            assertThat(result.getSku()).isEqualTo("LAP-001");
            verify(productRepository, times(1)).save(any(Product.class));
        }

        @Test
        @DisplayName("Should throw RuntimeException when SKU already exists")
        void shouldThrowExceptionWhenSkuExists() {
            when(productRepository.findBySku(productDto.getSku())).thenReturn(Optional.of(product));

            assertThatThrownBy(() -> productService.create(productDto))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("SKU already exists");
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when category not found")
        void shouldThrowExceptionWhenCategoryNotFound() {
            when(productRepository.findBySku(productDto.getSku())).thenReturn(Optional.empty());
            when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> productService.create(productDto))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete product by id")
        void shouldDeleteProduct() {
            when(productRepository.existsById(1L)).thenReturn(true);

            productService.delete(1L);

            verify(productRepository, times(1)).deleteById(1L);
        }
    }
}
