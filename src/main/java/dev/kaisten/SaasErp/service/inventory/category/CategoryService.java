package dev.kaisten.SaasErp.service.inventory.category;

import dev.kaisten.SaasErp.dto.inventory.CategoryDto;
import java.util.List;

public interface CategoryService {
    List<CategoryDto> findAll();
    CategoryDto findById(Long id);
    CategoryDto create(CategoryDto categoryDto);
    CategoryDto update(Long id, CategoryDto categoryDto);
    void delete(Long id);
}
