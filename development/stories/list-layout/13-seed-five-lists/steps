## 2. Agent A clarity check (round 1)
Status: done

Clarity check, task 13-seed-five-lists, round 1. Already decided by the human (not asked again): the 5 names (Grandma's list, Mother, Lidl, Kaufland, Aldi), a few catalog items per list, tests updated so `./mvnw verify` stays green (exception to "implementer writes no tests").

What I found in the code: `data.sql` inserts 20 lists (all active, 5 with NULL description, `favorite` not set so false) and 20 catalog items, and no `shopping_list_item` rows. `ShoppingListItem` has `shopping_list_id`, `item_id`, `quantity` (not null, default 1), `checked` (not null, default false) and a unique constraint on (list, item). Ids are IDENTITY, so a seed row has to find its list and item by name (or rely on id order). Tests that depend on the seed: all of `GetAllShoppingListsIntegrationTest` except the bad-page and no-active test (counts 20, 2 pages, names Apples..Eggs / Milk..Yogurt, "Apples" at index 0 or 2, "Weekly apples purchase", itemCount 0 of Apples, 23-list sort test), `GetShoppingListIntegrationTest.seedListWithNoItemsIsReturned` (list "Milk", itemCount 0). Tests that only use catalog items by name (`seedItem("Tomatoes 1kg")`, "White bread", "Whole milk 1L", "Apples 1kg") break only if the catalog changes. `CreateShoppingListIntegrationTest` and `AddItemToListIntegrationTest` do not depend on the seed lists. The tests are `@Transactional` and rolled back, so extra rows made in a test do not leak. No existing test covers favorite, `GET /items`, or the 404 of get-favorite.

1. Presumption: The item catalog stays as it is (20 items, same names and prices) and the seed only adds `shopping_list_item` rows. I would not add, rename or re-price catalog items.
   Question: Is the catalog unchanged? (Existing tests look items up by name, and prices drive the totals of task 14.)

2. Presumption: Which items go in which list is mine to choose, from the current catalog. Lists are named after people and shops, but the catalog has one price per item, so Lidl, Kaufland and Aldi get different items, not different prices. I would propose 3 to 4 items per list, quantities 1 to 3, so every total is above 0.00:
   - Grandma's list: Whole milk 1L x2, White bread x1, Eggs (12) x1, Butter 250g x1, Apples 1kg x2 (total 16.93)
   - Mother: Green tea (20 bags) x1, Dark chocolate 100g x2, Natural yogurt 500g x2, Orange juice 1L x1 (total 11.43)
   - Lidl: Spaghetti 500g x3, Tomatoes 1kg x2, Ground coffee 250g x1, Olive oil 500ml x1 (total 22.49)
   - Kaufland: Chicken breast 500g x2, Basmati rice 1kg x1, Onions 1kg x2, Potatoes 2kg x1 (total 20.12)
   - Aldi: Cheddar cheese x1, Corn flakes 500g x1, Bananas 1kg x2 (total 12.32)
   Question: Do you accept this assignment, or do you want other items, quantities or counts per list? Should the lists differ in size on purpose (for example 3 to 5 items), or be roughly equal?

3. Presumption: Every seeded line has `checked` = false (the column default), so the lists look untouched.
   Question: Should some seeded lines be checked (so the frontend shows both states), or none?

4. Presumption: The 5 lists get descriptions in the old style, one with NULL so null-description handling stays visible (for example "Weekly shopping at Lidl"; Aldi with NULL). The old 20 lists had descriptions of the form "Weekly X purchase".
   Question: What description should each list have (or NULL)? If you want none given, should all five be NULL, or all five filled?

5. Presumption: All 5 lists are active (`active` = TRUE) and none is the favorite, so `favorite` is not set in the seed. This keeps the rule of task 10 ("no list is the favorite at startup") and the 404 of get-favorite after startup.
   Question: Confirm all active and no favorite at startup? (An inactive list in the seed would be hidden from the left column of task 15.)

6. Presumption: The old 20 lists are removed completely (not kept next to the 5), so the seed has exactly 5 lists. With 5 lists and page size 10 there is one page, so the paging UI (task 15, left column) is not visible at startup.
   Question: Confirm that the 20 old lists go away and that a single page at startup is accepted? Page size stays 10.

7. Presumption: The seed rows are written in `data.sql` by looking up the list and item by name (`INSERT ... SELECT` / subselects), not by hard-coded ids, and the apostrophe in "Grandma's list" is escaped. `data.sql` stays one file. The lines are inserted in a fixed order.
   Question: OK, or do you want ids hard-coded (they are 1..5 and 1..20 on a fresh H2, but it is fragile)?

8. Presumption: Paging and sort tests stay meaningful by creating lists inside the test (the tests are rolled back), on top of the 5 seed lists. For example 7 extra lists give 12 active lists, 2 pages (10 + 2), and the assertions name both seed and new lists. The test class also keeps one test of the plain startup state: 5 lists, 1 page, sorted as Aldi, Grandma's list, Kaufland, Lidl, Mother (case-insensitive sort).
   Question: Is that how the paging tests should work (seed + created lists), or should the tests mark the seed lists inactive / delete them and build all data themselves, so they do not depend on the seed at all? How many lists should a paging test create?

9. Presumption: Tests that only needed "a seed list with no items" (`seedListWithNoItemsIsReturned`, `itemCount` 0 for "Apples" in the sort/item-count test) cannot use a seed list any more, since all 5 have items. I would change them to new lists made in the test, or to a seed list WITH items (for example Aldi, asserting its 3 items and their quantities), so the seed itself is checked once.
   Question: Should one test assert the seed content (the 5 lists, their item counts and items), which then breaks when the seed changes again? Or should no test assert the seed lines, only the list names and counts?

10. Presumption: Test cases that currently assert no total / no price on the list responses (`GetShoppingListIntegrationTest.responseHasNoTotalNoListPriceAndNoItemDescription`, `$.price` doesNotExist in the get-all, create tests) are not touched in this task. They will break in task 14 (total price on all list responses), and task 14 updates them.
    Question: Confirm that task 13 leaves them alone and task 14 owns that change?

11. Presumption: Docs are not edited in this task (docs are written once at the end of the story, after task 15), although `docs/shopping-list-model.md` (Seed data section, the sequence diagram "20 lists, 20 items", and the test note "the 20 active lists and some names in data.sql") will be out of date until then.
    Question: Confirm that the doc-writer updates those parts at the end of the story?

12. Presumption: The frontend is not touched (it does not hard-code seed names). No other backend code changes (no entity, endpoint or response change) in this task; only `data.sql` and the tests.
    Question: Confirm?

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 12 presumptions: the proposed item assignment for all 5 lists (all non-empty, totals 16.93 / 11.43 / 22.49 / 20.12 / 12.32); all lines unchecked; four lists with a short description and one with NULL; the paging and sort tests create extra lists on top of the 5 and one startup-state test is added; all other items confirmed (all lists active, none favorite, old 20 lists removed, name lookups in data.sql, no/price assertions left for task 14, no docs change, only data.sql and tests change). Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed:
- backend/src/main/resources/data.sql
- backend/src/test/java/org/sandbox/modules/shoppinglistsandbox/controller/GetAllShoppingListsIntegrationTest.java
- backend/src/test/java/org/sandbox/modules/shoppinglistsandbox/controller/GetShoppingListIntegrationTest.java

What I did:
- data.sql: the 20 old lists are replaced by 5 active lists (Grandma's list, Mother, Lidl, Kaufland, Aldi). None is favorite (the column default is false, so GET /shopping-lists/favorite is still 404 at startup). The 20 item inserts are unchanged. 19 new shopping_list_item rows (all unchecked, quantities as in the spec table) look up the list id and item id by name with subselects. The apostrophe in Grandma's list is escaped as ''. Descriptions: Grandma's list "Weekly shop for Grandma", Mother "Things Mother asked for", Lidl "Pasta night and coffee", Kaufland "Sunday dinner", Aldi NULL.
- Catalog names in the rows were matched exactly against the item inserts. I recomputed the totals from the catalog prices: 16.93, 11.43, 22.49, 20.12, 12.32. All match the spec table.
- GetAllShoppingListsIntegrationTest: paging tests add 7 extra lists in the test ("Extra 1".."Extra 7", 12 lists, 2 pages) and expect Aldi first, then Extra 1-7, Grandma's list, Kaufland on page 0 and Lidl, Mother on page 1. The sort test uses "aldi", "ALDI", "aaa first" and 4 "zzz" lists (12 lists, 2 pages, with the equal-name check against seed "Aldi" and the order across the page border). The inactive, item-count and field tests use the new seed (Aldi, Grandma's list). New test startupStateIsFiveSeedListsOnOnePageSortedByName: 5 lists, 1 page, names Aldi, Grandma's list, Kaufland, Lidl, Mother, item counts 3, 5, 4, 4, 4. The bad-page and no-active-lists tests are untouched.
- GetShoppingListIntegrationTest: seedListWithNoItemsIsReturned became listWithNoItemsIsReturned and creates its own list "Milk". The "no total / no price" assertions are left as they are.

./mvnw verify (output redirected to a file, exit code 0): BUILD SUCCESS, 48 tests, 0 failures, 0 errors, 0 skipped (AddItemToList 16, CreateShoppingList 7, GetAllShoppingLists 11, GetShoppingList 13, ApplicationTests 1).

Notes:
- listWithNoItemsIsReturned now overlaps with emptyListGivesOkWithNoItems. I did it that way because the spec says tests that used a seed list with no items create their own list.
- No test checks the seed list totals (the API has no total yet). I checked them by hand.
- I changed no other backend code, no frontend and no docs.

## 5. Agent C review (round 1)
Status: done

Implemented:
- data.sql: 5 lists (Grandma''s list with escaped apostrophe, Mother, Lidl, Kaufland, Aldi), all active, none favorite (favorite column defaults to false via @ColumnDefault, so GET /shopping-lists/favorite stays 404 at startup by code reading; app not started). Four descriptions, Aldi NULL.
- The 20 item inserts are byte-identical in git diff (only the list block and the new shopping_list_item block changed).
- 19 shopping_list_item rows, all unchecked, list and item looked up by name with subselects, no hard-coded ids. Quantities match the refined table. Names match the catalog exactly.
- Totals recomputed from catalog prices: Grandma 16.93, Mother 11.43, Lidl 22.49, Kaufland 20.12, Aldi 12.32. All match refined.
- GetAllShoppingListsIntegrationTest: paging, page border, page-past-end, sort (case-insensitive then id, across pages), inactive filter, item count and field tests kept and moved to seed + 7 extra lists (12 lists, 2 pages) or the 5-list seed. Bad-page and no-active tests untouched. New startupStateIsFiveSeedListsOnOnePageSortedByName checks 5 lists, 1 page, order Aldi, Grandma's list, Kaufland, Lidl, Mother, item counts 3,5,4,4,4 (correct against data.sql).
- GetShoppingListIntegrationTest: seedListWithNoItemsIsReturned became listWithNoItemsIsReturned and creates its own list.
- No assertion weakened, no case deleted without replacement. The $.price doesNotExist and no-total assertions are untouched.
- ./mvnw verify in backend/ (output redirected to a file): exit code 0, BUILD SUCCESS, 48 tests, 0 failures, 0 errors, 0 skipped (AddItem 16, Create 7, GetAll 11, GetOne 13, Application 1).
- Task 13 changed only data.sql and the two test files. Earlier-story changes (controller, entity, responses, docs, frontend/) have modification times before task 13 (data.sql 17:34); no sign task 13 touched them.
Not implemented:
- none
Not covered:
- No test asserts the seed totals (API has no total yet) or the seed lines' quantities, checked flags or item names. Task 14 can cover totals.
- No test covers GET /shopping-lists/favorite 404 at startup. I did not start the app, so this was checked by code reading only.
Edge cases:
- listWithNoItemsIsReturned now overlaps emptyListGivesOkWithNoItems (implementer noted this). Harmless duplicate.
- Sort test now has no seed-name tie other than "Aldi" (seed Aldi vs aldi/ALDI). The tie-by-id check still works because the seed row has the lowest id.
- docs/shopping-list-model.md still says "20 shopping lists" (line 80). This is out of scope for task 13 (doc-writer updates it at the end of the story).
- The seed relies on the item insert running before shopping_list_item and on unique list and item names. Subselects would fail the NOT NULL constraint at startup if a name were mistyped. Verify passing shows none are.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human asked to mark gate-2 done. The reviewer report (step 5, round 1) found nothing missing and no weakened or dropped test: ./mvnw verify exit 0, 48 tests pass (the reviewer ran it); data.sql totals match refined. Left as they are: the new listWithNoItemsIsReturned test overlaps emptyListGivesOkWithNoItems (harmless); no test checks the seed totals (task 14 can cover them); the get-favorite 404 at startup was checked by reading the code only, the app was not started; docs/shopping-list-model.md still says 20 shopping lists (the doc-writer updates it at the end of the story). The orchestrator did not re-run the build.
