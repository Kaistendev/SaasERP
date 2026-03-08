package dev.kaisten.SaasErp.service.inventory.category;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.inventory.Category;
import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.CategoryMapper;
import dev.kaisten.SaasErp.repository.inventory.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link CategoryService} for the Inventory module.
 *
 * <p>Uses constructor injection ({@code @RequiredArgsConstructor}) and follows
 * the GEMINI architecture blueprint:
 * <ul>
 *   <li>Read methods are decorated with {@code @Cacheable} (TTL 2 h via {@link dev.kaisten.SaasErp.config.CacheConfig}).</li>
 *   <li>Write methods use {@code @CacheEvict(allEntries = true)} to invalidate the whole
 *       category cache rather than targeted keys, avoiding stale-list issues.</li>
 *   <li>Name uniqueness is validated at service level before persisting.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CATEGORIES_CACHE)
    public List<CategoryDto> findAll() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CATEGORIES_CACHE, key = "#id")
    public CategoryDto findById(Long id) {
        return categoryRepository.findById(id)
                .map(categoryMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public CategoryDto create(CategoryDto categoryDto) {
        if (categoryRepository.findByName(categoryDto.getName()).isPresent()) {
            throw new RuntimeException("Category name already exists: " + categoryDto.getName());
        }
        Category category = categoryMapper.toEntity(categoryDto);
        return categoryMapper.toDto(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public CategoryDto update(Long id, CategoryDto categoryDto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
        categoryMapper.updateEntityFromDto(categoryDto, category);
        return categoryMapper.toDto(categoryRepository.save(category));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.CATEGORIES_CACHE, allEntries = true)
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", "id", id);
        }
        categoryRepository.deleteById(id);
    }
}
