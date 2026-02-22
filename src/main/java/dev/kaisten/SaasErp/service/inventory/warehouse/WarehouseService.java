package dev.kaisten.SaasErp.service.inventory.warehouse;

import dev.kaisten.SaasErp.dto.inventory.WarehouseDto;
import java.util.List;

public interface WarehouseService {
    List<WarehouseDto> findAll();
    WarehouseDto findById(Long id);
    WarehouseDto create(WarehouseDto warehouseDto);
    WarehouseDto update(Long id, WarehouseDto warehouseDto);
    void delete(Long id);
}
