package dev.kaisten.SaasErp.service.inventory.product;

import dev.kaisten.SaasErp.dto.inventory.ProductDto;
import java.util.List;

public interface ProductService {
    List<ProductDto> findAll();
    ProductDto findById(Long id);
    ProductDto create(ProductDto productDto);
    ProductDto update(Long id, ProductDto productDto);
    void delete(Long id);
}
