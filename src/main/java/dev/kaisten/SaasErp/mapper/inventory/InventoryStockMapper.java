package dev.kaisten.SaasErp.mapper.inventory;

import dev.kaisten.SaasErp.domain.inventory.InventoryStock;
import dev.kaisten.SaasErp.dto.inventory.InventoryStockDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface InventoryStockMapper {

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "warehouseName", source = "warehouse.name")
    InventoryStockDto toDto(InventoryStock inventoryStock);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "warehouse", ignore = true)
    InventoryStock toEntity(InventoryStockDto inventoryStockDto);

    @InheritConfiguration
    void updateEntityFromDto(InventoryStockDto inventoryStockDto, @MappingTarget InventoryStock inventoryStock);
}
