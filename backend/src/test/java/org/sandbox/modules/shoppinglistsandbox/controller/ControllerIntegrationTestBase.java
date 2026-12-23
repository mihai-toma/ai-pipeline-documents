package org.sandbox.modules.shoppinglistsandbox.controller;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.sandbox.modules.shoppinglistsandbox.entity.Category;
import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingListItem;
import org.sandbox.modules.shoppinglistsandbox.repository.CategoryRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ItemRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ShoppingListItemRepository;
import org.sandbox.modules.shoppinglistsandbox.repository.ShoppingListRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Shared setup. Every test runs in a transaction that is rolled back at the end (MockMvc runs in the same thread, so
 * the endpoints take part in it). This keeps the shared in-memory database as the tests found it (the seed data).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
abstract class ControllerIntegrationTestBase {

    static final long UNKNOWN_ID = 999_999L;

    @Autowired
    MockMvc mvc;
    @Autowired
    ShoppingListRepository lists;
    @Autowired
    ItemRepository items;
    @Autowired
    CategoryRepository categories;
    @Autowired
    ShoppingListItemRepository lines;
    @Autowired
    EntityManager em;

    ShoppingList newList(String name, boolean active) {
        return lists.save(new ShoppingList(null, name, null, active));
    }

    /** Give the price with 2 decimals: the entity keeps the value as it is until it is reloaded. */
    Item newItem(String name, String price) {
        Category other = categories.findByNameAndUserCreatedFalse("Other").orElseThrow();
        return items.save(new Item(null, name, new BigDecimal(price), null, other, false));
    }

    ShoppingListItem newLine(ShoppingList list, Item item, int quantity, boolean checked) {
        ShoppingListItem line = new ShoppingListItem(list, item, quantity);
        line.setChecked(checked);
        return lines.save(line);
    }

    Item seedItem(String name) {
        return items.findAll().stream().filter(i -> i.getName().equals(name)).findFirst().orElseThrow();
    }

    /** Writes the setup to the database and empties the persistence context, so the endpoint reads real rows. */
    void sync() {
        em.flush();
        em.clear();
    }

    ResultActions postJson(String url, String json) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    ResultActions addItem(Object listId, Object itemId, Integer quantity) throws Exception {
        String json = quantity == null ? "{\"itemId\":" + itemId + "}"
                : "{\"itemId\":" + itemId + ",\"quantity\":" + quantity + "}";
        return postJson("/shopping-lists/" + listId + "/items", json);
    }

    ResultActions getAll(String query) throws Exception {
        return mvc.perform(get("/shopping-list-all" + query));
    }

    ResultActions getOne(Object listId) throws Exception {
        return mvc.perform(get("/shopping-list/" + listId));
    }

    static long idOf(ResultActions result) throws Exception {
        return ((Number) JsonPath.read(result.andReturn().getResponse().getContentAsString(), "$.id")).longValue();
    }
}
