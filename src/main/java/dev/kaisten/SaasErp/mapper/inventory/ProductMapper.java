package dev.kaisten.SaasErp.mapper.inventory;

import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import org.mapstruct.*;

/**
 * MapStruct mapper for converting between {@link Product} and {@link ProductDto}.
 *
 * <p>Key decisions:
 * <ul>
 *   <li>{@code toDto}: flattens {@code category.id} and {@code category.name} into the DTO
 *       to avoid sending the full Category object to the client.</li>
 *   <li>{@code toEntity} / {@code updateEntityFromDto}: audit fields ({@code createdAt},
 *       {@code updatedAt}, {@code createdBy}, {@code lastModifiedBy}, {@code deletedAt})
 *       and relationship fields ({@code category}, {@code stocks}) are ignored here;
 *       they are resolved and set by the service layer to prevent accidental overwrites.</li>
 * </ul>
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProductMapper {

    /** Maps a {@link Product} entity to a {@link ProductDto}, resolving category fields. */
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    ProductDto toDto(Product product);

    /**
     * Creates a new {@link Product} entity from a {@link ProductDto}.
     * Audit and relationship fields are ignored — the service layer sets them explicitly.
     */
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
