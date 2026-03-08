package dev.kaisten.SaasErp.controller.inventory;

import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import dev.kaisten.SaasErp.service.inventory.category.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller exposing CRUD endpoints for
 * {@link dev.kaisten.SaasErp.domain.inventory.Category}.
 *
 * <p>Base path: {@code /api/v1/categories}
 */
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /** {@code GET /api/v1/categories} — returns all active categories. HTTP 200. */
    @GetMapping
    public ResponseEntity<List<CategoryDto>> getAllCategories() {
        return ResponseEntity.ok(categoryService.findAll());
    }

    /** {@code GET /api/v1/categories/{id}} — returns a single category. HTTP 200 or 404. */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.findById(id));
    }

    /** {@code POST /api/v1/categories} — creates a category. HTTP 201. */
    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(@Valid @RequestBody CategoryDto categoryDto) {
        return new ResponseEntity<>(categoryService.create(categoryDto), HttpStatus.CREATED);
    }

    /** {@code PUT /api/v1/categories/{id}} — updates a category. HTTP 200 or 404. */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long id,
            @Valid @RequestBody CategoryDto categoryDto) {
        return ResponseEntity.ok(categoryService.update(id, categoryDto));
    }

    /** {@code DELETE /api/v1/categories/{id}} — soft-deletes a category. HTTP 204 or 404. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
