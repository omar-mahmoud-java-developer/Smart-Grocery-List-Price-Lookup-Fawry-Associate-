package com.grocery.service;

import com.grocery.dto.response.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {

    List<ProductDto> searchExternal(String query);

    ProductDto saveProduct(ProductDto dto);

    List<ProductDto> bulkSave(List<ProductDto> dtos);

    void deleteProduct(Long id);

    Page<ProductDto> getAllPaginated(Pageable pageable);

    Page<ProductDto> getApprovedPaginated(Pageable pageable);

    ProductDto getProductById(Long id);

    Page<ProductDto> searchApproved(String query, String category, Pageable pageable);
}
