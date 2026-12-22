# 01-BE-seed-five-lists (refined)

Scope: Backend: the seed data becomes 5 lists with other names, each with a few items, and the existing backend tests are updated to match.

## Decisions (gate 1, round 1)

**Seed data (`backend/src/main/resources/data.sql`)**
- The 20 old lists are removed. The seed has 5 lists: Grandma's list, Mother, Lidl, Kaufland, Aldi. All are active, and none is the favorite at startup (so `GET /shopping-lists/favorite` still returns 404 after startup).
- The item catalog stays at 20 items with the same names and prices (no change to the `item` inserts).
- New `shopping_list_item` rows put a few catalog items into each list, as below. Every line is unchecked. The catalog has one price per item, so the shops do not have different prices. Lines are looked up by list name and item name (no hard-coded ids), and the apostrophe in `Grandma's list` is escaped in SQL.

| List | Items (quantity) | Total |
|---|---|---|
| Grandma's list | whole milk x2, white bread, eggs, butter, apples x2 | 16.93 |
| Mother | green tea, dark chocolate x2, natural yogurt x2, orange juice | 11.43 |
| Lidl | spaghetti x3, tomatoes x2, ground coffee, olive oil | 22.49 |
| Kaufland | chicken breast x2, basmati rice, onions x2, potatoes | 20.12 |
| Aldi | cheddar cheese, corn flakes, bananas x2 | 12.32 |

  (Item names as in the catalog in `data.sql`; the implementer matches them exactly and checks the totals.)
- Descriptions: four lists get a short description (the implementer picks the wording, for example "Weekly shop for Grandma"); one list has a NULL description, so the "no description" case stays visible.
- At startup there is one page of lists (5 lists, page size 10).

**Tests (a deliberate exception to "the implementer writes no tests")**
- The existing backend tests that assumed the old seed are updated so `./mvnw verify` stays green: all of `GetAllShoppingListsIntegrationTest` except the bad-page test and the no-active-lists test (they assumed 20 lists, 2 pages, the old names, "Apples" and its description and item count), the 23-list sort test, and `GetShoppingListIntegrationTest.seedListWithNoItemsIsReturned` (it used the seed list "Milk" with no items).
- The paging and sort tests create extra lists inside the test on top of the 5 seed lists (for example 7, giving 12 and so 2 pages), rolled back afterwards as the tests are today. Tests that used "a seed list with no items" create their own list.
- One new test asserts the startup state: 5 lists, 1 page, sorted Aldi, Grandma's list, Kaufland, Lidl, Mother, with their item counts.
- The "no total / no price" assertions (for example `responseHasNoTotalNoListPriceAndNoItemDescription` and the `$.price` doesNotExist checks) are left as they are: task 02 updates them.
- Tests that look up catalog items by name keep working because the catalog does not change.

**Out of scope**
- Docs (the doc-writer updates the seed section, the "20 lists, 20 items" diagram and the test note in `docs/shopping-list-model.md` at the end of the story), the frontend, and any backend code other than `data.sql` and the tests.
