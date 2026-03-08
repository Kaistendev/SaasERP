package dev.kaisten.SaasErp.domain.user;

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

import java.util.HashSet;
import java.util.Set;

/**
 * JPA entity representing an application user (authentication subject).
 *
 * <p>Users authenticate via email/password and are assigned one or more
 * {@link Role} instances through a {@link jakarta.persistence.ManyToMany}
 * join table {@code user_roles}. Roles are fetched EAGERLY because Spring
 * Security requires them synchronously during authentication.
 *
 * <p>The {@code password} field stores a BCrypt hash — never plaintext.
 * The {@code isActive} flag allows administrators to disable accounts
 * without triggering a full soft-delete.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE users SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class User extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 100)
    private String firstName;

    @Column(nullable = false, length = 100)
    private String lastName;

    /** Whether this user account is enabled. Defaults to {@code true}; set to {@code false} to disable without deleting. */
    @Builder.Default
    @Column(nullable = false)
    private Boolean isActive = true;

    /**
     * Roles assigned to this user. Fetched EAGERLY so Spring Security can
     * load granted authorities during the authentication handshake without
     * requiring an open session.
     */
    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();
}
