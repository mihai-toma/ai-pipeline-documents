package org.sandbox.modules.shoppinglistsandbox.controller;

import org.junit.jupiter.api.Test;
import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** GET /shopping-list/{listId} (task 05). */
class GetShoppingListIntegrationTest extends ControllerIntegrationTestBase {

    @Test
    void emptyListGivesOkWithNoItems() throws Exception {
        ShoppingList list = lists.save(new ShoppingList(null, "Empty", "nothing yet", true));
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(list.getId()))
                .andExpect(jsonPath("$.name").value("Empty"))
                .andExpect(jsonPath("$.description").value("nothing yet"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.itemCount").value(0))
                .andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void nullDescriptionIsNull() throws Exception {
        ShoppingList list = newList("No description", true);
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value(nullValue()));
    }

    @Test
    void listWithNoItemsIsReturned() throws Exception {
        ShoppingList milk = newList("Milk", true);
        sync();

        getOne(milk.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Milk"))
                .andExpect(jsonPath("$.itemCount").value(0))
                .andExpect(jsonPath("$.items", empty()));
    }

    @Test
    void lineFieldsAreItemIdNamePriceWithTwoDecimalsQuantityAndChecked() throws Exception {
        ShoppingList list = newList("L", true);
        Item tomatoes = seedItem("Tomatoes 1kg");
        Item item = newItem("Cheese", "2.50");
        newLine(list, tomatoes, 4, true);
        newLine(list, item, 1, false);
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(2))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].itemId").value(item.getId()))
                .andExpect(jsonPath("$.items[0].name").value("Cheese"))
                .andExpect(jsonPath("$.items[0].price").value(2.5))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.items[0].checked").value(false))
                .andExpect(jsonPath("$.items[1].itemId").value(tomatoes.getId()))
                .andExpect(jsonPath("$.items[1].quantity").value(4))
                .andExpect(jsonPath("$.items[1].checked").value(true))
                // 2 decimals as text: 2.50 and 3.10, not 2.5 and 3.1
                .andExpect(content().string(containsString("\"price\":2.50")))
                .andExpect(content().string(containsString("\"price\":3.10")));
    }

    @Test
    void responseHasTotalPriceButNoListPriceNoLineTotalAndNoItemDescription() throws Exception {
        ShoppingList list = newList("L", true);
        newLine(list, newItem("Milk", "1.20"), 2, false);
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(2.4))
                .andExpect(content().string(containsString("\"totalPrice\":2.40")))
                .andExpect(jsonPath("$.price").doesNotExist())
                .andExpect(jsonPath("$.total").doesNotExist())
                .andExpect(jsonPath("$.items[0].total").doesNotExist())
                .andExpect(jsonPath("$.items[0].lineTotal").doesNotExist())
                .andExpect(jsonPath("$.items[0].description").doesNotExist());
    }

    @Test
    void itemsAreSortedByNameIgnoringCaseThenByItemId() throws Exception {
        ShoppingList list = newList("L", true);
        Item upperCherry = newItem("Cherry", "1.00");
        Item lowerBanana = newItem("banana", "1.00");
        Item apple = newItem("Apple", "1.00");
        Item upperBanana = newItem("Banana", "1.00");
        // lines are saved in an order that is neither by name nor by item id
        newLine(list, upperCherry, 1, false);
        newLine(list, upperBanana, 1, false);
        newLine(list, apple, 1, false);
        newLine(list, lowerBanana, 1, false);
        sync();

        // ignoring case: Apple, banana/Banana, Cherry; a case-sensitive sort would put "Cherry" before "banana".
        // "banana" has the lower item id, so it comes before "Banana"
        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].itemId").value(contains(apple.getId().intValue(),
                        lowerBanana.getId().intValue(), upperBanana.getId().intValue(), upperCherry.getId().intValue())))
                .andExpect(jsonPath("$.items[*].name").value(contains("Apple", "banana", "Banana", "Cherry")));
    }

    @Test
    void itemsWithEqualNamesAreSortedByItemId() throws Exception {
        ShoppingList list = newList("L", true);
        Item first = newItem("Same", "1.00");
        Item second = newItem("Same", "2.00");
        Item third = newItem("Same", "3.00");
        newLine(list, third, 1, false);
        newLine(list, first, 1, false);
        newLine(list, second, 1, false);
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.itemCount").value(3))
                .andExpect(jsonPath("$.items[*].itemId").value(contains(first.getId().intValue(),
                        second.getId().intValue(), third.getId().intValue())));
    }

    @Test
    void onlyTheItemsOfTheRequestedListAreReturned() throws Exception {
        ShoppingList one = newList("One", true);
        ShoppingList two = newList("Two", true);
        Item a = newItem("A", "1.00");
        Item b = newItem("B", "1.00");
        Item c = newItem("C", "1.00");
        newLine(one, a, 1, false);
        newLine(two, b, 1, false);
        newLine(two, c, 1, false);
        sync();

        getOne(one.getId()).andExpect(jsonPath("$.itemCount").value(1))
                .andExpect(jsonPath("$.items[*].name").value(contains("A")));
        getOne(two.getId()).andExpect(jsonPath("$.itemCount").value(2))
                .andExpect(jsonPath("$.items[*].name").value(contains("B", "C")));
    }

    @Test
    void itemCountIsTheNumberOfDifferentItemsNotTheSumOfQuantities() throws Exception {
        ShoppingList list = newList("L", true);
        newLine(list, newItem("A", "1.00"), 10, false);
        newLine(list, newItem("B", "1.00"), 20, false);
        sync();

        getOne(list.getId()).andExpect(jsonPath("$.itemCount").value(2))
                .andExpect(jsonPath("$.items", hasSize(2)));
    }

    @Test
    void inactiveListIsStillReturnedWithActiveFalse() throws Exception {
        ShoppingList list = newList("Inactive", false);
        newLine(list, newItem("A", "1.00"), 1, false);
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.itemCount").value(1));
    }

    @Test
    void itemsAddedThroughTheEndpointShowUpMergedAndSorted() throws Exception {
        long listId = idOf(postJson("/shopping-lists", "{\"name\":\"End to end\"}").andExpect(status().isCreated()));
        Item milk = seedItem("Whole milk 1L");
        Item apples = seedItem("Apples 1kg");
        sync();

        addItem(listId, milk.getId(), 1).andExpect(status().isCreated());
        addItem(listId, apples.getId(), 2).andExpect(status().isCreated());
        addItem(listId, milk.getId(), 2).andExpect(status().isCreated());

        getOne(listId).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("End to end"))
                .andExpect(jsonPath("$.itemCount").value(2))
                .andExpect(jsonPath("$.items[0].name").value("Apples 1kg"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[1].name").value("Whole milk 1L"))
                .andExpect(jsonPath("$.items[1].quantity").value(3));
    }

    @Test
    void unknownZeroOrNegativeIdGivesNotFound() throws Exception {
        getOne(UNKNOWN_ID).andExpect(status().isNotFound());
        getOne(0).andExpect(status().isNotFound());
        getOne(-1).andExpect(status().isNotFound());
    }

    @Test
    void nonNumericIdGivesBadRequest() throws Exception {
        getOne("abc").andExpect(status().isBadRequest());
    }
}
