package dev.kaisten.SaasErp.domain.inventory;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.List;

/**
 * JPA entity representing a product category in the Inventory module.
 *
 * <p>Categories group related {@link Product} instances and support
 * hierarchical navigation in catalog UIs. The {@code products} collection
 * is mapped lazily and should only be accessed within an open transaction.
 *
 * <p>Soft-delete is applied: Hibernate intercepts {@code DELETE} calls with
 * {@code @SQLDelete} and marks the row via {@code deleted_at} instead.
 * The {@code @SQLRestriction} automatically excludes deleted categories
 * from every JPA query.
 */
@Entity
@Table(name = "categories")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE categories SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Category extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @OneToMany(mappedBy = "category")
    private List<Product> products;
}
