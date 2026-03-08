package dev.kaisten.SaasErp.domain.hr;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;

/**
 * JPA entity representing a job position or role within the organisation (HR module).
 *
 * <p>A {@code Position} defines a job title and its associated base salary.
 * Employees reference a {@code Position} via a {@code @ManyToOne} association.
 * Soft-delete behaviour mirrors the rest of the domain: rows are never physically
 * removed but instead marked with {@code deleted_at}.
 */
@Entity
@Table(name = "positions")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE positions SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Position extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String title;

    @Column(length = 255)
    private String description;

    /** Reference base salary for this position, used as a template for employee contracts. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseSalary;
}
