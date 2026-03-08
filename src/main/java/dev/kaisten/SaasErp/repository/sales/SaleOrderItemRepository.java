package dev.kaisten.SaasErp.repository.sales;

import dev.kaisten.SaasErp.domain.sales.SaleOrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleOrderItemRepository extends JpaRepository<SaleOrderItem, Long> {
}
