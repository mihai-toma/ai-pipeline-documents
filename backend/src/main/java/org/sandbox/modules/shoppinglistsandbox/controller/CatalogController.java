package org.sandbox.modules.shoppinglistsandbox.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.sandbox.modules.shoppinglistsandbox.model.CategoryRequest;
import org.sandbox.modules.shoppinglistsandbox.model.CategoryResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ItemRequest;
import org.sandbox.modules.shoppinglistsandbox.model.ItemResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListNameResponse;
import org.sandbox.modules.shoppinglistsandbox.service.CatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService service;

    @GetMapping("/categories")
    public List<CategoryResponse> getCategories() {
        return service.getCategories();
    }

    @PostMapping("/categories")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        CategoryResponse response = service.createCategory(request);
        return ResponseEntity.created(URI.create("/categories/" + response.id())).body(response);
    }

    @PutMapping("/categories/{categoryId}")
    public CategoryResponse updateCategory(@PathVariable Long categoryId,
                                           @Valid @RequestBody CategoryRequest request) {
        return service.updateCategory(categoryId, request);
    }

    @DeleteMapping("/categories/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long categoryId) {
        service.deleteCategory(categoryId);
    }

    @GetMapping("/items")
    public List<ItemResponse> getItems(@RequestParam(required = false) Long categoryId) {
        return service.getItems(categoryId);
    }

    @PostMapping("/items")
    public ResponseEntity<ItemResponse> createItem(@Valid @RequestBody ItemRequest request) {
        ItemResponse response = service.createItem(request);
        return ResponseEntity.created(URI.create("/items/" + response.id())).body(response);
    }

    @PutMapping("/items/{itemId}")
    public ItemResponse updateItem(@PathVariable Long itemId, @Valid @RequestBody ItemRequest request) {
        return service.updateItem(itemId, request);
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteItem(@PathVariable Long itemId) {
        service.deleteItem(itemId);
    }

    @GetMapping("/items/{itemId}/lists")
    public List<ShoppingListNameResponse> getItemLists(@PathVariable Long itemId) {
        return service.getItemLists(itemId);
    }
}
