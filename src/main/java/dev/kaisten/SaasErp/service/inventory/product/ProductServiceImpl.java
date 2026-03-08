package dev.kaisten.SaasErp.service.inventory.product;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.inventory.Category;
import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.ProductMapper;
import dev.kaisten.SaasErp.repository.inventory.CategoryRepository;
import dev.kaisten.SaasErp.repository.inventory.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link ProductService} for the Inventory module.
 *
 * <p>Enforces business rules before persistence:
 * <ul>
 *   <li>SKU uniqueness is validated at service level ({@code findBySku}) to return a
 *       meaningful error instead of a raw DB constraint violation.</li>
 *   <li>Category existence is validated via {@code CategoryRepository.findById}
 *       to ensure referential integrity before setting the relationship.</li>
 * </ul>
 *
 * <p>Cache strategy: 1 h TTL ({@link dev.kaisten.SaasErp.config.CacheConfig#PRODUCTS_CACHE}).
 * All write operations evict the full cache with {@code allEntries = true}.
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.PRODUCTS_CACHE)
    public List<ProductDto> findAll() {
        return productRepository.findAll().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.PRODUCTS_CACHE, key = "#id")
    public ProductDto findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.PRODUCTS_CACHE, allEntries = true)
    public ProductDto create(ProductDto productDto) {
        if (productRepository.findBySku(productDto.getSku()).isPresent()) {
            throw new RuntimeException("Product SKU already exists: " + productDto.getSku());
        }
        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productDto.getCategoryId()));

        Product product = productMapper.toEntity(productDto);
        product.setCategory(category);
        return productMapper.toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.PRODUCTS_CACHE, allEntries = true)
    public ProductDto update(Long id, ProductDto productDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        Category category = categoryRepository.findById(productDto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", productDto.getCategoryId()));

        productMapper.updateEntityFromDto(productDto, product);
        product.setCategory(category);
        return productMapper.toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.PRODUCTS_CACHE, allEntries = true)
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product", "id", id);
        }
        productRepository.deleteById(id);
    }
}
