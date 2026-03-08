package dev.kaisten.SaasErp.service.inventory.warehouse;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.inventory.Warehouse;
import dev.kaisten.SaasErp.dto.inventory.WarehouseDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.inventory.WarehouseMapper;
import dev.kaisten.SaasErp.repository.inventory.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link WarehouseService} for the Inventory module.
 *
 * <p>Applies the same cache strategy as other inventory services:
 * reads cached at 2 h TTL ({@link dev.kaisten.SaasErp.config.CacheConfig#WAREHOUSES_CACHE}),
 * writes invalidate the full cache via {@code allEntries = true}.
 * Name uniqueness is validated before create.
 */
@Service
@RequiredArgsConstructor
public class WarehouseServiceImpl implements WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final WarehouseMapper warehouseMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.WAREHOUSES_CACHE)
    public List<WarehouseDto> findAll() {
        return warehouseRepository.findAll().stream()
                .map(warehouseMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.WAREHOUSES_CACHE, key = "#id")
    public WarehouseDto findById(Long id) {
        return warehouseRepository.findById(id)
                .map(warehouseMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.WAREHOUSES_CACHE, allEntries = true)
    public WarehouseDto create(WarehouseDto warehouseDto) {
        if (warehouseRepository.findByName(warehouseDto.getName()).isPresent()) {
            throw new RuntimeException("Warehouse name already exists: " + warehouseDto.getName());
        }
        Warehouse warehouse = warehouseMapper.toEntity(warehouseDto);
        return warehouseMapper.toDto(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.WAREHOUSES_CACHE, allEntries = true)
    public WarehouseDto update(Long id, WarehouseDto warehouseDto) {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse", "id", id));
        warehouseMapper.updateEntityFromDto(warehouseDto, warehouse);
        return warehouseMapper.toDto(warehouseRepository.save(warehouse));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.WAREHOUSES_CACHE, allEntries = true)
    public void delete(Long id) {
        if (!warehouseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Warehouse", "id", id);
        }
        warehouseRepository.deleteById(id);
    }
}
