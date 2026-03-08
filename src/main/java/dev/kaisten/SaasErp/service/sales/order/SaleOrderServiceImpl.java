package dev.kaisten.SaasErp.service.sales.order;

import dev.kaisten.SaasErp.config.CacheConfig;
import dev.kaisten.SaasErp.domain.sales.Customer;
import dev.kaisten.SaasErp.domain.sales.SaleOrder;
import dev.kaisten.SaasErp.domain.sales.SaleOrderItem;
import dev.kaisten.SaasErp.dto.sales.SaleOrderDto;
import dev.kaisten.SaasErp.exception.ResourceNotFoundException;
import dev.kaisten.SaasErp.mapper.sales.SaleOrderMapper;
import dev.kaisten.SaasErp.repository.sales.CustomerRepository;
import dev.kaisten.SaasErp.repository.sales.SaleOrderRepository;
import dev.kaisten.SaasErp.service.inventory.stock.InventoryStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link SaleOrderService} for the Sales module.
 *
 * <p>Orchestrates the full order lifecycle:
 * <ol>
 *   <li>{@link #createSaleOrder} — validates customer existence, generates a unique
 *       {@code orderNumber} ("SO-" + 8 random hex chars), computes subtotals for each
 *       item, and persists the order in {@link SaleOrder.OrderStatus#PENDING} state.</li>
 *   <li>{@link #confirmSaleOrder} — transitions to CONFIRMED and triggers stock deduction
 *       for each item via {@link dev.kaisten.SaasErp.service.inventory.stock.InventoryStockService#deductStock}.</li>
 *   <li>{@link #cancelSaleOrder} — transitions to CANCELLED; delivered orders cannot be cancelled.</li>
 * </ol>
 *
 * <p>Cache strategy: 10 min TTL. All write operations evict the full cache.
 */
@Service
@RequiredArgsConstructor
public class SaleOrderServiceImpl implements SaleOrderService {

    private final SaleOrderRepository saleOrderRepository;
    private final CustomerRepository customerRepository;
    private final SaleOrderMapper saleOrderMapper;
    private final InventoryStockService inventoryStockService;

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.SALE_ORDERS_CACHE, allEntries = true)
    public SaleOrderDto createSaleOrder(SaleOrderDto saleOrderDto) {
        Customer customer = customerRepository.findById(saleOrderDto.getCustomer().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", saleOrderDto.getCustomer().getId()));

        SaleOrder saleOrder = saleOrderMapper.toEntity(saleOrderDto);
        saleOrder.setCustomer(customer);
        // Generate a human-readable order reference: "SO-" + 8 uppercase hex chars from a random UUID
        saleOrder.setOrderNumber("SO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        saleOrder.setOrderDate(LocalDateTime.now());
        saleOrder.setStatus(SaleOrder.OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        if (saleOrder.getItems() != null) {
            for (SaleOrderItem item : saleOrder.getItems()) {
                item.setSaleOrder(saleOrder); // back-reference required by the @ManyToOne mapping
                if (item.getUnitPrice() != null && item.getQuantity() != null) {
                    // Snapshot price * quantity = subtotal; totalAmount accumulates all subtotals
                    item.setSubTotal(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                    totalAmount = totalAmount.add(item.getSubTotal());
                }
            }
        }

        saleOrder.setTotalAmount(totalAmount);
        
        SaleOrder savedOrder = saleOrderRepository.save(saleOrder);
        return saleOrderMapper.toDto(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.SALE_ORDERS_CACHE, key = "#id")
    public SaleOrderDto getSaleOrderById(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SaleOrder", "id", id));
        return saleOrderMapper.toDto(saleOrder);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.SALE_ORDERS_CACHE)
    public List<SaleOrderDto> getAllSaleOrders() {
        return saleOrderRepository.findAll().stream()
                .map(saleOrderMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.SALE_ORDERS_CACHE, allEntries = true)
    public SaleOrderDto confirmSaleOrder(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SaleOrder", "id", id));

        if (saleOrder.getStatus() != SaleOrder.OrderStatus.PENDING) {
            throw new RuntimeException("Only PENDING orders can be confirmed");
        }

        for (SaleOrderItem item : saleOrder.getItems()) {
            if (item.getProduct() != null && item.getQuantity() != null) {
                inventoryStockService.deductStock(item.getProduct().getId(), item.getQuantity());
            }
        }

        saleOrder.setStatus(SaleOrder.OrderStatus.CONFIRMED);
        return saleOrderMapper.toDto(saleOrderRepository.save(saleOrder));
    }

    @Override
    @Transactional
    @CacheEvict(value = CacheConfig.SALE_ORDERS_CACHE, allEntries = true)
    public void cancelSaleOrder(Long id) {
        SaleOrder saleOrder = saleOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SaleOrder", "id", id));
                
        if (saleOrder.getStatus() == SaleOrder.OrderStatus.DELIVERED) {
            throw new RuntimeException("Cannot cancel a delivered order");
        }

        saleOrder.setStatus(SaleOrder.OrderStatus.CANCELLED);
        saleOrderRepository.save(saleOrder);
    }
}
