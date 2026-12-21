## 2. Agent A clarity check (round 1)
Status: done

1. Presumption: The story says only "an item" and does not define it. The code has no item concept (ShoppingList has only name, description, price). I would assume an item is a new entity `ShoppingListItem` in its own table.
   Question: What is an item, and which fields does it have (for example name, quantity, unit, price, description, checked/bought flag)? Which fields are required and which are optional? What type and limits does each field have?

2. Presumption: A ShoppingList already has a `price`. I would assume it stays a free-standing value and is not computed from the items.
   Question: Does adding an item change the list's `price` (for example, sum of items) or leave it untouched? If items have a price, how does it relate to the list price?

3. Presumption: An item belongs to exactly one list (many-to-one), and items are deleted with their list (but there is no delete-list endpoint today).
   Question: Is the relation one list to many items, with each item owned by one list? Should the ShoppingList entity get a `@OneToMany` side, or should the item only hold a `shoppingListId`/`@ManyToOne` reference? (Task 05 returns a list with its items, so the answer shapes that task too.)

4. Presumption: The endpoint is `POST /shopping-lists/{listId}/items`, which follows the existing `POST /shopping-lists` and its `Location: /shopping-lists/{id}` header. The existing get-all path (`/shopping-list-all`) breaks the REST pattern, so the path is not obvious.
   Question: What is the exact HTTP method and path of the endpoint? Is the list id a path variable or part of the request body?

5. Presumption: The request is a JSON body (a new record such as `CreateItemRequest`) validated with Bean Validation like `CreateShoppingListRequest`, and a client-sent `id` or unknown field is ignored.
   Question: What are the validation rules for each request field (blank name, max length, number ranges, rounding of decimals)? Can the same item name be added twice to one list (duplicates, or merge by increasing quantity)?

6. Presumption: If the list id does not exist, the endpoint returns `404`. Today there is no custom error handler and no not-found handling, so I would add a minimal one (for example `ResponseStatusException`) and keep Spring's default error body.
   Question: What should happen for an unknown list id: `404`? Is a custom error body wanted or is Spring's default fine? What about a list id that is not a number (default `400`)?

7. Presumption: On success the endpoint returns `201 Created`, a response record with the saved item (id and fields), and a `Location` header, in the same style as the create-list endpoint.
   Question: What status code and body does a successful call return: only the new item, or the whole updated list with all items? What should the `Location` header be, given that there is no get-one-item endpoint?

8. Presumption: Items are stored in the in-memory H2 database with `ddl-auto=create-drop`, and nothing is added to `data.sql`.
   Question: Should `data.sql` get seed items for the existing 20 lists, or should the lists start with no items? Is there any limit on the number of items per list?

9. Presumption: `GET /shopping-list-all` and `ShoppingListResponse` are not changed, so lists do not show items there (task 05 covers the single list with items).
   Question: Should the get-all response change in any way (for example an `itemCount`)? Or does it stay as it is and items appear only in task 05?

10. Presumption: The new code follows the current layers (controller, service, repository, model, entity). The item logic can go into the existing `ShoppingListController` and `ShoppingListService`, or into new item classes.
    Question: Do you want new item classes (`ItemController`, `ItemService`, `ItemRepository`) or should the existing list classes be extended?

11. Presumption: Tests are not mentioned in the story. The only existing test is the context-load test.
    Question: Are tests for the new endpoint required, and at which level (controller/MockMvc, service, or both)? The docs (`docs/shopping-list-model.md`, `docs/changelog.md`) will be updated for the new endpoint and entity.

## 3. Gate 1: your answers (round 1)
Status: approved

