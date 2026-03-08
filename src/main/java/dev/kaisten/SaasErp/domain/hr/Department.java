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

/**
 * JPA entity representing an organisational department within the HR module.
 *
 * <p>Supports soft delete via {@code @SQLDelete}: instead of issuing a physical
 * {@code DELETE} statement, Hibernate updates {@code deleted_at} to the
 * current timestamp. The {@code @SQLRestriction} filter then hides deleted
 * rows from all standard JPA queries.
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE departments SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Department extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;
}
