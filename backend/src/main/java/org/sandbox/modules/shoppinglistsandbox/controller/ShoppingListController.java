package org.sandbox.modules.shoppinglistsandbox.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.sandbox.modules.shoppinglistsandbox.model.AddItemRequest;
import org.sandbox.modules.shoppinglistsandbox.model.CreateShoppingListRequest;
import org.sandbox.modules.shoppinglistsandbox.model.ItemResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListDetailResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListItemResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListsResponse;
import org.sandbox.modules.shoppinglistsandbox.service.ShoppingListService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ShoppingListController {

    private final ShoppingListService service;

    @PostMapping("/shopping-lists")
    public ResponseEntity<ShoppingListResponse> create(@Valid @RequestBody CreateShoppingListRequest request) {
        ShoppingListResponse response = service.create(request);
        return ResponseEntity.created(URI.create("/shopping-lists/" + response.id())).body(response);
    }

    @PostMapping("/shopping-lists/{listId}/items")
    public ResponseEntity<ShoppingListItemResponse> addItem(@PathVariable Long listId,
                                                            @Valid @RequestBody AddItemRequest request) {
        ShoppingListItemResponse response = service.addItem(listId, request);
        return ResponseEntity.created(URI.create("/shopping-lists/" + listId + "/items/" + response.itemId()))
                .body(response);
    }

    @PutMapping("/shopping-lists/{listId}/favorite")
    public ShoppingListResponse markFavorite(@PathVariable Long listId) {
        return service.markFavorite(listId);
    }

    @GetMapping("/shopping-lists/favorite")
    public ShoppingListDetailResponse getFavorite() {
        return service.getFavorite();
    }

    @GetMapping("/shopping-list/{listId}")
    public ShoppingListDetailResponse get(@PathVariable Long listId) {
        return service.get(listId);
    }

    @GetMapping("/items")
    public List<ItemResponse> getItems() {
        return service.getItems();
    }

    @GetMapping("/shopping-list-all")
    public ShoppingListsResponse getAll(@RequestParam(defaultValue = "0") @Min(0) int page) {
        return service.getAll(page);
    }
}
