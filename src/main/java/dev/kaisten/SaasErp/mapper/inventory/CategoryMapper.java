package dev.kaisten.SaasErp.mapper.inventory;

import dev.kaisten.SaasErp.domain.inventory.Category;
import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import org.mapstruct.*;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    CategoryDto toDto(Category category);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "lastModifiedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryDto categoryDto);

    @InheritConfiguration
    void updateEntityFromDto(CategoryDto categoryDto, @MappingTarget Category category);
}
