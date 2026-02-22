package dev.kaisten.SaasErp.service.inventory.stock;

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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryStockServiceImpl implements InventoryStockService {

    private final InventoryStockRepository inventoryStockRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryStockMapper inventoryStockMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InventoryStockDto> findAll() {
        return inventoryStockRepository.findAll().stream()
                .map(inventoryStockMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryStockDto findById(Long id) {
        return inventoryStockRepository.findById(id)
                .map(inventoryStockMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("InventoryStock", "id", id));
    }

    @Override
    @Transactional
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
    public void delete(Long id) {
        if (!inventoryStockRepository.existsById(id)) {
            throw new ResourceNotFoundException("InventoryStock", "id", id);
        }
        inventoryStockRepository.deleteById(id);
    }
}
