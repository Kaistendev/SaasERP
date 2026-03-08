package dev.kaisten.SaasErp.controller.hr;

import dev.kaisten.SaasErp.dto.hr.request.DepartmentRequest;
import dev.kaisten.SaasErp.dto.hr.response.DepartmentResponse;
import dev.kaisten.SaasErp.service.hr.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing CRUD + paginated-list endpoints for
 * {@link dev.kaisten.SaasErp.domain.hr.Department}.
 *
 * <p>Base path: {@code /api/v1/hr/departments}
 * <p>List endpoint supports Spring Data {@link Pageable} via query params.
 */
@RestController
@RequestMapping("/api/v1/hr/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    /** {@code POST /api/v1/hr/departments} — creates a department. HTTP 201. */
    @PostMapping
    public ResponseEntity<DepartmentResponse> createDepartment(@Valid @RequestBody DepartmentRequest request) {
        return new ResponseEntity<>(departmentService.createDepartment(request), HttpStatus.CREATED);
    }

    /** {@code GET /api/v1/hr/departments/{id}} — returns a department by ID. HTTP 200 or 404. */
    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse> getDepartmentById(@PathVariable Long id) {
        return ResponseEntity.ok(departmentService.getDepartmentById(id));
    }

    /** {@code GET /api/v1/hr/departments} — returns a paginated list of departments. HTTP 200. */
    @GetMapping
    public ResponseEntity<Page<DepartmentResponse>> getAllDepartments(Pageable pageable) {
        return ResponseEntity.ok(departmentService.getAllDepartments(pageable));
    }

    /** {@code PUT /api/v1/hr/departments/{id}} — updates a department. HTTP 200 or 404. */
    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {
        return ResponseEntity.ok(departmentService.updateDepartment(id, request));
    }

    /** {@code DELETE /api/v1/hr/departments/{id}} — soft-deletes a department. HTTP 204 or 404. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return ResponseEntity.noContent().build();
    }
}
