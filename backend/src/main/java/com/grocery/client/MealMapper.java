package com.grocery.client;

import com.grocery.dto.response.MealDto;
import com.grocery.dto.response.ProductDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class MealMapper {

    private static final Map<String, BigDecimal> PRICE_MAP = Map.ofEntries(
        Map.entry("Beef", BigDecimal.valueOf(12.99)),
        Map.entry("Seafood", BigDecimal.valueOf(15.99)),
        Map.entry("Lamb", BigDecimal.valueOf(13.99)),
        Map.entry("Chicken", BigDecimal.valueOf(8.99)),
        Map.entry("Pork", BigDecimal.valueOf(9.99)),
        Map.entry("Vegetarian", BigDecimal.valueOf(6.99)),
        Map.entry("Pasta", BigDecimal.valueOf(5.99)),
        Map.entry("Dessert", BigDecimal.valueOf(4.99)),
        Map.entry("Breakfast", BigDecimal.valueOf(5.49)),
        Map.entry("Side", BigDecimal.valueOf(3.99)),
        Map.entry("Starter", BigDecimal.valueOf(6.49))
    );

    private static final Map<String, Integer> CALORIE_MAP = Map.ofEntries(
        Map.entry("Beef", 400),
        Map.entry("Lamb", 380),
        Map.entry("Pork", 350),
        Map.entry("Chicken", 300),
        Map.entry("Seafood", 220),
        Map.entry("Pasta", 350),
        Map.entry("Vegetarian", 180),
        Map.entry("Dessert", 450),
        Map.entry("Breakfast", 320),
        Map.entry("Side", 150),
        Map.entry("Starter", 200)
    );

    public ProductDto map(MealDto meal) {
        String category = meal.getStrCategory();
        return ProductDto.builder()
            .externalId(meal.getIdMeal())
            .name(meal.getStrMeal())
            .category(category)
            .brand(meal.getStrArea())
            .imageUrl(meal.getStrMealThumb())
            .calories(CALORIE_MAP.getOrDefault(category, 250))
            .price(PRICE_MAP.getOrDefault(category, BigDecimal.valueOf(6.99)))
            .nutrients("{}")
            .approved(true)
            .build();
    }
}
