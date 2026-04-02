package com.grocery.client;

import com.grocery.dto.response.MealDto;
import com.grocery.dto.response.MealResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;

@Component
@Slf4j
public class MealDbClient {

    private final WebClient webClient;

    public MealDbClient(WebClient webClient) {
        this.webClient = webClient;
    }

    public List<MealDto> searchMeals(String query) {
        try {
            MealResponse response = webClient.get()
                .uri("/search.php?s=" + query)
                .retrieve()
                .bodyToMono(MealResponse.class)
                .timeout(Duration.ofSeconds(5))
                .retry(2)
                .block();

            if (response == null || response.getMeals() == null) {
                log.warn("No meals found for query: {}", query);
                return List.of();
            }
            return response.getMeals();
        } catch (Exception e) {
            log.error("Error calling TheMealDB: {}", e.getMessage());
            return List.of();
        }
    }
}
