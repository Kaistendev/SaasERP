package dev.kaisten.SaasErp.service.inventory.warehouse;

import dev.kaisten.SaasErp.domain.inventory.Warehouse;
import dev.kaisten.SaasErp.dto.inventory.WarehouseDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.WarehouseMapper;
import dev.kaisten.SaasErp.repository.inventory.WarehouseRepository;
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
class WarehouseServiceTest {

    @Mock
    private WarehouseRepository warehouseRepository;

    @Mock
    private WarehouseMapper warehouseMapper;

    @InjectMocks
    private WarehouseServiceImpl warehouseService;

    private Warehouse warehouse;
    private WarehouseDto warehouseDto;

    @BeforeEach
    void setUp() {
        warehouse = Warehouse.builder()
                .id(1L)
                .name("Main Warehouse")
                .location("New York")
                .build();

        warehouseDto = WarehouseDto.builder()
                .id(1L)
                .name("Main Warehouse")
                .location("New York")
                .build();
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return a list of warehouses")
        void shouldReturnListOfWarehouses() {
            when(warehouseRepository.findAll()).thenReturn(List.of(warehouse));
            when(warehouseMapper.toDto(any(Warehouse.class))).thenReturn(warehouseDto);

            List<WarehouseDto> result = warehouseService.findAll();

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getName()).isEqualTo("Main Warehouse");
            verify(warehouseRepository, times(1)).findAll();
        }

        @Test
        @DisplayName("Should return a warehouse by id")
        void shouldReturnWarehouseById() {
            when(warehouseRepository.findById(1L)).thenReturn(Optional.of(warehouse));
            when(warehouseMapper.toDto(warehouse)).thenReturn(warehouseDto);

            WarehouseDto result = warehouseService.findById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Main Warehouse");
        }
    }

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create a new warehouse")
        void shouldCreateWarehouse() {
            when(warehouseRepository.findByName(warehouseDto.getName())).thenReturn(Optional.empty());
            when(warehouseMapper.toEntity(warehouseDto)).thenReturn(warehouse);
            when(warehouseRepository.save(any(Warehouse.class))).thenReturn(warehouse);
            when(warehouseMapper.toDto(warehouse)).thenReturn(warehouseDto);

            WarehouseDto result = warehouseService.create(warehouseDto);

            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo("Main Warehouse");
            verify(warehouseRepository, times(1)).save(any(Warehouse.class));
        }

        @Test
        @DisplayName("Should throw RuntimeException when warehouse name already exists")
        void shouldThrowExceptionWhenNameExists() {
            when(warehouseRepository.findByName(warehouseDto.getName())).thenReturn(Optional.of(warehouse));

            assertThatThrownBy(() -> warehouseService.create(warehouseDto))
                    .isInstanceOf(RuntimeException.class)
                    .hasMessageContaining("already exists");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete warehouse by id")
        void shouldDeleteWarehouse() {
            when(warehouseRepository.existsById(1L)).thenReturn(true);

            warehouseService.delete(1L);

            verify(warehouseRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting non-existent warehouse")
        void shouldThrowExceptionWhenDeletingNonExistent() {
            when(warehouseRepository.existsById(1L)).thenReturn(false);

            assertThatThrownBy(() -> warehouseService.delete(1L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
