# 02-BE-list-total-price (refined)

Scope: Backend: the list responses carry the total price of the list (sum of item price x quantity).

## Decisions (gate 1, round 1)

**Field and meaning**
- A new field `totalPrice` (a `BigDecimal`, serialized as a JSON number) is added to `ShoppingListResponse` and `ShoppingListDetailResponse`. So all five list responses carry it: get-all, create, mark-favorite, get-one and get-favorite. (The implementer picks the position in each record, consistent with the existing field order.)
- It is the sum of `price x quantity` over all lines of the list. Checked lines count too.
- A list with no items has `totalPrice` `0.00` (never null). Totals have 2 decimals (the item price has scale 2 and quantities are integers); the frontend does the formatting.
- Inactive lists (returned by get-one and get-favorite) get a total in the same way.
- The total is computed on read. No new column, no schema change, no `data.sql` change (the seed stays untouched).
- `BigDecimal` arithmetic only, and no new limit on quantity or total size.

**Unchanged**
- The add-item response stays a single line with no list total and no `lineTotal`. `GET /items` is unchanged. There is no page-level grand total. Paths, status codes, paging, sort and the meaning of `itemCount` stay as they are.

**Efficiency**
- For get-all, the totals of the lists on the page come from one grouped query (the sum of `price x quantity` per list id for the lists on the page), not one query per list. (The existing `itemCount` query per list is not part of this task.) Detail and favorite sum from the lines they already load, or use the same query for a single list: the implementer's call.

**Tests (the human-approved exception from task 01: the implementer updates and adds tests, and runs `./mvnw verify` until it is green)**
- Update the old assertion that there is no total: `GetShoppingListIntegrationTest.responseHasNoTotalNoListPriceAndNoItemDescription` (renamed, with a `totalPrice` assertion; the "no list price" and "no item description" parts stay as they are if still true).
- Update the startup-state test from task 01 with the totals in sorted order: Aldi 12.32, Grandma's list 16.93, Kaufland 20.12, Lidl 22.49, Mother 11.43.
- Add tests for: the seed totals, an empty list (0.00), a quantity above 1, checked lines counting, the total after add-item, and the total on mark-favorite and get-favorite. The `$.price` doesNotExist assertions elsewhere (get-all line, create) stay valid.

**Out of scope**
- The frontend: `types.ts`, `money.ts` and the sum in `ShoppingListDetail.tsx` stay until task 03. Docs: the doc-writer updates them at the end of the story, including the lines in `docs/shopping-list-model.md` that say the UI calculates the total, which this task reverses. Any change to the seed data.
