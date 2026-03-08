package dev.kaisten.SaasErp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Enables Spring Data JPA Auditing for the entire application.
 *
 * <p>Registers an {@link AuditorAware} bean named {@code auditorProvider} that is used
 * by Spring to populate the {@code createdBy} and {@code lastModifiedBy} fields
 * declared in {@link dev.kaisten.SaasErp.domain.common.BaseEntity}.
 *
 * <p><strong>Phase 2 note:</strong> Once JWT security is active, the {@code auditorProvider}
 * bean should be updated to extract the authenticated username from the
 * {@code SecurityContextHolder} instead of returning the static {@code "SYSTEM"} value.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    /**
     * Provides the current auditor identity used by JPA to fill audit fields.
     *
     * <p>Returns {@code "SYSTEM"} as a placeholder until Phase 2 authentication is wired in.
     * In production, this should resolve the username from the JWT {@code SecurityContext}.
     *
     * @return an {@link AuditorAware} that always resolves to {@code "SYSTEM"} (Phase 1 placeholder).
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        // Phase 2: replace with SecurityContextHolder.getContext().getAuthentication().getName()
        return () -> Optional.of("SYSTEM");
    }
}
