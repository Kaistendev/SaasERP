package dev.kaisten.SaasErp.service.inventory.stock;

import dev.kaisten.SaasErp.dto.inventory.InventoryStockDto;
import java.util.List;

public interface InventoryStockService {
    List<InventoryStockDto> findAll();
    InventoryStockDto findById(Long id);
    InventoryStockDto create(InventoryStockDto inventoryStockDto);
    InventoryStockDto update(Long id, InventoryStockDto inventoryStockDto);
    void delete(Long id);
    void deductStock(Long productId, Integer quantity);
}
