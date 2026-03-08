package dev.kaisten.SaasErp.service.inventory.stock;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.inventory.InventoryStock;
import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.domain.inventory.Warehouse;
import dev.kaisten.SaasErp.dto.inventory.InventoryStockDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.InventoryStockMapper;
import dev.kaisten.SaasErp.repository.inventory.InventoryStockRepository;
import dev.kaisten.SaasErp.repository.inventory.ProductRepository;
import dev.kaisten.SaasErp.repository.inventory.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link InventoryStockService}.
 *
 * <p>Manages stock levels with near-real-time caching (TTL 5 min) since stock
 * values change frequently with every sale confirmation.
 *
 * <p>The {@link #deductStock(Long, Integer)} method implements a greedy
 * multi-warehouse deduction: it iterates over all stock records for a
 * product and drains each warehouse in order until the requested quantity
 * is satisfied or all available stock is exhausted.
 */
@Service
@RequiredArgsConstructor
public class InventoryStockServiceImpl implements InventoryStockService {

    private final InventoryStockRepository inventoryStockRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryStockMapper inventoryStockMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.STOCK_CACHE)
    public List<InventoryStockDto> findAll() {
        return inventoryStockRepository.findAll().stream()
                .map(inventoryStockMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.STOCK_CACHE, key = "#id")
    public InventoryStockDto findById(Long id) {
        return inventoryStockRepository.findById(id)
                .map(inventoryStockMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryStock", "id", id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.STOCK_CACHE, allEntries = true)
    public InventoryStockDto create(InventoryStockDto inventoryStockDto) {
        Product product = productRepository.findById(inventoryStockDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", inventoryStockDto.getProductId()));

        Warehouse warehouse = warehouseRepository.findById(inventoryStockDto.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", inventoryStockDto.getWarehouseId()));

        if (inventoryStockRepository.findByProductAndWarehouse(product, warehouse).isPresent()) {
            throw new RuntimeException("Inventory stock already exists for this product in the selected warehouse.");
        }

        InventoryStock inventoryStock = inventoryStockMapper.toEntity(inventoryStockDto);
        inventoryStock.setProduct(product);
        inventoryStock.setWarehouse(warehouse);

        return inventoryStockMapper.toDto(inventoryStockRepository.save(inventoryStock));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.STOCK_CACHE, allEntries = true)
    public InventoryStockDto update(Long id, InventoryStockDto inventoryStockDto) {
        InventoryStock inventoryStock = inventoryStockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryStock", "id", id));

        Product product = productRepository.findById(inventoryStockDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", inventoryStockDto.getProductId()));

        Warehouse warehouse = warehouseRepository.findById(inventoryStockDto.getWarehouseId())
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", inventoryStockDto.getWarehouseId()));

        inventoryStockMapper.updateEntityFromDto(inventoryStockDto, inventoryStock);
        inventoryStock.setProduct(product);
        inventoryStock.setWarehouse(warehouse);

        return inventoryStockMapper.toDto(inventoryStockRepository.save(inventoryStock));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.STOCK_CACHE, allEntries = true)
    public void delete(Long id) {
        if (!inventoryStockRepository.existsById(id)) {
            throw new ResourceNotFoundException("InventoryStock", "id", id);
        }
        inventoryStockRepository.deleteById(id);
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.STOCK_CACHE, allEntries = true)
    public void deductStock(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity to deduct must be greater than zero");
        }

        List<InventoryStock> stocks = inventoryStockRepository.findByProductId(productId);
        if (stocks.isEmpty()) {
            throw new RuntimeException("No stock found for product ID " + productId);
        }

        BigDecimal remainingToDeduct = BigDecimal.valueOf(quantity);

        // Greedy FIFO deduction: drain each warehouse's stock until the remaining quantity reaches zero
        for (InventoryStock stock : stocks) {
            if (remainingToDeduct.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal availableQuantity = stock.getQuantity();
            if (availableQuantity.compareTo(BigDecimal.ZERO) > 0) {
                if (availableQuantity.compareTo(remainingToDeduct) >= 0) {
                    stock.setQuantity(availableQuantity.subtract(remainingToDeduct));
                    inventoryStockRepository.save(stock);
                    remainingToDeduct = BigDecimal.ZERO;
                } else {
                    stock.setQuantity(BigDecimal.ZERO);
                    inventoryStockRepository.save(stock);
                    remainingToDeduct = remainingToDeduct.subtract(availableQuantity);
                }
            }
        }

        if (remainingToDeduct.compareTo(BigDecimal.ZERO) > 0) {
            throw new RuntimeException("Insufficient total stock for product ID " + productId + ". Short by " + remainingToDeduct);
        }
    }
}
