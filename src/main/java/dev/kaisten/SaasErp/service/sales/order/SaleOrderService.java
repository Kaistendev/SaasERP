package dev.kaisten.SaasErp.service.sales.order;

import dev.kaisten.SaasErp.dto.sales.SaleOrderDto;

import java.util.List;

public interface SaleOrderService {
    SaleOrderDto createSaleOrder(SaleOrderDto saleOrderDto);
    SaleOrderDto getSaleOrderById(Long id);
    List<SaleOrderDto> getAllSaleOrders();
    SaleOrderDto confirmSaleOrder(Long id);
    void cancelSaleOrder(Long id);
}
