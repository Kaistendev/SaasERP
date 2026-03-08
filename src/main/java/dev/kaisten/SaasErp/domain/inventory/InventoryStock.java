package dev.kaisten.SaasErp.domain.inventory;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

/**
 * JPA entity representing the stock level of a specific {@link Product}
 * within a specific {@link Warehouse}.
 *
 * <p>The composite unique constraint on {@code (product_id, warehouse_id)}
 * ensures that each product-warehouse pair has exactly one stock record.
 * Stock quantity uses {@code BigDecimal} with 3 decimal places to support
 * fractional units (e.g. kilograms, litres).
 *
 * <p>Soft deletion is applied independently: a stock entry can be logically
 * removed without affecting the parent product or warehouse.
 */
@Entity
@Table(name = "inventory_stocks", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"product_id", "warehouse_id"})
})
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE inventory_stocks SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class InventoryStock extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id", nullable = false)
    private Warehouse warehouse;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantity;

    @Column(name = "deleted_at")
    private java.time.LocalDateTime deletedAt;
}
