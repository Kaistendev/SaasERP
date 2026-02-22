package dev.kaisten.SaasErp.controller.inventory;

import dev.kaisten.SaasErp.dto.inventory.InventoryStockDto;
import dev.kaisten.SaasErp.service.inventory.stock.InventoryStockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory-stocks")
@RequiredArgsConstructor
public class InventoryStockController {

    private final InventoryStockService inventoryStockService;

    @GetMapping
    public ResponseEntity<List<InventoryStockDto>> getAllInventoryStocks() {
        return ResponseEntity.ok(inventoryStockService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryStockDto> getInventoryStockById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryStockService.findById(id));
    }

    @PostMapping
    public ResponseEntity<InventoryStockDto> createInventoryStock(@Valid @RequestBody InventoryStockDto inventoryStockDto) {
        return new ResponseEntity<>(inventoryStockService.create(inventoryStockDto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<InventoryStockDto> updateInventoryStock(@PathVariable Long id, @Valid @RequestBody InventoryStockDto inventoryStockDto) {
        return ResponseEntity.ok(inventoryStockService.update(id, inventoryStockDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInventoryStock(@PathVariable Long id) {
        inventoryStockService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
