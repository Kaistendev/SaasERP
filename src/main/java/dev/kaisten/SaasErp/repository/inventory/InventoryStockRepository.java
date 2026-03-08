package dev.kaisten.SaasErp.repository.inventory;

import dev.kaisten.SaasErp.domain.inventory.InventoryStock;
import dev.kaisten.SaasErp.domain.inventory.Product;
import dev.kaisten.SaasErp.domain.inventory.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryStockRepository extends JpaRepository<InventoryStock, Long> {
    Optional<InventoryStock> findByProductAndWarehouse(Product product, Warehouse warehouse);
    List<InventoryStock> findByProductId(Long productId);
}
