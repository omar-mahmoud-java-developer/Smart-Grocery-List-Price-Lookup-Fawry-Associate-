package com.grocery.service;

import com.grocery.dto.response.ProductDto;
import com.grocery.dto.response.ShoppingListDto;
import com.grocery.dto.response.ShoppingListDto.ShoppingListItemDto;
import com.grocery.entity.Product;
import com.grocery.entity.ShoppingList;
import com.grocery.entity.ShoppingListItem;
import com.grocery.entity.User;
import com.grocery.exception.ResourceNotFoundException;
import com.grocery.repository.ProductRepository;
import com.grocery.repository.ShoppingListItemRepository;
import com.grocery.repository.ShoppingListRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShoppingListServiceImpl implements ShoppingListService {

    private final ShoppingListRepository shoppingListRepository;
    private final ShoppingListItemRepository shoppingListItemRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public ShoppingListDto getUserList(User user) {
        ShoppingList list = getOrCreateList(user);
        return toDto(list);
    }

    @Override
    @Transactional
    public ShoppingListItemDto addItem(User user, Long productId, int quantity) {
        ShoppingList list = getOrCreateList(user);
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));

        var existingItem = shoppingListItemRepository
            .findByShoppingListIdAndProductId(list.getId(), productId);

        ShoppingListItem item;
        if (existingItem.isPresent()) {
            item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            log.info("Updated quantity for product {} in list {}", productId, list.getId());
        } else {
            item = ShoppingListItem.builder()
                .shoppingList(list)
                .product(product)
                .quantity(quantity)
                .build();
            log.info("Added product {} to list {}", productId, list.getId());
        }

        item = shoppingListItemRepository.save(item);
        return toItemDto(item);
    }

    @Override
    @Transactional
    public ShoppingListItemDto updateQuantity(Long itemId, User user, int quantity) {
        ShoppingListItem item = shoppingListItemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + itemId));

        if (!item.getShoppingList().getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Item does not belong to user");
        }

        item.setQuantity(quantity);
        item = shoppingListItemRepository.save(item);
        log.info("Updated item {} quantity to {}", itemId, quantity);
        return toItemDto(item);
    }

    @Override
    @Transactional
    public void removeItem(Long itemId, User user) {
        ShoppingListItem item = shoppingListItemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not found: " + itemId));

        if (!item.getShoppingList().getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Item does not belong to user");
        }

        shoppingListItemRepository.delete(item);
        log.info("Removed item {} from list", itemId);
    }

    private ShoppingList getOrCreateList(User user) {
        return shoppingListRepository.findByUserId(user.getId())
            .orElseGet(() -> {
                ShoppingList newList = ShoppingList.builder().user(user).build();
                return shoppingListRepository.save(newList);
            });
    }

    private ShoppingListDto toDto(ShoppingList list) {
        var items = list.getItems().stream()
            .map(this::toItemDto)
            .toList();

        BigDecimal total = items.stream()
            .map(ShoppingListItemDto::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ShoppingListDto.builder()
            .id(list.getId())
            .items(items)
            .total(total)
            .build();
    }

    private ShoppingListItemDto toItemDto(ShoppingListItem item) {
        Product p = item.getProduct();
        BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

        return ShoppingListItemDto.builder()
            .id(item.getId())
            .product(ProductDto.builder()
                .id(p.getId())
                .externalId(p.getExternalId())
                .name(p.getName())
                .category(p.getCategory())
                .brand(p.getBrand())
                .calories(p.getCalories())
                .price(p.getPrice())
                .imageUrl(p.getImageUrl())
                .approved(p.isApproved())
                .build())
            .quantity(item.getQuantity())
            .subtotal(subtotal)
            .build();
    }
}
