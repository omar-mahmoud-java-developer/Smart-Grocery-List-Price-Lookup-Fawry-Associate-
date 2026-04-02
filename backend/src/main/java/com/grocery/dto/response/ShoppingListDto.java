package com.grocery.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingListDto {
    private Long id;
    private List<ShoppingListItemDto> items;
    private BigDecimal total;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShoppingListItemDto {
        private Long id;
        private ProductDto product;
        private int quantity;
        private BigDecimal subtotal;
    }
}
