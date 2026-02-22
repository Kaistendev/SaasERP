package dev.kaisten.SaasErp.mapper.inventory;

import dev.kaisten.SaasErp.domain.inventory.Warehouse;
import dev.kaisten.SaasErp.dto.inventory.WarehouseDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WarehouseMapper {

    WarehouseDto toDto(Warehouse warehouse);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "stocks", ignore = true)
    Warehouse toEntity(WarehouseDto warehouseDto);

    @InheritConfiguration
    void updateEntityFromDto(WarehouseDto warehouseDto, @MappingTarget Warehouse warehouse);
}
