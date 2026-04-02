package com.grocery.controller;

import com.grocery.dto.response.PagedResponse;
import com.grocery.dto.response.ProductDto;
import com.grocery.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final ProductService productService;

    @GetMapping("/search")
    public ResponseEntity<List<ProductDto>> searchMealDb(@RequestParam String q) {
        return ResponseEntity.ok(productService.searchExternal(q));
    }

    @PostMapping("/products")
    public ResponseEntity<ProductDto> saveProduct(@RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.saveProduct(productDto));
    }

    @PostMapping("/products/bulk")
    public ResponseEntity<List<ProductDto>> bulkSave(@RequestBody List<ProductDto> products) {
        return ResponseEntity.ok(productService.bulkSave(products));
    }

    @GetMapping("/products")
    public ResponseEntity<PagedResponse<ProductDto>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(PagedResponse.from(productService.getAllPaginated(PageRequest.of(page, size))));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
