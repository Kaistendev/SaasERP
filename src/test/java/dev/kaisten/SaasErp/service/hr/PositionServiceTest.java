package dev.kaisten.SaasErp.service.hr;

import dev.kaisten.SaasErp.domain.hr.Position;
import dev.kaisten.SaasErp.dto.hr.request.PositionRequest;
import dev.kaisten.SaasErp.dto.hr.response.PositionResponse;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.hr.PositionMapper;
import dev.kaisten.SaasErp.repository.hr.PositionRepository;
import dev.kaisten.SaasErp.service.hr.impl.PositionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PositionServiceTest {

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private PositionMapper positionMapper;

    @InjectMocks
    private PositionServiceImpl positionService;

    private Position position;
    private PositionRequest positionRequest;
    private PositionResponse positionResponse;

    @BeforeEach
    void setUp() {
        positionRequest = PositionRequest.builder()
                .title("Software Engineer")
                .description("Develops software solutions")
                .baseSalary(new BigDecimal("5000.00"))
                .build();

        position = Position.builder()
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

    @Nested
    @DisplayName("Create Operations")
    class CreateOperations {

        @Test
        @DisplayName("Should create a position and return its response")
        void shouldCreatePosition() {
            when(positionMapper.toEntity(positionRequest)).thenReturn(position);
            when(positionRepository.save(any(Position.class))).thenReturn(position);
            when(positionMapper.toResponse(position)).thenReturn(positionResponse);

            PositionResponse result = positionService.createPosition(positionRequest);

            assertThat(result).isNotNull();
            assertThat(result.getTitle()).isEqualTo("Software Engineer");
            assertThat(result.getBaseSalary()).isEqualByComparingTo("5000.00");
            verify(positionRepository, times(1)).save(any(Position.class));
        }
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Should return a position by id")
        void shouldReturnPositionById() {
            when(positionRepository.findById(1L)).thenReturn(Optional.of(position));
            when(positionMapper.toResponse(position)).thenReturn(positionResponse);

            PositionResponse result = positionService.getPositionById(1L);

            assertThat(result).isNotNull();
            assertThat(result.getTitle()).isEqualTo("Software Engineer");
            verify(positionRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when position not found")
        void shouldThrowWhenPositionNotFound() {
            when(positionRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> positionService.getPositionById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }

        @Test
        @DisplayName("Should return a page of positions")
        void shouldReturnAllPositions() {
            PageRequest pageable = PageRequest.of(0, 10);
            Page<Position> page = new PageImpl<>(List.of(position));
            when(positionRepository.findAll(pageable)).thenReturn(page);
            when(positionMapper.toResponse(any(Position.class))).thenReturn(positionResponse);

            Page<PositionResponse> result = positionService.getAllPositions(pageable);

            assertThat(result).isNotNull();
            assertThat(result.getTotalElements()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Update Operations")
    class UpdateOperations {

        @Test
        @DisplayName("Should update an existing position")
        void shouldUpdatePosition() {
            when(positionRepository.findById(1L)).thenReturn(Optional.of(position));
            when(positionRepository.save(any(Position.class))).thenReturn(position);
            when(positionMapper.toResponse(position)).thenReturn(positionResponse);

            PositionResponse result = positionService.updatePosition(1L, positionRequest);

            assertThat(result).isNotNull();
            verify(positionMapper, times(1)).updateEntityFromRequest(positionRequest, position);
            verify(positionRepository, times(1)).save(position);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when updating a non-existing position")
        void shouldThrowWhenUpdatingNonExisting() {
            when(positionRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> positionService.updatePosition(99L, positionRequest))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Should delete an existing position")
        void shouldDeletePosition() {
            when(positionRepository.existsById(1L)).thenReturn(true);

            positionService.deletePosition(1L);

            verify(positionRepository, times(1)).deleteById(1L);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException when deleting a non-existing position")
        void shouldThrowWhenDeletingNonExisting() {
            when(positionRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> positionService.deletePosition(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");

            verify(positionRepository, never()).deleteById(any());
        }
    }
}
