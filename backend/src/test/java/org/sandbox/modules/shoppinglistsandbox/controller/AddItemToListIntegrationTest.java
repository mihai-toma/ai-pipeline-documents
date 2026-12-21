package org.sandbox.modules.shoppinglistsandbox.controller;

import org.junit.jupiter.api.Test;
import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingListItem;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** POST /shopping-lists/{listId}/items (task 04). */
class AddItemToListIntegrationTest extends ControllerIntegrationTestBase {

    @Test
    void newItemIsAddedWithQuantityOneAndNotChecked() throws Exception {
        ShoppingList list = newList("L", true);
        Item tomatoes = seedItem("Tomatoes 1kg");
        sync();

        addItem(list.getId(), tomatoes.getId(), null).andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        "/shopping-lists/" + list.getId() + "/items/" + tomatoes.getId()))
                .andExpect(jsonPath("$.itemId").value(tomatoes.getId()))
                .andExpect(jsonPath("$.name").value("Tomatoes 1kg"))
                .andExpect(jsonPath("$.quantity").value(1))
                .andExpect(jsonPath("$.checked").value(false))
                // the seed price is 3.10: the trailing zero shows the 2 decimals
                .andExpect(content().string(containsString("\"price\":3.10")));

        ShoppingListItem saved = lines.findByShoppingListIdAndItemId(list.getId(), tomatoes.getId()).orElseThrow();
        assertThat(saved.getQuantity()).isEqualTo(1);
        assertThat(saved.isChecked()).isFalse();
    }

    @Test
    void givenQuantityIsUsed() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = seedItem("White bread");
        sync();

        addItem(list.getId(), item.getId(), 3).andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(3));
        assertThat(lines.findByShoppingListIdAndItemId(list.getId(), item.getId()).orElseThrow().getQuantity())
                .isEqualTo(3);
    }

    @Test
    void explicitNullQuantityMeansOne() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = seedItem("White bread");
        sync();

        postJson("/shopping-lists/" + list.getId() + "/items",
                "{\"itemId\":" + item.getId() + ",\"quantity\":null}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(1));
    }

    @Test
    void addingTheSameItemAgainAddsToTheQuantityInOneRow() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = seedItem("White bread");
        sync();

        addItem(list.getId(), item.getId(), 2).andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(2));
        addItem(list.getId(), item.getId(), 3).andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(5));
        addItem(list.getId(), item.getId(), null).andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(6));

        assertThat(lines.countByShoppingListId(list.getId())).isEqualTo(1);
        assertThat(lines.findByShoppingListIdAndItemId(list.getId(), item.getId()).orElseThrow().getQuantity())
                .isEqualTo(6);
    }

    @Test
    void addingToAnExistingRowKeepsItsCheckedFlag() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = newItem("Thing", "1.00");
        newLine(list, item, 2, true);
        sync();

        addItem(list.getId(), item.getId(), 1).andExpect(status().isCreated())
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.checked").value(true));
    }

    @Test
    void sameItemOnTwoListsGivesTwoSeparateRows() throws Exception {
        ShoppingList one = newList("One", true);
        ShoppingList two = newList("Two", true);
        Item item = seedItem("White bread");
        sync();

        addItem(one.getId(), item.getId(), 2).andExpect(status().isCreated());
        addItem(two.getId(), item.getId(), 4).andExpect(jsonPath("$.quantity").value(4));

        assertThat(lines.countByShoppingListId(one.getId())).isEqualTo(1);
        assertThat(lines.countByShoppingListId(two.getId())).isEqualTo(1);
    }

    @Test
    void inactiveListAcceptsItems() throws Exception {
        ShoppingList list = newList("Inactive", false);
        Item item = seedItem("White bread");
        sync();

        addItem(list.getId(), item.getId(), 1).andExpect(status().isCreated());
        assertThat(lines.countByShoppingListId(list.getId())).isEqualTo(1);
    }

    @Test
    void unknownFieldsAreIgnored() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = seedItem("White bread");
        sync();

        postJson("/shopping-lists/" + list.getId() + "/items",
                "{\"itemId\":" + item.getId() + ",\"checked\":true,\"foo\":1}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.checked").value(false));
    }

    @Test
    void quantityBelowOneGivesBadRequestAndAddsNothing() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = seedItem("White bread");
        sync();

        addItem(list.getId(), item.getId(), 0).andExpect(status().isBadRequest());
        addItem(list.getId(), item.getId(), -1).andExpect(status().isBadRequest());
        assertThat(lines.countByShoppingListId(list.getId())).isZero();
    }

    @Test
    void quantityBelowOneOnAnExistingRowLeavesItUnchanged() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = newItem("Thing", "1.00");
        newLine(list, item, 2, false);
        sync();

        addItem(list.getId(), item.getId(), 0).andExpect(status().isBadRequest());
        assertThat(lines.findByShoppingListIdAndItemId(list.getId(), item.getId()).orElseThrow().getQuantity())
                .isEqualTo(2);
    }

    @Test
    void invalidBodyGivesBadRequest() throws Exception {
        ShoppingList list = newList("L", true);
        Item item = seedItem("White bread");
        sync();
        String url = "/shopping-lists/" + list.getId() + "/items";

        postJson(url, "{}").andExpect(status().isBadRequest());
        postJson(url, "{\"itemId\":null}").andExpect(status().isBadRequest());
        postJson(url, "{\"quantity\":2}").andExpect(status().isBadRequest());
        postJson(url, "{\"itemId\":\"abc\"}").andExpect(status().isBadRequest());
        postJson(url, "{\"itemId\":" + item.getId() + ",\"quantity\":\"abc\"}").andExpect(status().isBadRequest());
        postJson(url, "{not json").andExpect(status().isBadRequest());
        postJson(url, "").andExpect(status().isBadRequest());
        assertThat(lines.countByShoppingListId(list.getId())).isZero();
    }

    @Test
    void nonNumericListIdGivesBadRequest() throws Exception {
        Item item = seedItem("White bread");
        addItem("abc", item.getId(), 1).andExpect(status().isBadRequest());
    }

    @Test
    void unknownListGivesNotFound() throws Exception {
        Item item = seedItem("White bread");
        addItem(UNKNOWN_ID, item.getId(), 1).andExpect(status().isNotFound());
    }

    @Test
    void unknownItemGivesNotFoundAndAddsNothing() throws Exception {
        ShoppingList list = newList("L", true);
        sync();

        addItem(list.getId(), UNKNOWN_ID, 1).andExpect(status().isNotFound());
        assertThat(lines.countByShoppingListId(list.getId())).isZero();
    }

    @Test
    void unknownListAndUnknownItemGivesNotFound() throws Exception {
        addItem(UNKNOWN_ID, UNKNOWN_ID, 1).andExpect(status().isNotFound());
    }

    @Test
    void wrongContentTypeGivesUnsupportedMediaType() throws Exception {
        ShoppingList list = newList("L", true);
        sync();

        mvc.perform(post("/shopping-lists/" + list.getId() + "/items").contentType(MediaType.TEXT_PLAIN)
                        .content("{\"itemId\":1}"))
                .andExpect(status().isUnsupportedMediaType());
    }
}
