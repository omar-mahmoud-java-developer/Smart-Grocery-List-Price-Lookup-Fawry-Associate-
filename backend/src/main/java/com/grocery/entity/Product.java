package com.grocery.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_products_name", columnList = "name"),
    @Index(name = "idx_products_category", columnList = "category")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String externalId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(length = 100)
    private String category;

    @Column(length = 100)
    private String brand;

    @Builder.Default
    private Integer calories = 250;

    @Builder.Default
    private BigDecimal price = BigDecimal.valueOf(6.99);

    @Column(columnDefinition = "text")
    @Builder.Default
    private String nutrients = "{}";

    @Column(length = 500)
    private String imageUrl;

    @Builder.Default
    private boolean approved = true;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
