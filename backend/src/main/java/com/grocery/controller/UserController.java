package com.grocery.controller;

import com.grocery.dto.request.AddItemRequest;
import com.grocery.dto.request.UpdateQuantityRequest;
import com.grocery.dto.response.PagedResponse;
import com.grocery.dto.response.ProductDto;
import com.grocery.dto.response.ShoppingListDto;
import com.grocery.entity.User;
import com.grocery.service.ProductService;
import com.grocery.service.ShoppingListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final ProductService productService;
    private final ShoppingListService shoppingListService;

    @GetMapping("/products")
    public ResponseEntity<PagedResponse<ProductDto>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(PagedResponse.from(productService.getApprovedPaginated(PageRequest.of(page, size))));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/products/search")
    public ResponseEntity<PagedResponse<ProductDto>> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(PagedResponse.from(
            productService.searchApproved(q, category, PageRequest.of(page, size))));
    }

    @GetMapping("/shopping-list")
    public ResponseEntity<ShoppingListDto> getShoppingList(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(shoppingListService.getUserList(user));
    }

    @PostMapping("/shopping-list/items")
    public ResponseEntity<ShoppingListDto.ShoppingListItemDto> addItem(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddItemRequest request) {
        return ResponseEntity.ok(shoppingListService.addItem(user, request.getProductId(), request.getQuantity()));
    }

    @PutMapping("/shopping-list/items/{itemId}")
    public ResponseEntity<ShoppingListDto.ShoppingListItemDto> updateQuantity(
            @AuthenticationPrincipal User user,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateQuantityRequest request) {
        return ResponseEntity.ok(shoppingListService.updateQuantity(itemId, user, request.getQuantity()));
    }

    @DeleteMapping("/shopping-list/items/{itemId}")
    public ResponseEntity<Void> removeItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long itemId) {
        shoppingListService.removeItem(itemId, user);
        return ResponseEntity.noContent().build();
    }
}
