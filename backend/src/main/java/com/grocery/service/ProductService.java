package com.grocery.service;

import com.grocery.client.MealDbClient;
import com.grocery.client.MealMapper;
import com.grocery.dto.response.ProductDto;
import com.grocery.entity.Product;
import com.grocery.exception.DuplicateProductException;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final MealDbClient mealDbClient;
    private final MealMapper mealMapper;

    public List<ProductDto> searchExternal(String query) {
        log.info("Searching MealDB for: {}", query);
        return mealDbClient.searchMeals(query).stream()
            .map(mealMapper::map)
            .collect(Collectors.toList());
    }

    @Transactional
    public ProductDto saveProduct(ProductDto dto) {
        log.info("Saving product: externalId={}, name={}", dto.getExternalId(), dto.getName());
        if (productRepository.existsByExternalId(dto.getExternalId())) {
            throw new DuplicateProductException("Product already imported: " + dto.getExternalId());
        }
        Product product = toEntity(dto);
        Product saved = productRepository.save(product);
        log.debug("Product saved with id={}", saved.getId());
        return toDto(saved);
    }

    @Transactional
    public List<ProductDto> bulkSave(List<ProductDto> dtos) {
        log.info("Bulk saving {} products", dtos.size());
        List<Product> toSave = dtos.stream()
            .filter(dto -> !productRepository.existsByExternalId(dto.getExternalId()))
            .map(this::toEntity)
            .collect(Collectors.toList());

        List<Product> saved = productRepository.saveAll(toSave);
        log.info("Bulk saved {} products (skipped {} duplicates)", saved.size(), dtos.size() - saved.size());
        return saved.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        productRepository.delete(product);
        log.info("Product deleted: id={}", id);
    }

    public Page<ProductDto> getAllPaginated(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toDto);
    }

    public Page<ProductDto> getApprovedPaginated(Pageable pageable) {
        return productRepository.findAllByApprovedTrue(pageable).map(this::toDto);
    }

    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        return toDto(product);
    }

    public Page<ProductDto> searchApproved(String query, String category, Pageable pageable) {
        return productRepository.searchApproved(query, category, pageable).map(this::toDto);
    }

    private Product toEntity(ProductDto dto) {
        return Product.builder()
            .externalId(dto.getExternalId())
            .name(dto.getName())
            .category(dto.getCategory())
            .brand(dto.getBrand())
            .calories(dto.getCalories())
            .price(dto.getPrice())
            .nutrients(dto.getNutrients())
            .imageUrl(dto.getImageUrl())
            .approved(true)
            .build();
    }

    private ProductDto toDto(Product product) {
        return ProductDto.builder()
            .id(product.getId())
            .externalId(product.getExternalId())
            .name(product.getName())
            .category(product.getCategory())
            .brand(product.getBrand())
            .calories(product.getCalories())
            .price(product.getPrice())
            .nutrients(product.getNutrients())
            .imageUrl(product.getImageUrl())
            .approved(product.isApproved())
            .createdAt(product.getCreatedAt() != null ? product.getCreatedAt().toString() : null)
            .build();
    }
}
