package com.grocery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDto {
    private Long id;
    private String externalId;
    private String name;
    private String category;
    private String brand;
    private Integer calories;
    private BigDecimal price;
    private String nutrients;
    private String imageUrl;
    private boolean approved;
    private String createdAt;
}