Human's answers (round 1), refined with the brainstorming skill:
- Model: items are shared: an Item (name, price, description) exists once. A shopping list contains multiple items through a link that holds the quantity (whole number, default 1, the user selects how many) and the checked flag (item added to the basket or not). In a list the item shows only name, price and quantity (plus checked). Quantity and checked are not on the item itself.
- List: keeps name and description, gets an active/inactive flag (default active; an inactive list is deactivated so it no longer shows in the UI); the list's own price is removed from the backend and the frontend calculates it (sum of price times quantity). The API drops the price from the list response and keeps itemCount.
- Items come from data.sql (seeded catalog), no create-item endpoint in this task.
- Adding an item already on the list adds to its quantity.
- GET /shopping-list-all returns only active lists (option A).
- The list changes (no price, active flag) are part of this task.
- Accepted as proposed, with no corrections: POST /shopping-lists/{listId}/items with itemId and optional quantity (default 1); 201 with the line (itemId, name, price, quantity, checked) and a relative Location; 404 for an unknown list or item and 400 for bad input, with Spring's default body; POST /shopping-lists takes only name and description; itemCount is the number of different items; adding to an inactive list is allowed; no limit on items or quantity beyond int; seed data: lists lose their price, 20 catalog items added, no list starts with items; the endpoint goes in the existing list controller and service, Item and the link get their own repositories; no tests now (integration tests later, the human says when); the doc-writer updates the docs.
- The human reviewed the entity and table diagram ("looks good") and confirmed the refined spec is right ("right").

## 4. Agent B implement (round 1)
Status: done

## Files changed
Base: src/main/java/org/sandbox/modules/shoppinglistsandbox/
- entity/ShoppingList.java: removed price, added `active` (boolean, not null, default true).
- entity/Item.java (new): id, name, price DECIMAL(10,2), description nullable.
- entity/ShoppingListItem.java (new): list, item, quantity (default 1), checked (default false), unique constraint (shopping_list_id, item_id).
- repository/ItemRepository.java (new).
- repository/ShoppingListItemRepository.java (new): findByShoppingListIdAndItemId, countByShoppingListId.
- repository/ShoppingListRepository.java: added findByActiveTrue(Pageable).
- model/CreateShoppingListRequest.java: price and its validation removed.
- model/ShoppingListResponse.java: id, name, description, active, itemCount (no price).
- model/AddItemRequest.java (new): `@NotNull Long itemId`, `@Min(1) Integer quantity` (null means 1).
- model/ShoppingListItemResponse.java (new): itemId, name, price, quantity, checked.
- service/ShoppingListService.java: create (active true, no rounding), getAll uses findByActiveTrue, new addItem (@Transactional), toResponse fills itemCount.
- controller/ShoppingListController.java: POST /shopping-lists/{listId}/items, 201 with relative Location; no logic in it.
- src/main/resources/data.sql: lists lose price and get active TRUE; 20 catalog items added (some NULL description); no list has items.

## What I did
Add item: 404 (ResponseStatusException) for unknown list or item. If a link row exists, the quantity is added to it. Otherwise a new row is created with checked false. The response shows the quantity after the add. Unknown JSON fields are ignored (Spring default). Inactive lists accept items.

## What I checked
- `./mvnw test`: Tests run: 1, Failures: 0, Errors: 0, Skipped: 0, BUILD SUCCESS.
- Started the app and used curl: add item gives 201 and a Location header. Adding the same item with quantity 4 gives quantity 5. An unknown field is ignored. An unknown list and an unknown item both give 404. `abc` as listId, `{}` and quantity 0 all give 400, each with the default error body. Create list without price gives 201 with active true and itemCount 0. Sending a price is ignored. get-all shows itemCount 2 for list 1. App stopped afterwards.

## Not checked
- The "only active lists" filter in get-all was not checked live. No endpoint and no seed row makes a list inactive, and the repository query is `findByActiveTrue`.

## Unsure
- Quantity overflow: I used `Math.addExact`. If the sum goes past the int range, the result is a 500 (ArithmeticException). The spec only says "no maximum beyond the int range" and does not say what happens past it. Should it be a 400?
- Two parallel adds of the same new item: the unique constraint stops a duplicate row, and the loser gets a 500. The spec does not cover this and I did not handle it.
- itemCount is one count query per list (up to 10 per get-all page). Fine at this size.
- data.sql sets `active` TRUE explicitly. The DB column has no default of its own. The default only exists in the entity.
- The `item` and `shopping_list_item` table names come from Spring's default naming. The spec only names the `item` table.

