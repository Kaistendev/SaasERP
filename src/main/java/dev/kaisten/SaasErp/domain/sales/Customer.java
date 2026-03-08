package dev.kaisten.SaasErp.domain.sales;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/**
 * JPA entity representing a customer in the Sales module.
 *
 * <p>Stores core contact and billing information required to associate a customer
 * with {@link SaleOrder} instances. The {@code taxId} field holds the fiscal
 * identifier (NIF, RFC, RUC, etc.) used for invoicing.
 *
 * <p>Soft-delete enabled: customer records are never physically removed,
 * maintaining historical order data integrity.
 */
@Entity
@Table(name = "customers")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE customers SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Customer extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column(length = 255)
    private String address;

    @Column(length = 50)
    private String taxId;
}
