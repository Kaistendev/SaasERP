package dev.kaisten.SaasErp.domain.inventory;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.util.List;

/**
 * JPA entity representing a product in the Inventory module.
 *
 * <p>Each product belongs to exactly one {@link Category} (many-to-one, lazy)
 * and may have multiple stock entries, one per {@link Warehouse} (one-to-many).
 *
 * <p>{@code sku} (Stock Keeping Unit) is a business-level unique identifier
 * enforced both at the database level ({@code unique = true}) and in the
 * service layer before persistence.
 *
 * <p>Soft-delete is fully supported: physical rows are never removed.
 */
@Entity
@Table(name = "products")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE products SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Product extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String sku;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    /** The category this product belongs to. Loaded lazily; always validated before save. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /**
     * Stock entries for this product across all warehouses.
     * Cascade ALL + orphanRemoval ensures stock records are removed together with the product.
     */
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InventoryStock> stocks;
}