## 5. Agent C review (round 1)
Status: done

Implemented:
- Tables: `item` (id, name VARCHAR(255) not null, price DECIMAL(10,2) not null, description nullable), `shopping_list_item` (list FK, item FK, quantity int not null default 1, checked boolean not null default false, unique (shopping_list_id, item_id)), `shopping_list` with `active` boolean not null default true. No quantity or checked on Item.
- Price removed from the ShoppingList entity, the create request, the response and data.sql. ShoppingListResponse is (id, name, description, active, itemCount); itemCount is the count of link rows.
- POST /shopping-lists takes only name and description (validation unchanged). Create sets active true, so itemCount is 0. A client-sent price is ignored.
- POST /shopping-lists/{listId}/items: AddItemRequest is `@NotNull Long itemId` plus `@Min(1) Integer quantity` (null means 1), with `@Valid` in the controller. If the item is already on the list, the quantity is added to the existing row, and there is no new row. Otherwise a row is created with checked false.
- The response is 201 with ShoppingListItemResponse (itemId, name, price, quantity after the add, checked) and the relative Location `/shopping-lists/{listId}/items/{itemId}`. Price is loaded from the DECIMAL(10,2) column, so it has 2 decimals.
- Unknown list or item gives 404 (ResponseStatusException, default body). A non-numeric listId, a missing itemId and quantity 0 or less give 400. Unknown JSON fields are ignored. Inactive lists accept items (no active check).
- GET /shopping-list-all uses `findByActiveTrue(Pageable)`, so totals count only active lists. Page size 10 and the sort (name ignoring case, then id) are unchanged.
- The controller only delegates and builds the Location header. Logic is in ShoppingListService, in the existing classes. Item and ShoppingListItem have their own repositories.
- data.sql: 20 lists with no price and active TRUE, 20 catalog items (prices with 2 decimals above 0, 8 with NULL description), no list items. Neither application.properties nor pom.xml is modified (git status).

Not implemented:
- none against the spec.

Not covered:
- The active filter in get-all has not been run live. Nothing can make a list inactive, and the seed has no inactive list. The code path (`findByActiveTrue`) is correct on reading.
- No tests, as the spec says.
- The "quantity at least 1" rule is enforced only by the API (`@Min(1)`), and not by a DB check constraint. The spec lists it as a column property, so a CHECK could be added, but the entity-level default and the validation meet the behavior.
- The defaults (quantity 1, checked false, active true) exist only in the Java entity, with no DB column default. data.sql therefore sets `active` explicitly. This works for all current paths.

Edge cases:
- Quantity overflow: `Math.addExact` throws ArithmeticException, so the response is 500. The spec says "no maximum beyond the int range" and does not define the result past it. It is not a spec conflict, but a 400 or a 409 would be cleaner. Decision for the human.
- Parallel add of the same new item: the unique constraint stops a duplicate row, and the loser gets 500. The spec does not cover it, so there is no conflict. The unique constraint protects the data. Two parallel adds to an existing row could lose an update, because there is no locking. This is unspecified and acceptable in a sandbox.
- One count query per list (up to 10 per get-all page): no spec conflict, and fine at this size. A grouped query can come later.
- Table names `item` and `shopping_list_item` come from default naming. The spec names only `item`, so there is no conflict.
- A malformed JSON body or a missing body gives 400. A non-numeric `itemId` in the body gives 400. A negative listId gives 404.
- `quantity: null` in the body is treated as 1, which matches "optional".
- Controller builds the Location URI. This is HTTP wiring, not business logic, and the existing create endpoint does the same.

## 6. Gate 2: your decision (round 1)
Status: approved

