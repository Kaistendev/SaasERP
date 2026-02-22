package dev.kaisten.SaasErp.service.inventory.stock;

import dev.kaisten.SaasErp.domain.inventory.InventoryStock;
import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.domain.inventory.Warehouse;
import dev.kaisten.SaasErp.dto.inventory.InventoryStockDto;
import dev.kaisten.SaasErp.mapper.inventory.InventoryStockMapper;
import dev.kaisten.SaasErp.repository.inventory.InventoryStockRepository;
import dev.kaisten.SaasErp.repository.inventory.ProductRepository;
import dev.kaisten.SaasErp.repository.inventory.WarehouseRepository;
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
class InventoryStockServiceTest {

    @Mock
    private InventoryStockRepository inventoryStockRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private InventoryStockMapper inventoryStockMapper;

    @InjectMocks
    private InventoryStockServiceImpl inventoryStockService;

    private InventoryStock inventoryStock;
    private InventoryStockDto inventoryStockDto;
    private Product product;
    private Warehouse warehouse;

    @BeforeEach
    void setUp() {
        product = Product.builder().id(1L).name("Laptop").build();
        warehouse = Warehouse.builder().id(1L).name("Main Warehouse").build();

        inventoryStock = InventoryStock.builder()
                .id(1L)
                .product(product)
                .warehouse(warehouse)
                .quantity(new BigDecimal("50.000"))
                .build();

        inventoryStockDto = InventoryStockDto.builder()
                .id(1L)
                .productId(1L)
                .warehouseId(1L)
                .quantity(new BigDecimal("50.000"))
                .build();
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return a list of inventory stocks")
        void shouldReturnListOfStocks() {
            when(inventoryStockRepository.findAll()).thenReturn(List.of(inventoryStock));
            when(inventoryStockMapper.toDto(any(InventoryStock.class))).thenReturn(inventoryStockDto);

            List<InventoryStockDto> result = inventoryStockService.findAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getQuantity()).isEqualByComparingTo("50.00");
            verify(inventoryStockRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return an inventory stock by id")
        void shouldReturnStockById() {
            when(inventoryStockRepository.findById(1L)).thenReturn(Optional.of(inventoryStock));
            when(inventoryStockMapper.toDto(inventoryStock)).thenReturn(inventoryStockDto);

            InventoryStockDto result = inventoryStockService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getQuantity()).isEqualByComparingTo("50.00");
        }
    }

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create a new inventory stock")
        void shouldCreateStock() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
            when(inventoryStockRepository.findByProductAndWarehouse(product, warehouse)).thenReturn(Optional.empty());
            when(inventoryStockMapper.toEntity(inventoryStockDto)).thenReturn(inventoryStock);
            when(inventoryStockRepository.save(any(InventoryStock.class))).thenReturn(inventoryStock);
            when(inventoryStockMapper.toDto(inventoryStock)).thenReturn(inventoryStockDto);

            InventoryStockDto result = inventoryStockService.create(inventoryStockDto);

            assertThat(result).isNotNull();
            assertThat(result.getQuantity()).isEqualByComparingTo("50.00");
            verify(inventoryStockRepository, times(1)).save(any(InventoryStock.class));
        }

        @Test
        @DisplayName("Should throw RuntimeException when stock already exists for product and warehouse")
        void shouldThrowExceptionWhenStockExists() {
            when(productRepository.findById(1L)).thenReturn(Optional.of(product));
            when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
            when(inventoryStockRepository.findByProductAndWarehouse(product, warehouse))
                    .thenReturn(Optional.of(inventoryStock));

            assertThatThrownBy(() -> inventoryStockService.create(inventoryStockDto))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("already exists");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete inventory stock by id")
        void shouldDeleteStock() {
            when(inventoryStockRepository.existsById(1L)).thenReturn(true);

            inventoryStockService.delete(1L);

            verify(inventoryStockRepository, times(1)).deleteById(1L);
        }
    }
}
