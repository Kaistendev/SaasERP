package dev.kaisten.SaasErp.dto.sales;

import dev.kaisten.SaasErp.domain.sales.SaleOrder.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SaleOrderDto {
    private Long id;
    private String orderNumber;
    private CustomerDto customer;
    private LocalDateTime orderDate;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private List<SaleOrderItemDto> items;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
