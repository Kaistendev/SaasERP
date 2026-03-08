package dev.kaisten.SaasErp.domain.sales;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import dev.kaisten.SaasErp.domain.inventory.Product;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

/**
 * JPA entity representing a single line item within a {@link SaleOrder}.
 *
 * <p>Each item links a {@link dev.kaisten.SaasErp.domain.inventory.Product}
 * to a quantity and records the {@code unitPrice} at the time of the order
 * (snapshot pricing — not the current product price). The {@code subTotal}
 * equals {@code unitPrice * quantity} and is computed by the service layer.
 *
 * <p>No soft-delete on items: they are removed via the parent order's
 * {@code CascadeType.ALL + orphanRemoval = true} relationship.
 */
@Entity
@Table(name = "sale_order_items")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SaleOrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_order_id", nullable = false)
    private SaleOrder saleOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    /** Price per unit at the time the order was placed (snapshot, not current product price). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    /** Pre-computed subtotal: {@code unitPrice * quantity}. Maintained by the service layer. */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subTotal;
}
