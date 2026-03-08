package dev.kaisten.SaasErp.mapper.sales;

import dev.kaisten.SaasErp.domain.sales.SaleOrder;
import dev.kaisten.SaasErp.domain.sales.SaleOrderItem;
import dev.kaisten.SaasErp.dto.sales.SaleOrderDto;
import dev.kaisten.SaasErp.dto.sales.SaleOrderItemDto;
import dev.kaisten.SaasErp.mapper.inventory.ProductMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {CustomerMapper.class, ProductMapper.class})
public interface SaleOrderMapper {
    SaleOrderDto toDto(SaleOrder saleOrder);
    SaleOrderItemDto itemToDto(SaleOrderItem item);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true) // managed exclusively by Hibernate @SQLDelete
    SaleOrder toEntity(SaleOrderDto saleOrderDto);
    
    @Mapping(target = "saleOrder", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true) // managed exclusively by Hibernate @SQLDelete
    SaleOrderItem itemToEntity(SaleOrderItemDto itemDto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true) // managed exclusively by Hibernate @SQLDelete
    void updateEntityFromDto(SaleOrderDto saleOrderDto, @MappingTarget SaleOrder saleOrder);
}
