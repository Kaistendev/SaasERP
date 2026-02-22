package dev.kaisten.SaasErp.mapper.inventory;

import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ProductDto toDto(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "stocks", ignore = true)
    Product toEntity(ProductDto productDto);

    @InheritConfiguration
    void updateEntityFromDto(ProductDto productDto, @MappingTarget Product product);
}
