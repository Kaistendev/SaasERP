package dev.kaisten.SaasErp.dto.inventory;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryStockDto {

    private Long id;

    @NotNull(message = "Product ID is mandatory")
    private Long productId;

    private String productName;

    @NotNull(message = "Warehouse ID is mandatory")
    private Long warehouseId;

    private String warehouseName;

    @NotNull(message = "Quantity is mandatory")
    @PositiveOrZero(message = "Quantity must be positive or zero")
    private BigDecimal quantity;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