Human's decision (round 1): "correct, continue". The human accepted the implementation as it is. Left as they are, not requested: the quantity overflow (Math.addExact past the int range gives a 500), the parallel-add 500, and the defaults living only in the entity. The active filter in get-all was never run live.

## 7. doc-writer drafts docs (round 1)
Status: done

docs/shopping-list-model.md (rewritten; old price, rounding and all-lists text removed)
  - Intro: now three endpoints (create, get-all of active lists, add item); no create-item endpoint.
  - Entities (new, with Mermaid ER diagram): tables shopping_list, item, shopping_list_item with columns, relation and the unique (list, item) constraint. List has no price and has `active`; the UI calculates the total from price times quantity. Defaults live only in the entity; quantity >= 1 is enforced by validation only.
  - Database and configuration: schema is created from the three entities.
  - Seed data: 20 lists (active TRUE, 5 NULL descriptions) and 20 items (8 NULL descriptions); no list has items.
  - Startup flow: diagram creates three tables and loads 20 lists and 20 items.
  - Responses (new): ShoppingListResponse (id, name, description, active, itemCount).
  - Create endpoint: body is name and description only; price rules and rounding removed; new list is active with itemCount 0; sent price is ignored.
  - Add-item endpoint (new): AddItemRequest, add-to-quantity behaviour, 201 with ShoppingListItemResponse and relative Location, 404 and 400 cases, inactive lists accepted, unhandled int overflow and parallel adds, flow diagram.
  - Get-all endpoint: returns only active lists; totals count active lists only; stated from the code, not a live result.
  - Layers: merged into one section with the three repositories and the service role.

docs/changelog.md
  - New entry on top: 2026-12-16: 04-add-item-to-list (functionality and business flow; docs updated: docs/shopping-list-model.md; task: development/tasks/04-add-item-to-list).

## 8. bloat-checker (round 1)
Status: done

1. docs/shopping-list-model.md, intro paragraph and "item" section
   Kind: redundant summary
   Cut: "or create an item" in the intro and "No endpoint creates items: the catalog comes from data.sql" in the item section say the same thing. Keep the item-section sentence. Shorten the intro to the three endpoints and drop the "There is no endpoint to ..." list, which is a negative list that does not describe behaviour.

2. docs/shopping-list-model.md, Entities, paragraph under the ER diagram
   Kind: redundant summary
   Cut: "A list has at most one row per item." is stated again in the `shopping_list_item` section (unique constraint) and in the diagram. "Items exist once ... carries the quantity and the checked flag" repeats the table rows and the line "An item has no quantity and no checked flag". Cut the paragraph, or keep one sentence and cut the item-section sentence.

3. docs/shopping-list-model.md, Entities, "The entity default is ..." in the `active`, `quantity` and `checked` rows
   Kind: redundant summary
   Cut: the last paragraph of the `shopping_list_item` section already says "The defaults live in the entity, not in the database columns." Drop that sentence or drop the three "entity default" notes. Keep one place (the paragraph is the shorter edit if the defaults stay in the rows).

4. docs/shopping-list-model.md, `shopping_list` section, "An inactive list is hidden from GET /shopping-list-all."
   Kind: redundant summary
   Cut: the Get-all section says the same ("Inactive lists are left out of the page and of the totals"). Keep the Get-all one, leave "No endpoint changes `active`." here.

5. docs/shopping-list-model.md, Get-all endpoint, "Inactive lists are left out of the page and of the totals."
   Kind: redundant summary
   Cut: the first sentence already says it returns active lists, the `totalElements` row says "The number of active lists" and the empty-page row says "real totals". Cut this sentence.

6. docs/shopping-list-model.md, ER diagram
   Kind: diagram clutter
   Cut: the attribute blocks of all three tables repeat every column that the field tables below list (names, types, PK/FK). Cut the attributes to the keys (id PK, the two FKs), or remove the attribute blocks and keep only the two relations. The relations are the only thing the tables do not show.

