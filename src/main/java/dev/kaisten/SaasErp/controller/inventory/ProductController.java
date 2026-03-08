package dev.kaisten.SaasErp.controller.inventory;

import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import dev.kaisten.SaasErp.service.inventory.product.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for {@link dev.kaisten.SaasErp.domain.inventory.Product}.
 *
 * <p>Base path: {@code /api/v1/products}
 */
@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /** {@code GET /api/v1/products} — returns all active products. HTTP 200. */
    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        return ResponseEntity.ok(productService.findAll());
    }

    /** {@code GET /api/v1/products/{id}} — returns a single product by ID. HTTP 200 or 404. */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    /** {@code POST /api/v1/products} — creates a new product. HTTP 201. Body is validated. */
    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@Valid @RequestBody ProductDto productDto) {
        return new ResponseEntity<>(productService.create(productDto), HttpStatus.CREATED);
    }

    /** {@code PUT /api/v1/products/{id}} — updates an existing product. HTTP 200 or 404. */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @Valid @RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.update(id, productDto));
    }

    /** {@code DELETE /api/v1/products/{id}} — soft-deletes a product. HTTP 204 or 404. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
