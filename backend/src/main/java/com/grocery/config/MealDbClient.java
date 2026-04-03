package com.grocery.config;

import com.grocery.dto.response.MealDto;
import com.grocery.dto.response.MealResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Component
@Slf4j
public class MealDbClient {

    private final RestTemplate restTemplate;

    public MealDbClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<MealDto> searchMeals(String query) {
        try {
            MealResponse response = restTemplate.getForObject(
                "/search.php?s={query}",
                MealResponse.class,
                query
            );

            if (response == null || response.getMeals() == null) {
                log.info("No meals found for query={}", query);
                return List.of();
            }
            return response.getMeals();
        } catch (RestClientException ex) {
            log.error("Error calling TheMealDB for query={}", query, ex);
            return List.of();
        }
    }
}
