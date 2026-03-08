package dev.kaisten.SaasErp.repository.sales;

import dev.kaisten.SaasErp.domain.sales.SaleOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SaleOrderRepository extends JpaRepository<SaleOrder, Long> {
    Optional<SaleOrder> findByOrderNumber(String orderNumber);
}
