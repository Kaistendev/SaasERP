package dev.kaisten.SaasErp.controller.sales;

import dev.kaisten.SaasErp.dto.sales.SaleOrderDto;
import dev.kaisten.SaasErp.service.sales.order.SaleOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for {@link dev.kaisten.SaasErp.domain.sales.SaleOrder} management.
 *
 * <p>Base path: {@code /api/v1/sale-orders}
 *
 * <p>Beyond standard CRUD, exposes two lifecycle-transition endpoints:
 * <ul>
 *   <li>{@code POST /{id}/confirm} — transitions to CONFIRMED and deducts stock.</li>
 *   <li>{@code POST /{id}/cancel} — transitions to CANCELLED.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/sale-orders")
@RequiredArgsConstructor
public class SaleOrderController {

    private final SaleOrderService saleOrderService;

    /** {@code POST /api/v1/sale-orders} — creates a new order in PENDING status. HTTP 201. */
    @PostMapping
    public ResponseEntity<SaleOrderDto> createSaleOrder(@RequestBody SaleOrderDto saleOrderDto) {
        return new ResponseEntity<>(saleOrderService.createSaleOrder(saleOrderDto), HttpStatus.CREATED);
    }

    /** {@code GET /api/v1/sale-orders/{id}} — returns a single order. HTTP 200 or 404. */
    @GetMapping("/{id}")
    public ResponseEntity<SaleOrderDto> getSaleOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(saleOrderService.getSaleOrderById(id));
    }

    /** {@code GET /api/v1/sale-orders} — returns all orders. HTTP 200. */
    @GetMapping
    public ResponseEntity<List<SaleOrderDto>> getAllSaleOrders() {
        return ResponseEntity.ok(saleOrderService.getAllSaleOrders());
    }

    /**
     * {@code POST /api/v1/sale-orders/{id}/confirm} — confirms a PENDING order.
     * Triggers stock deduction for each line item. HTTP 200 or 404.
     */
    @PostMapping("/{id}/confirm")
    public ResponseEntity<SaleOrderDto> confirmSaleOrder(@PathVariable Long id) {
        return ResponseEntity.ok(saleOrderService.confirmSaleOrder(id));
    }

    /** {@code POST /api/v1/sale-orders/{id}/cancel} — cancels an order (not yet DELIVERED). HTTP 204 or 404. */
    @PostMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelSaleOrder(@PathVariable Long id) {
        saleOrderService.cancelSaleOrder(id);
        return ResponseEntity.noContent().build();
    }
}
