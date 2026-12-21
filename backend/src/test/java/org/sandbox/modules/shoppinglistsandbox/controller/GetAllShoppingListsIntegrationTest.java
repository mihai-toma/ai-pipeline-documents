package org.sandbox.modules.shoppinglistsandbox.controller;

import org.junit.jupiter.api.Test;
import org.sandbox.modules.shoppinglistsandbox.entity.Item;
import org.sandbox.modules.shoppinglistsandbox.entity.ShoppingList;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** GET /shopping-list-all (task 03, changed in task 04). The seed data is 5 active lists. */
class GetAllShoppingListsIntegrationTest extends ControllerIntegrationTestBase {

    /** Adds n active lists "Extra 1".."Extra n" on top of the 5 seed lists, so there is more than one page. */
    private void addExtraLists(int n) {
        for (int i = 1; i <= n; i++) {
            newList("Extra " + i, true);
        }
        sync();
    }

    @Test
    void startupStateIsFiveSeedListsOnOnePageSortedByName() throws Exception {
        getAll("").andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.shoppingLists[*].name").value(contains("Aldi", "Grandma's list", "Kaufland",
                        "Lidl", "Mother")))
                .andExpect(jsonPath("$.shoppingLists[*].itemCount").value(contains(3, 5, 4, 4, 4)))
                .andExpect(jsonPath("$.shoppingLists[*].totalPrice").value(contains(12.32, 16.93, 20.12, 22.49, 11.43)));
    }

    @Test
    void withoutPageReturnsFirstPageSortedByName() throws Exception {
        addExtraLists(7);

        getAll("").andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.shoppingLists[*].name").value(contains("Aldi", "Extra 1", "Extra 2", "Extra 3",
                        "Extra 4", "Extra 5", "Extra 6", "Extra 7", "Grandma's list", "Kaufland")));
    }

    @Test
    void pageZeroIsTheSameAsNoPage() throws Exception {
        addExtraLists(7);

        getAll("?page=0").andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.shoppingLists[0].name").value("Aldi"))
                .andExpect(jsonPath("$.shoppingLists", hasSize(10)));
    }

    @Test
    void pageOneReturnsTheRest() throws Exception {
        addExtraLists(7);

        getAll("?page=1").andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.shoppingLists[*].name").value(contains("Lidl", "Mother")));
    }

    @Test
    void pagePastTheEndGivesEmptyListWithRealTotals() throws Exception {
        addExtraLists(7);

        for (String page : new String[]{"2", "999"}) {
            getAll("?page=" + page).andExpect(status().isOk())
                    .andExpect(jsonPath("$.page").value(Integer.parseInt(page)))
                    .andExpect(jsonPath("$.shoppingLists", empty()))
                    .andExpect(jsonPath("$.totalElements").value(12))
                    .andExpect(jsonPath("$.totalPages").value(2));
        }
    }

    @Test
    void negativeOrNonNumericPageGivesBadRequest() throws Exception {
        getAll("?page=-1").andExpect(status().isBadRequest());
        getAll("?page=abc").andExpect(status().isBadRequest());
        getAll("?page=1.5").andExpect(status().isBadRequest());
    }

    @Test
    void sortIgnoresCaseThenIdAndAppliesAcrossPages() throws Exception {
        ShoppingList lowerAldi = newList("aldi", true);
        ShoppingList upperAldi = newList("ALDI", true);
        ShoppingList first = newList("aaa first", true);
        for (int i = 1; i <= 4; i++) {
            newList("zzz " + i, true);
        }
        sync();

        // 12 active lists. Seed "Aldi" has the lowest id of the three equal names, then the new ones by id.
        getAll("?page=0").andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.shoppingLists[*].name").value(contains("aaa first", "Aldi", "aldi",
                        "ALDI", "Grandma's list", "Kaufland", "Lidl", "Mother", "zzz 1", "zzz 2")))
                .andExpect(jsonPath("$.shoppingLists[0].id").value(first.getId()))
                .andExpect(jsonPath("$.shoppingLists[2].id").value(lowerAldi.getId()))
                .andExpect(jsonPath("$.shoppingLists[3].id").value(upperAldi.getId()));
        // The order holds across the page border: the page is cut after the sort.
        getAll("?page=1").andExpect(jsonPath("$.shoppingLists[*].name").value(contains("zzz 3", "zzz 4")));
    }

    @Test
    void inactiveListsAreHiddenAndNotCounted() throws Exception {
        ShoppingList inactive = newList("AAA inactive", false);
        sync();

        getAll("").andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.shoppingLists[0].name").value("Aldi"))
                .andExpect(jsonPath("$.shoppingLists[?(@.id==" + inactive.getId() + ")]", empty()));
    }

    @Test
    void noActiveListsGivesEmptyResultWithZeroTotals() throws Exception {
        lists.findAll().forEach(l -> l.setActive(false));
        sync();

        getAll("").andExpect(status().isOk())
                .andExpect(jsonPath("$.shoppingLists", empty()))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    void itemCountIsTheNumberOfDifferentItemsNotTheSumOfQuantities() throws Exception {
        ShoppingList withItems = newList("aaa with items", true);
        ShoppingList withoutItems = newList("aab without items", true);
        Item a = newItem("Item A", "1.00");
        Item b = newItem("Item B", "2.00");
        newLine(withItems, a, 5, false);
        newLine(withItems, b, 1, true);
        sync();

        getAll("").andExpect(status().isOk())
                .andExpect(jsonPath("$.shoppingLists[0].id").value(withItems.getId()))
                .andExpect(jsonPath("$.shoppingLists[0].itemCount").value(2))
                .andExpect(jsonPath("$.shoppingLists[1].id").value(withoutItems.getId()))
                .andExpect(jsonPath("$.shoppingLists[1].itemCount").value(0))
                .andExpect(jsonPath("$.shoppingLists[2].name").value("Aldi"))
                .andExpect(jsonPath("$.shoppingLists[2].itemCount").value(3));
    }

    @Test
    void listFieldsAreIdNameDescriptionActiveItemCountWithNullDescriptionAsNull() throws Exception {
        newList("aaa null description", true);
        sync();

        getAll("").andExpect(status().isOk())
                .andExpect(jsonPath("$.shoppingLists[0].name").value("aaa null description"))
                .andExpect(jsonPath("$.shoppingLists[0].description").value(nullValue()))
                .andExpect(jsonPath("$.shoppingLists[0].active").value(true))
                .andExpect(jsonPath("$.shoppingLists[0].id").exists())
                .andExpect(jsonPath("$.shoppingLists[0].price").doesNotExist())
                .andExpect(jsonPath("$.shoppingLists[1].name").value("Aldi"))
                .andExpect(jsonPath("$.shoppingLists[1].description").value(nullValue()))
                .andExpect(jsonPath("$.shoppingLists[2].name").value("Grandma's list"))
                .andExpect(jsonPath("$.shoppingLists[2].description").value("Weekly shop for Grandma"));
    }
}
