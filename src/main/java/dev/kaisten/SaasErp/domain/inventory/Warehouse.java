package dev.kaisten.SaasErp.domain.inventory;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.List;

/**
 * JPA entity representing a physical or logical storage warehouse in the Inventory module.
 *
 * <p>A warehouse is the geographical or organisational unit where stock is kept.
 * Each warehouse can hold stock for multiple products via {@link InventoryStock}
 * (one-to-many). Cascade ALL and orphan removal ensure that when a warehouse
 * is soft-deleted its associated stock entries follow suit.
 */
@Entity
@Table(name = "warehouses")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE warehouses SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Warehouse extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    private String location;

    /**
     * Stock levels for each product stored in this warehouse.
     * CascadeType.ALL propagates lifecycle events; orphanRemoval cleans up
     * orphaned stock records automatically.
     */
    @OneToMany(mappedBy = "warehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryStock> stocks;
}