7. docs/shopping-list-model.md, Startup flow diagram
   Kind: diagram clutter
   Cut: the "open jdbc:h2:mem:shoppinglist" step repeats the `spring.datasource.url` row, and "drop the tables (at shutdown)" repeats the `create-drop` row and is not a startup step. Cut both. Keep "create tables" and "run data.sql". The sentence under the diagram ("@SpringBootApplication ... finds the entities") explains framework behaviour a developer knows; cut it.

8. docs/shopping-list-model.md, Add-item flow diagram
   Kind: diagram clutter
   Cut: "List exists?" and "Item exists?" both go to the same 404, and the text treats them as one case ("Unknown list or unknown item"). Merge into one node "List and item exist?". The diagram also repeats the two bullets (new row or add to quantity) and the results table. If a diagram stays, keep only this merged decision plus the two outcomes. Otherwise cut it and keep the bullets.

9. docs/shopping-list-model.md, Layers diagram and bullets
   Kind: diagram clutter / redundant summary
   Cut: the three repository -> DB edges (R1, R2, R3 each to DB) carry the same fact. Use one "repositories" node or drop the DB node. The node labels for the controller and service ("@Valid request, builds 201 + Location", "logic, maps to responses") repeat the bullets below. Shorten the labels to the class names. In the bullets, "ItemRepository: the inherited methods" is filler, cut it. The controller bullet's "`page` is `@Min(0)`" repeats the Get-all 400 row.

10. docs/shopping-list-model.md, Create endpoint, "There is no custom error format or global error handler."
    Kind: filler
    Cut: every result table already says "Spring's default error body". Cut the sentence. Also "(the target does not exist yet)" is repeated in the create and add-item Location rows. Say it once.

11. docs/shopping-list-model.md, `ShoppingListResponse` and `ShoppingListItemResponse` tables
    Kind: filler
    Cut: rows such as "`id` | The list id.", "`name` | The list name.", "`itemId` | The item id.", "`name` | The item name." only restate the field name. Keep only rows that add meaning (`description` null, `active`, `itemCount`, `price` 2 decimals, `quantity` after the add, `checked`), or reduce each table to one sentence listing the fields.

12. docs/shopping-list-model.md, Add-item endpoint, "Unknown fields are ignored."
    Kind: redundant summary
    Cut: the same is stated in the Create endpoint. Say it once for both endpoints, for example near the Create text, or drop it, since it is Spring's default.

docs/changelog.md: none. The new entry is short and does not repeat the doc.

## 8. claim-checker (round 1)
Status: done

1. docs/shopping-list-model.md, Add-item endpoint
   Problem: missing
   Detail: refined says "No limit on the number of items per list, and no maximum quantity beyond the `int` range." The doc covers the int overflow, but nowhere says that the number of items per list is unlimited or that quantity has no maximum below the int range. I looked in the Add-item endpoint and Entities sections and found nothing. The code has no limit (ShoppingListService.addItem, ShoppingListItem), so the sentence is supported and can be added. Low severity.

Checked and supported, with no finding:
- Tables, columns, types, nullability, defaults and the unique constraint (shopping_list_id, item_id) match Item.java, ShoppingListItem.java and ShoppingList.java. The ER diagram matches them.
- The doc's claims about defaults match the code. The defaults (quantity 1, checked false, active true) exist only in the entity. @Min(1) is on the request record only, with no DB check.
- Endpoint paths, the 201 and relative Location header (/shopping-lists/{listId}/items/{itemId}), and the response fields (ShoppingListItemResponse and ShoppingListResponse) match the controller and the model records.
- 404 for unknown list or item comes from ResponseStatusException in the service. 400 for missing itemId and quantity below 1 comes from @NotNull and @Min(1). Add-to-quantity, the null quantity default to 1 and the missing active check match the service.
- get-all uses findByActiveTrue, with page size 10 and the same sort. totalElements and totalPages come from the active page.
- Seed counts are correct: 20 lists, all active TRUE, 5 NULL descriptions (Cheese, Rice, Tea, Potatoes, Chocolate). 20 items, 8 NULL descriptions, prices from 1.20 to 6.95, and "Whole milk 1L" at 1.29. No list items are seeded.
- The configuration table matches application.properties. The pom.xml dependency list matches pom.xml.
- Layers and repository methods match the code. The Math.addExact overflow, the unhandled ArithmeticException, the parallel-add statement (unique constraint, no locking) and the transactional addItem match the code.
- No text about a list price, price rounding or the old create body remains in docs/shopping-list-model.md. The only price mentions are Item.price. The old changelog entries for tasks 01 and 02 mention price as history, which is correct.
- The changelog entry for task 04 is accurate and complete for the task. It matches the refined scope.

