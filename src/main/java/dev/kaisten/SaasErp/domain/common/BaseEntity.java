package dev.kaisten.SaasErp.domain.common;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * Abstract base class inherited by all JPA entities in the SaasERP system.
 *
 * <p>Centralises the following cross-cutting concerns:
 * <ul>
 *   <li><strong>Identity:</strong> auto-generated surrogate {@code id} (IDENTITY strategy).</li>
 *   <li><strong>Auditing:</strong> {@code createdAt}, {@code updatedAt}, {@code createdBy},
 *       and {@code lastModifiedBy} are populated automatically by
 *       {@link org.springframework.data.jpa.domain.support.AuditingEntityListener}
 *       configured in {@link dev.kaisten.SaasErp.config.JpaAuditingConfig}.</li>
 *   <li><strong>Soft Delete:</strong> {@code deletedAt} is stamp-set by a Hibernate
 *       {@code @SQLDelete} override in each concrete entity class instead of issuing
 *       a physical {@code DELETE} statement.</li>
 * </ul>
 *
 * <p>{@code @SuperBuilder} is required (instead of plain {@code @Builder}) so that
 * subclass builders can chain their own fields while still inheriting these base fields.
 * Every concrete entity class must also declare {@code @SuperBuilder}.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    /** Surrogate primary key, auto-incremented by the database. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Timestamp when the record was first persisted. Never updated after insert. */
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Timestamp of the last update. {@code null} until the first update. */
    @LastModifiedDate
    @Column(insertable = false)
    private LocalDateTime updatedAt;

    /** Username or system identifier of the creator. Populated by {@link dev.kaisten.SaasErp.config.JpaAuditingConfig}. */
    @CreatedBy
    @Column(nullable = false, updatable = false)
    private String createdBy;

    /** Username or system identifier of the last modifier. {@code null} until the first update. */
    @LastModifiedBy
    @Column(insertable = false)
    private String lastModifiedBy;

    /**
     * Soft-delete timestamp. {@code null} means the record is active.
     * When non-null, the record is treated as deleted and excluded from standard queries
     * via the {@code @SQLRestriction("deleted_at IS NULL")} filter on each entity.
     */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
