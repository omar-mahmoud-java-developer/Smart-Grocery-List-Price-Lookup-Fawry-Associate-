package com.grocery.service;

import com.grocery.config.MealDbClient;
import com.grocery.dto.response.MealDto;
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

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {
    private static final BigDecimal DEFAULT_PRICE = BigDecimal.valueOf(6.99);
    private static final int DEFAULT_CALORIES = 250;

    private final ProductRepository productRepository;
    private final MealDbClient mealDbClient;

    @Override
    public List<ProductDto> searchExternal(String query) {
        log.info("Searching MealDB for: {}", query);
        return mealDbClient.searchMeals(query).stream()
            .map(this::toExternalProductDto)
            .toList();
    }

    @Override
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

    @Override
    @Transactional
    public List<ProductDto> bulkSave(List<ProductDto> dtos) {
        log.info("Bulk saving {} products", dtos.size());
        List<Product> toSave = dtos.stream()
            .filter(dto -> !productRepository.existsByExternalId(dto.getExternalId()))
            .map(this::toEntity)
            .toList();

        List<Product> saved = productRepository.saveAll(toSave);
        log.info("Bulk saved {} products (skipped {} duplicates)", saved.size(), dtos.size() - saved.size());
        return saved.stream().map(this::toDto).toList();
    }

    @Override
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        productRepository.delete(product);
        log.info("Product deleted: id={}", id);
    }

    @Override
    public Page<ProductDto> getAllPaginated(Pageable pageable) {
        return productRepository.findAll(pageable).map(this::toDto);
    }

    @Override
    public Page<ProductDto> getApprovedPaginated(Pageable pageable) {
        return productRepository.findAllByApprovedTrue(pageable).map(this::toDto);
    }

    @Override
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        return toDto(product);
    }

    @Override
    public Page<ProductDto> searchApproved(String query, String category, Pageable pageable) {
        return productRepository.searchApproved(query, category, pageable).map(this::toDto);
    }

    private ProductDto toExternalProductDto(MealDto meal) {
        String category = meal.getStrCategory();
        return ProductDto.builder()
            .externalId(meal.getIdMeal())
            .name(meal.getStrMeal())
            .category(category)
            .brand(meal.getStrArea())
            .imageUrl(meal.getStrMealThumb())
            .calories(estimateCalories(category))
            .price(estimatePrice(category))
            .approved(true)
            .build();
    }

    private BigDecimal estimatePrice(String category) {
        if (category == null) {
            return DEFAULT_PRICE;
        }

        return switch (category) {
            case "Seafood" -> BigDecimal.valueOf(15.99);
            case "Lamb" -> BigDecimal.valueOf(13.99);
            case "Beef" -> BigDecimal.valueOf(12.99);
            case "Pork" -> BigDecimal.valueOf(9.99);
            case "Chicken" -> BigDecimal.valueOf(8.99);
            case "Vegetarian" -> BigDecimal.valueOf(6.99);
            case "Starter" -> BigDecimal.valueOf(6.49);
            case "Pasta" -> BigDecimal.valueOf(5.99);
            case "Breakfast" -> BigDecimal.valueOf(5.49);
            case "Dessert" -> BigDecimal.valueOf(4.99);
            case "Side" -> BigDecimal.valueOf(3.99);
            default -> DEFAULT_PRICE;
        };
    }

    private int estimateCalories(String category) {
        if (category == null) {
            return DEFAULT_CALORIES;
        }

        return switch (category) {
            case "Dessert" -> 450;
            case "Beef" -> 400;
            case "Lamb" -> 380;
            case "Pork", "Pasta" -> 350;
            case "Breakfast" -> 320;
            case "Chicken" -> 300;
            case "Seafood" -> 220;
            case "Starter" -> 200;
            case "Vegetarian" -> 180;
            case "Side" -> 150;
            default -> DEFAULT_CALORIES;
        };
    }

    private Product toEntity(ProductDto dto) {
        return Product.builder()
            .externalId(dto.getExternalId())
            .name(dto.getName())
            .category(dto.getCategory())
            .brand(dto.getBrand())
            .calories(dto.getCalories())
            .price(dto.getPrice())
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
            .imageUrl(product.getImageUrl())
            .approved(product.isApproved())
            .createdAt(product.getCreatedAt() != null ? product.getCreatedAt().toString() : null)
            .build();
    }
}
