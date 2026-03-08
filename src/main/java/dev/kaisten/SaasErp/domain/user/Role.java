package dev.kaisten.SaasErp.domain.user;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * JPA entity representing a security role used for authorisation (Phase 2 — Security).
 *
 * <p>Roles are assigned to {@link User} instances via the {@code user_roles}
 * join table. Role names follow the Spring Security convention
 * (e.g. {@code ROLE_ADMIN}, {@code ROLE_USER}) and are stored as unique strings.
 */
@Entity
@Table(name = "roles")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class Role extends BaseEntity {

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 255)
    private String description;
}
