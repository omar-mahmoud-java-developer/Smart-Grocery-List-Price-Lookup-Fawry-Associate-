package com.grocery.service;

import com.grocery.dto.response.ShoppingListDto;
import com.grocery.dto.response.ShoppingListDto.ShoppingListItemDto;
import com.grocery.entity.User;

public interface ShoppingListService {

    ShoppingListDto getUserList(User user);

    ShoppingListItemDto addItem(User user, Long productId, int quantity);

    ShoppingListItemDto updateQuantity(Long itemId, User user, int quantity);

    void removeItem(Long itemId, User user);
}
