package org.sandbox.modules.shoppinglistsandbox.controller;

import org.junit.jupiter.api.Test;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** totalPrice (story 02-FS-list-layout, task 02): sum of price x quantity over all lines, on all five list responses. */
class TotalPriceIntegrationTest extends ControllerIntegrationTestBase {

    private ShoppingList seedList(String name) {
        return lists.findAll().stream().filter(l -> l.getName().equals(name)).findFirst().orElseThrow();
    }

    private ShoppingList listWithLines() {
        ShoppingList list = newList("L", true);
        newLine(list, newItem("A", "2.50"), 3, false);
        newLine(list, newItem("B", "1.10"), 1, true);
        return list;
    }

    @Test
    void seedListsHaveTheirTotalsInGetOne() throws Exception {
        String[] names = {"Grandma's list", "Mother", "Lidl", "Kaufland", "Aldi"};
        double[] totals = {16.93, 11.43, 22.49, 20.12, 12.32};
        for (int i = 0; i < names.length; i++) {
            getOne(seedList(names[i]).getId()).andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalPrice").value(totals[i]));
        }
    }

    @Test
    void emptyListHasTotalZeroWithTwoDecimalsInAllResponses() throws Exception {
        ShoppingList list = newList("aaa empty", true);
        sync();

        getOne(list.getId()).andExpect(jsonPath("$.totalPrice").value(0))
                .andExpect(content().string(containsString("\"totalPrice\":0.00")));
        getAll("").andExpect(jsonPath("$.shoppingLists[0].name").value("aaa empty"))
                .andExpect(jsonPath("$.shoppingLists[0].totalPrice").value(0))
                .andExpect(content().string(containsString("\"totalPrice\":0.00")));
        postJson("/shopping-lists", "{\"name\":\"New\"}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(0))
                .andExpect(content().string(containsString("\"totalPrice\":0.00")));
        mvc.perform(put("/shopping-lists/" + list.getId() + "/favorite")).andExpect(status().isOk())
                .andExpect(content().string(containsString("\"totalPrice\":0.00")));
    }

    @Test
    void quantityAboveOneAndCheckedLinesCount() throws Exception {
        // 2.50 x 3 (unchecked) + 1.10 x 1 (checked) = 8.60
        ShoppingList list = listWithLines();
        sync();

        getOne(list.getId()).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPrice").value(8.6))
                .andExpect(content().string(containsString("\"totalPrice\":8.60")));
        getAll("").andExpect(jsonPath("$.shoppingLists[?(@.id==" + list.getId() + ")].totalPrice").value(8.6));
    }

    @Test
    void inactiveListGetsATotalInGetOne() throws Exception {
        ShoppingList list = newList("Inactive", false);
        newLine(list, newItem("A", "2.00"), 2, false);
        sync();

        getOne(list.getId()).andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.totalPrice").value(4));
    }

    @Test
    void getAllGivesEachListOnThePageItsOwnTotal() throws Exception {
        ShoppingList one = newList("aaa one", true);
        ShoppingList two = newList("aab two", true);
        newList("aac none", true);
        newLine(one, newItem("A", "1.00"), 5, false);
        newLine(two, newItem("B", "3.33"), 3, false);
        sync();

        getAll("").andExpect(jsonPath("$.shoppingLists[0].totalPrice").value(5))
                .andExpect(jsonPath("$.shoppingLists[1].totalPrice").value(9.99))
                .andExpect(jsonPath("$.shoppingLists[2].totalPrice").value(0))
                .andExpect(jsonPath("$.shoppingLists[3].name").value("Aldi"))
                .andExpect(jsonPath("$.shoppingLists[3].totalPrice").value(12.32));
    }

    @Test
    void totalFollowsAddItemAndMergedQuantities() throws Exception {
        long listId = idOf(postJson("/shopping-lists", "{\"name\":\"End to end\"}").andExpect(status().isCreated()));
        long milk = seedItem("Whole milk 1L").getId();
        long apples = seedItem("Apples 1kg").getId();
        sync();

        getOne(listId).andExpect(jsonPath("$.totalPrice").value(0));
        addItem(listId, milk, 1).andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").doesNotExist())
                .andExpect(jsonPath("$.lineTotal").doesNotExist());
        double milkPrice = seedItem("Whole milk 1L").getPrice().doubleValue();
        double applesPrice = seedItem("Apples 1kg").getPrice().doubleValue();
        getOne(listId).andExpect(jsonPath("$.totalPrice").value(milkPrice));
        addItem(listId, apples, 2).andExpect(status().isCreated());
        addItem(listId, milk, 2).andExpect(status().isCreated());
        getOne(listId).andExpect(jsonPath("$.totalPrice").value(Math.round((milkPrice * 3 + applesPrice * 2) * 100) / 100.0));
    }

    @Test
    void markFavoriteAndGetFavoriteCarryTheTotal() throws Exception {
        ShoppingList list = listWithLines();
        sync();

        mvc.perform(put("/shopping-lists/" + list.getId() + "/favorite")).andExpect(status().isOk())
                .andExpect(jsonPath("$.favorite").value(true))
                .andExpect(jsonPath("$.totalPrice").value(8.6))
                .andExpect(content().string(containsString("\"totalPrice\":8.60")));
        mvc.perform(get("/shopping-lists/favorite")).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(list.getId()))
                .andExpect(jsonPath("$.totalPrice").value(8.6))
                .andExpect(content().string(containsString("\"totalPrice\":8.60")));
    }
}
