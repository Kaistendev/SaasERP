package dev.kaisten.SaasErp.service.inventory.category;

import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import java.util.List;

/**
 * Service contract for {@link dev.kaisten.SaasErp.domain.inventory.Category} management.
 *
 * <p>All write operations evict the Redis cache ({@link dev.kaisten.SaasErp.config.CacheConfig#CATEGORIES_CACHE})
 * to maintain consistency. Read operations are cached with a 2 h TTL.
 */
public interface CategoryService {
    /** Returns all active (non-deleted) categories. */
    List<CategoryDto> findAll();
    /**
     * Retrieves a single category by its ID.
     * @throws dev.kaisten.SaasErp.exception.ResourceNotFoundException if not found.
     */
    CategoryDto findById(Long id);
    /**
     * Creates a new category. Throws if the name already exists.
     * @throws RuntimeException if a category with the same name already exists.
     */
    CategoryDto create(CategoryDto categoryDto);
    /**
     * Updates an existing category by ID.
     * @throws dev.kaisten.SaasErp.exception.ResourceNotFoundException if not found.
     */
    CategoryDto update(Long id, CategoryDto categoryDto);
    /**
     * Soft-deletes a category by ID.
     * @throws dev.kaisten.SaasErp.exception.ResourceNotFoundException if not found.
     */
    void delete(Long id);
}
