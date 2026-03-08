package dev.kaisten.SaasErp.repository.hr;

import dev.kaisten.SaasErp.domain.hr.Position;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PositionRepository extends JpaRepository<Position, Long> {
    Optional<Position> findByTitle(String title);
}
