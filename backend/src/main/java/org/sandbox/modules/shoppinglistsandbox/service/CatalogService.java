package org.sandbox.modules.shoppinglistsandbox.service;

import lombok.RequiredArgsConstructor;
import org.sandbox.modules.shoppinglistsandbox.entity.Category;
import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.sandbox.modules.shoppinglistsandbox.model.CategoryRequest;
import org.sandbox.modules.shoppinglistsandbox.model.CategoryResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ItemRequest;
import org.sandbox.modules.shoppinglistsandbox.model.ItemResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListNameResponse;
import org.sandbox.modules.shoppinglistsandbox.repository.CategoryRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ItemRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ShoppingListItemRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

/** The item catalog and its categories. Only what the user created can be changed or deleted,
 * except that the price of a default item can be changed. */
@Service
@RequiredArgsConstructor
public class CatalogService {

    /** The default category that takes the items of a deleted one. Seeded by data.sql. */
    private static final String FALLBACK_CATEGORY = "Other";
    private static final Sort BY_NAME = Sort.by(Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id"));

    private final CategoryRepository categoryRepository;
    private final ItemRepository itemRepository;
    private final ShoppingListItemRepository shoppingListItemRepository;

    public List<CategoryResponse> getCategories() {
        return categoryRepository.findAll(BY_NAME).stream()
                .map(CatalogService::toCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return toCategoryResponse(categoryRepository.save(new Category(null, request.name(), true)));
    }

    @Transactional
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {
        Category category = userCategory(categoryId);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.name(), categoryId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        category.setName(request.name());
        return toCategoryResponse(category);
    }

    @Transactional
    public void deleteCategory(Long categoryId) {
        Category category = userCategory(categoryId);
        Category fallback = categoryRepository.findByNameAndUserCreatedFalse(FALLBACK_CATEGORY).orElseThrow();
        itemRepository.findByCategoryId(categoryId, BY_NAME).forEach(item -> item.setCategory(fallback));
        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getItems(Long categoryId) {
        List<Item> items = categoryId == null ? itemRepository.findAll(BY_NAME)
                : itemRepository.findByCategoryId(categoryId, BY_NAME);
        return items.stream().map(this::toItemResponse).toList();
    }

    @Transactional
    public ItemResponse createItem(ItemRequest request) {
        if (itemRepository.existsByNameIgnoreCase(request.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        Item item = new Item();
        item.setUserCreated(true);
        apply(item, request);
        return toItemResponse(itemRepository.save(item));
    }

    @Transactional
    public ItemResponse updateItem(Long itemId, ItemRequest request) {
        Item item = findItem(itemId);
        if (!item.isUserCreated()) {
            if (!request.name().equals(item.getName())
                    || !request.categoryId().equals(item.getCategory().getId())
                    || !Objects.equals(request.description(), item.getDescription())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
            item.setPrice(request.price().setScale(2));
            return toItemResponse(item);
        }
        if (itemRepository.existsByNameIgnoreCaseAndIdNot(request.name(), itemId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        apply(item, request);
        return toItemResponse(item);
    }

    @Transactional
    public void deleteItem(Long itemId) {
        Item item = userItem(itemId);
        shoppingListItemRepository.deleteByItemId(itemId);
        itemRepository.delete(item);
    }

    @Transactional(readOnly = true)
    public List<ShoppingListNameResponse> getItemLists(Long itemId) {
        if (!itemRepository.existsById(itemId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        Sort sort = Sort.by(Sort.Order.asc("shoppingList.name").ignoreCase(), Sort.Order.asc("shoppingList.id"));
        return shoppingListItemRepository.findByItemId(itemId, sort).stream()
                .map(line -> new ShoppingListNameResponse(line.getShoppingList().getId(),
                        line.getShoppingList().getName()))
                .toList();
    }

    static CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.isUserCreated());
    }

    private Category userCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!category.isUserCreated()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return category;
    }

    private Item findItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Item userItem(Long itemId) {
        Item item = findItem(itemId);
        if (!item.isUserCreated()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return item;
    }

    private void apply(Item item, ItemRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST));
        item.setName(request.name());
        // never rounds: the request has already cut the price to at most 2 decimals
        item.setPrice(request.price().setScale(2));
        item.setDescription(request.description());
        item.setCategory(category);
    }

    private ItemResponse toItemResponse(Item item) {
        return new ItemResponse(item.getId(), item.getName(), item.getPrice(), item.getDescription(),
                toCategoryResponse(item.getCategory()), item.isUserCreated());
    }
}