Unverified (not a finding):
- The Create endpoint table says "Wrong content type: 415". The code has no handler for it, so this rests on Spring's default behaviour. It dates from task 02 and the task did not change it.
- The doc says the GET /shopping-list-all active filter was never run live. The doc states it from the code, which is accurate.

## 9. Gate 3: your review (round 1)
Status: change requested

Human's decision (round 1): "apply all bloat findings". Apply all 12 findings of the bloat-checker round 1 section (in this file) to docs/shopping-list-model.md. The claim-checker's finding (the missing "no limit on items per list, no maximum quantity beyond the int range" sentence) and the unverified 415 row were not part of this request and stay as they are.

## 7. doc-writer drafts docs (round 2)
Status: done

docs/shopping-list-model.md (all 12 bloat findings applied; docs/changelog.md not touched)
  - Intro: dropped the "There is no endpoint to ..." sentence; three endpoints only (finding 1; the item-section sentence "No endpoint creates items" stays).
  - Entities, ER diagram: attribute blocks cut to the keys (id PK, the two FKs); the two relations stay (finding 6).
  - Entities, paragraph under the diagram: removed (finding 2).
  - `shopping_list` section: removed "An inactive list is hidden from GET /shopping-list-all"; "No endpoint changes `active`." stays (finding 4).
  - `shopping_list_item` section: removed "The defaults live in the entity, not in the database columns."; the three "entity default" notes in the rows stay (finding 3).
  - Startup flow: removed the "open jdbc:h2:mem" and "drop the tables" steps and the @SpringBootApplication sentence; "create tables" and "run data.sql" stay (finding 7).
  - Responses: ShoppingListResponse reduced to a lead sentence listing the fields plus rows for description, active, itemCount (finding 11).
  - Create endpoint: removed "There is no custom error format or global error handler."; the "(the target does not exist yet)" note stays only in the create Location row; the unknown-fields sentence now covers both body endpoints and is said once here (findings 10, 12).
  - Add-item endpoint: removed "Unknown fields are ignored." and the second "(the target does not exist yet)"; ShoppingListItemResponse reduced to a lead sentence plus rows for price, quantity, checked (findings 10, 11, 12).
  - Add-item flow diagram: the two 404 nodes merged into one "List and item exist?" node; the rest of the diagram kept (finding 8).
  - Get-all endpoint: removed "Inactive lists are left out of the page and of the totals." (finding 5).
  - Layers: diagram reduced to ShoppingListController -> ShoppingListService -> Repositories -> H2 with class-name labels; removed the ItemRepository bullet and the "`page` is `@Min(0)`" remark (finding 9).

Not changed, as the human asked: docs/changelog.md, the Create endpoint 415 row, and the claim-checker's missing sentence (no limit on items per list). I re-read the file after editing: sections are separated by blank lines, tables are intact, and no line got joined to another.

## 9. Gate 3: your review (round 2)
Status: approved

Human's decision (round 2): "correct, write gate-3". The human accepted the revised docs (all 12 bloat findings applied to docs/shopping-list-model.md). Known and accepted as they are: the claim-checker's finding (the doc does not say there is no limit on items per list and no maximum quantity beyond the int range), the unverified "415 for a wrong content type" row (from task 02), and the task 03 changelog entry where "Docs updated:" is joined to the end of the previous line.
