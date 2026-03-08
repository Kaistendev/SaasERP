package dev.kaisten.SaasErp.domain.user;

import dev.kaisten.SaasErp.domain.common.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;

/**
 * JPA entity persisting JWT refresh tokens for stateful refresh-token rotation (Phase 2).
 *
 * <p>Each {@link User} can have at most one active refresh token stored in the
 * {@code refresh_tokens} table. On token refresh, the old record is replaced
 * with a newly generated one (token rotation), limiting the risk of token replay attacks.
 *
 * <p>The {@code expiryDate} is stored as {@link java.time.Instant} for timezone-safe
 * expiration checks independent of server locale.
 */
@Entity
@Table(name = "refresh_tokens")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private Instant expiryDate;

    /** The {@link User} this token belongs to. One-to-one: a user can have only one active refresh token. */
    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;
}
