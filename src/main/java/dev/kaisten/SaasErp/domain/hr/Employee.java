package dev.kaisten.SaasErp.domain.hr;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * JPA entity representing an employee in the HR module.
 *
 * <p>An {@code Employee} is linked to exactly one {@link Department} and one
 * {@link Position} via lazy-loaded {@code @ManyToOne} associations to avoid
 * N+1 problems when listing employees without needing the full related objects.
 *
 * <p>The {@code active} flag handles logical deactivation without requiring a
 * full soft delete; the {@code deletedAt} field (from {@link dev.kaisten.SaasErp.domain.common.BaseEntity})
 * covers complete record removal.
 */
@Entity
@Table(name = "employees")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE employees SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Employee extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 20)
    private String phone;
    
    @Column(nullable = false)
    private LocalDate hireDate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salary;

    /** Whether this employee account is currently active. Defaults to {@code true} on creation. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;

    /** The department this employee belongs to. Loaded lazily to avoid over-fetching. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    /** The position (job title + base salary reference) assigned to this employee. Loaded lazily. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;
}
