package org.sandbox.modules.shoppinglistsandbox.service;

import lombok.RequiredArgsConstructor;
import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingListItem;
import org.sandbox.modules.shoppinglistsandbox.model.AddItemRequest;
import org.sandbox.modules.shoppinglistsandbox.model.CreateShoppingListRequest;
import org.sandbox.modules.shoppinglistsandbox.model.ItemResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListDetailResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListItemResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListResponse;
import org.sandbox.modules.shoppinglistsandbox.model.ShoppingListsResponse;
import org.sandbox.modules.shoppinglistsandbox.repository.ItemRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ShoppingListItemRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ShoppingListRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShoppingListService {

    private static final int PAGE_SIZE = 10;
    private static final BigDecimal ZERO_PRICE = new BigDecimal("0.00");

    private final ShoppingListRepository repository;
    private final ItemRepository itemRepository;
    private final ShoppingListItemRepository shoppingListItemRepository;

    public ShoppingListResponse create(CreateShoppingListRequest request) {
        ShoppingList saved = repository.save(new ShoppingList(null, request.name(), request.description(), true));
        return toResponse(saved, ZERO_PRICE);
    }

    public ShoppingListsResponse getAll(int page) {
        Sort sort = Sort.by(Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id"));
        Page<ShoppingList> result = repository.findByActiveTrue(PageRequest.of(page, PAGE_SIZE, sort));
        Map<Long, BigDecimal> totals = totalPrices(result.getContent().stream().map(ShoppingList::getId).toList());
        return new ShoppingListsResponse(result.map(l -> toResponse(l, totals.getOrDefault(l.getId(), ZERO_PRICE)))
                .getContent(), result.getNumber(),
                PAGE_SIZE, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public ShoppingListItemResponse addItem(Long listId, AddItemRequest request) {
        ShoppingList list = repository.findById(listId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Item item = itemRepository.findById(request.itemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        int quantity = request.quantity() == null ? 1 : request.quantity();
        ShoppingListItem line = shoppingListItemRepository.findByShoppingListIdAndItemId(listId, item.getId())
                .map(existing -> {
                    existing.setQuantity(Math.addExact(existing.getQuantity(), quantity));
                    return existing;
                })
                .orElseGet(() -> new ShoppingListItem(list, item, quantity));
        shoppingListItemRepository.save(line);
        return toItemResponse(line);
    }

    @Transactional
    public ShoppingListResponse markFavorite(Long listId) {
        ShoppingList list = repository.findById(listId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        repository.findByFavoriteTrue().forEach(old -> old.setFavorite(false));
        list.setFavorite(true);
        return toResponse(list, totalPrices(List.of(listId)).getOrDefault(listId, ZERO_PRICE));
    }

    @Transactional(readOnly = true)
    public ShoppingListDetailResponse get(Long listId) {
        ShoppingList list = repository.findById(listId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return toDetailResponse(list);
    }

    @Transactional(readOnly = true)
    public ShoppingListDetailResponse getFavorite() {
        ShoppingList list = repository.findFirstByFavoriteTrueOrderByIdAsc()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return toDetailResponse(list);
    }

    private ShoppingListDetailResponse toDetailResponse(ShoppingList list) {
        Sort sort = Sort.by(Sort.Order.asc("item.name").ignoreCase(), Sort.Order.asc("item.id"));
        List<ShoppingListItemResponse> items = shoppingListItemRepository.findByShoppingListId(list.getId(), sort).stream()
                .map(this::toItemResponse)
                .toList();
        BigDecimal total = items.stream().map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(ZERO_PRICE, BigDecimal::add);
        return new ShoppingListDetailResponse(list.getId(), list.getName(), list.getDescription(), list.isActive(),
                list.isFavorite(), items.size(), total, items);
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getItems() {
        Sort sort = Sort.by(Sort.Order.asc("name").ignoreCase(), Sort.Order.asc("id"));
        return itemRepository.findAll(sort).stream()
                .map(item -> new ItemResponse(item.getId(), item.getName(), item.getPrice(), item.getDescription()))
                .toList();
    }

    private ShoppingListItemResponse toItemResponse(ShoppingListItem line) {
        Item item = line.getItem();
        return new ShoppingListItemResponse(item.getId(), item.getName(), item.getPrice(), line.getQuantity(),
                line.isChecked());
    }

    /** One grouped query for all the given lists. Lists with no lines are not in the map. */
    private Map<Long, BigDecimal> totalPrices(List<Long> listIds) {
        if (listIds.isEmpty()) {
            return Map.of();
        }
        return shoppingListItemRepository.sumTotalPriceByShoppingListIdIn(listIds).stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (BigDecimal) row[1]));
    }

    private ShoppingListResponse toResponse(ShoppingList list, BigDecimal totalPrice) {
        return new ShoppingListResponse(list.getId(), list.getName(), list.getDescription(), list.isActive(),
                list.isFavorite(), shoppingListItemRepository.countByShoppingListId(list.getId()), totalPrice);
    }
}
