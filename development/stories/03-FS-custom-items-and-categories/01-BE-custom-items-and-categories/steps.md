## 2. Agent A clarity check (round 1)
Status: done

1. Presumption: The story does not say whether categories are a fixed set or can be added by users. I would assume a fixed set defined in the backend code (an enum stored on the item), with no category table and no endpoint to create, rename or delete categories.
   Question: Is a fixed set enough, or must users be able to add their own categories?
2. Presumption: The category names are undecided (dairy, bakery and fruit were only examples). I would assume Dairy & eggs, Bakery, Fruit & vegetables, Meat, Pantry, Drinks and Other.
   Question: Which categories should exist, with what exact names?
3. Presumption: No sample item in data.sql has a category. I would assume: Dairy & eggs = Whole milk 1L, Eggs (12), Cheddar cheese, Butter 250g, Natural yogurt 500g; Bakery = White bread; Fruit & vegetables = Apples 1kg, Bananas 1kg, Tomatoes 1kg, Onions 1kg, Potatoes 2kg; Meat = Chicken breast 500g; Pantry = Basmati rice 1kg, Spaghetti 500g, Corn flakes 500g, Olive oil 500ml, Dark chocolate 100g; Drinks = Ground coffee 250g, Green tea (20 bags), Orange juice 1L.
   Question: Do you accept this assignment, or what should change (it depends on the answer to 2)?
4. Presumption: The story does not say whether a new item must have a category. I would assume it is required (a missing or unknown category gives 400), so every item always has one.
   Question: Is the category required? If it is optional, what does an item without one get (Other, or no category)?
5. Presumption: The story names only name and price for a new item, while existing items also have a description. I would assume an optional description of at most 255 characters.
   Question: Does a new item have a description?
6. Presumption: The story does not say what happens when a new item has the same name as an existing one. I would assume the request is rejected with 409, comparing names trimmed and ignoring case, whatever the price or category, with a check in the service only (two simultaneous requests could still both get through).
   Question: Should a duplicate name be rejected, allowed (as for shopping lists), or return the existing item? If names are compared, is "ignoring case and surrounding spaces" the right rule?
7. Presumption: The story gives no validation rules for name and price. I would assume: name required, not blank, at most 255 characters, trimmed by the backend before saving; price required, greater than 0, at most 8 integer digits and 2 decimals, with more decimals rejected (400) and not rounded.
   Question: Are these rules right? In particular, is a price of 0 allowed?
8. Presumption: The story does not give the API of the new operation. I would assume POST /items with name, price, category and description, answering 201 with the created item and a Location header /items/{id} (no GET for that address is added, as with create list). It only adds to the catalog; adding the item to a list stays a second call to the existing add-item endpoint.
   Question: Is this right, or must one call also add the new item to a list (this depends on the frontend task's "added to the open list right away" point)?
9. Presumption: "Items have a category" does not say where the API shows it. The frontend groups a list's items by category, so I would assume a category field in both the catalog item (GET /items, POST /items) and the list line (get-one, get-favorite, add-item). Both stay flat arrays sorted by name as today, and the frontend does the grouping.
   Question: Is this right, or should the backend group or sort the list lines by category?
10. Presumption: The frontend needs the category choices for its "New item" form. I would assume a GET /categories endpoint returning the display names in a fixed order, and that the same strings are used in requests and responses.
    Question: Should the backend provide the category list through an endpoint, or does the frontend hardcode it?
11. Presumption: Only adding items and giving them a category is asked. I would assume no editing or deleting of items, no changing an existing item's category and no filtering of GET /items by category.
    Question: Is all of that out of scope?
12. Presumption: Adding a field to Item changes its all-arguments constructor and adds data that existing integration tests may not set, and the implementer does not write tests. I would assume the implementer makes only the production change and any broken test is reported, not fixed.
    Question: If existing tests stop compiling or fail, who should update them, and should that happen in this task?

## 3. Gate 1: your answers (round 1)
Status: approved

Human's answers:
1. "There is a set of categories, but the user can add its own category if something doesnt exist"
2. How to add a category: "A" (a separate step)
3. Category names and sample item assignment: "ok"
4. "7. editing and deleting is permitted only for categories and items created by the user, not the default one. filtering by categiry must be possible"
5. "should be able to delete the item, but show an extra message,"are you sure you want to delete this, it exists in your list: <show the lists where the item exists, or if there are too many, more than 5, tell him that is in more than 5"
6. Deleting a category with items: "A" (move them to Other)
7. Where to filter: "A" (the item catalog)

## 4. Agent B implement (round 1)
Status: done

Implemented the spec in refined.md (backend only; frontend/ not touched).

Files created (under backend/src/main/java/org/sandbox/modules/shoppinglistsandbox/):
- entity/Category.java
- repository/CategoryRepository.java
- model/CategoryRequest.java, CategoryResponse.java, ItemRequest.java, ShoppingListNameResponse.java
- service/CatalogService.java
- controller/CatalogController.java

Files changed:
- entity/Item.java: required category, userCreated flag
- model/ItemResponse.java: category, userCreated
- model/ShoppingListItemResponse.java: category
- repository/ItemRepository.java, ShoppingListItemRepository.java
- service/ShoppingListService.java, controller/ShoppingListController.java: GET /items moved to the catalog classes; list lines carry the category
- backend/src/main/resources/data.sql: seeds the 7 categories and gives each sample item its category

What was done:
- GET/POST /categories, PUT/DELETE /categories/{id}; deleting a category moves its items to Other.
- GET /items (optional categoryId), POST /items, PUT/DELETE /items/{id}, GET /items/{id}/lists; deleting an item removes it from its lists.
- 400/403/404/409 as in the spec. Names are trimmed before validation. Price has an extra upper bound (99999999.99) because a huge exponent such as 1e2147483647 got past @Digits and returned 500.
- API shape for task 02: responses carry "category": {id, name, userCreated}; the item request is {name, price, description, categoryId}. The existing Vite /api proxy already covers /categories.

Verification: the production code builds (mvnw package -Dmaven.test.skip=true). I started the jar and called the endpoints with curl; the results matched the spec. No tests were written or run.

Existing tests expected to break (from reading them, not run):
- controller/ControllerIntegrationTestBase.newItem calls new Item(null, name, price, null). Item's all-arguments constructor now takes category and userCreated, so this no longer compiles. The whole test source set then fails to compile, so no test runs, including ShoppingListSandboxApplicationTests.
- Fix: give newItem a category (the column is NOT NULL). I saw no assertion that the new response fields would break.

Not done / unsure (choices the spec does not cover):
- GET /categories is sorted by name, like the other listings, so Other is not last.
- PUT /items/{id} replaces the whole item: leaving out description clears it.
- GET /items/{id}/lists includes inactive lists, and also answers for default items.
- A price such as 1.500 is rejected (3 decimals, even though the last ones are zeros).
- Error responses have no message text, as with the existing endpoints.
- docs/ not updated (doc-writer's step).

## 5. Agent C review (round 1)
Status: done

Implemented:
- Seven default categories in their own table, seeded; all 20 sample items have the category the spec assigns.
- GET /categories (id, name, userCreated), POST /categories, PUT and DELETE /categories/{id} for user-created ones.
- Deleting a category moves its items to Other; no item is deleted.
- POST /items returns 201 with Location /items/{id} and does not add the item to a list.
- PUT /items/{id} changes name, price, description and category of a user-created item; list totals are computed on read, so they follow the new price.
- DELETE /items/{id} removes the item from its lists, then deletes it.
- GET /items/{id}/lists returns id and name of the lists that have the item.
- GET /items returns category and userCreated; ?categoryId filters, an unknown id gives an empty array.
- List lines carry the category; lists stay flat and sorted by name.
- Default categories and items give 403 on edit and delete; an unknown path id gives 404.
- Missing or unknown categoryId gives 400; description is optional, at most 255 characters.
- Item and category names are required, trimmed before validation, at most 255 characters.
- Price must be greater than 0, at most 8 integer digits and 2 decimals, never rounded.
- Duplicate item or category names (ignoring case) give 409 on create and edit, checked in the service only.
Not implemented:
- none
Not covered:
- No tests for the new endpoints or rules (out of scope per the spec).
- ControllerIntegrationTestBase.newItem no longer compiles (Item constructor changed), so no existing test can run until it is updated and given a category.
- Behaviour was not run in this review; the build and curl checks are the implementer's own.
Edge cases:
- PUT on a default or unknown id with an invalid body gives 400, not 403 or 404, because body validation runs first.
- A request with both a duplicate name and an unknown categoryId gives 409, not 400.
- A name made only of non-breaking spaces (U+00A0) passes "not blank", and a trailing one gets past the duplicate check (from reading the code).
- PUT /items/{id} replaces the whole item: an omitted description is cleared.
- Description is not trimmed; an empty or blank string is stored as sent.
- A price such as 1.500 is rejected as having 3 decimals.
- GET /items?categoryId= (empty value) returns all items.
- GET /items/{id}/lists includes inactive lists, which the list overview hides, so the task 02 delete warning can name a list the user cannot see there; it also answers for default items.
- GET /categories is sorted by name, so Other is not last.
- Deleting a category or item while another request is using it can end in 500 from the foreign key (from reading the code).

## 6. Gate 2: your decision (round 1)
Status: change requested

Human's words: "fix tests
-price 1.500 should be truncated
-do we use comma for large numbers, like 9,000,000?"

To do in round 2:
- Fix the existing tests that no longer compile (ControllerIntegrationTestBase.newItem). No new tests.
- Price: cut off decimals beyond 2 instead of rejecting them (see refined.md).
- The comma question is about display and needs no backend change.

## 4. Agent B implement (round 2)
Status: done

Applied the gate-2 decision.

Files changed (backend/src/):
- main/java/org/sandbox/modules/shoppinglistsandbox/model/ItemRequest.java: the price is cut to 2 decimals (not rounded) before validation; @Digits removed
- main/java/org/sandbox/modules/shoppinglistsandbox/service/CatalogService.java: comment only
- test/java/org/sandbox/modules/shoppinglistsandbox/controller/ControllerIntegrationTestBase.java: newItem gives the item the seeded Other category

What was done:
- Price: 1.500 and 1.509 are saved as 1.50. The value after cutting must be greater than 0 (0.009 gives 400) and at most 99999999.99, which is the 8 integer digit limit (99999999.999 is saved as 99999999.99). The same request type serves POST and PUT.
- @Digits was redundant once decimals are cut: @DecimalMax enforces the integer digits. Very large exponents such as 1e2147483647 and 1e-2147483647 still answer 400.
- Existing tests fixed, as the human asked. No new tests.
- The comma question is about display; no backend change.

Verification: ./mvnw clean install in backend/ is BUILD SUCCESS, 55 tests run, 0 failures, 0 errors, 0 skipped. I also started the jar and sent sample prices to POST /items with curl; the results matched the above. PUT was not called separately.

Not done / unsure:
- No test covers the price rule or the other new behaviour (new tests are out of scope).
- The other open points from round 1 are unchanged (category sort order, PUT clears an omitted description, GET /items/{id}/lists includes inactive lists, no error message text).
- docs/ not updated (doc-writer's step).

## 5. Agent C review (round 2)
Status: done

Implemented:
- Gate 2, fix tests: ControllerIntegrationTestBase.newItem gives the item the seeded Other category, no assertion changed; surefire reports newer than the price change show 55 tests, 0 failures, 0 errors.
- Gate 2, price: decimals beyond 2 are cut off, not rounded, before validation (1.500 and 1.509 become 1.50); the result must be greater than 0 and at most 99999999.99; same rule for POST and PUT.
- Gate 2, commas: no backend change needed; the frontend decision is recorded in the task 02 task.md.
- Categories: seven seeded in their own table, all 20 sample items assigned as specified; GET, POST, PUT and DELETE /categories; deleting one moves its items to Other.
- Items: POST (201 with Location), PUT, DELETE (also removes the item from lists), GET /items with categoryId filter, GET /items/{id}/lists; list lines carry the category.
- Rules: 403 for defaults, 404 for unknown path ids, 400 for invalid fields or unknown category, 409 for duplicate names on create and edit.
Not implemented:
- none
Not covered:
- [low] No tests for the new endpoints or rules, including the price cut-off (new tests are out of scope per the spec).
- [low] Nothing was run in this review; the test result is read from backend/target/surefire-reports and the curl checks are the implementer's own (PUT price not called separately).
Edge cases:
- [low] GET /items/{id}/lists includes inactive lists, so the task 02 delete warning can name a list the user cannot see in the overview.
- [low] Deleting a category or item while another request is using it can end in 500 from the foreign key (from reading the code).
- [low] PUT /items/{id} replaces the whole item: an omitted description is cleared.
- [low] GET /categories is sorted by name, so Other is not last (the spec gives no order).
- [low] A name made only of non-breaking spaces (U+00A0) passes "not blank", and a trailing one gets past the duplicate check (from reading the code).
- [low] PUT on a default or unknown id with an invalid body gives 400, not 403 or 404, because body validation runs first.
- [low] A request with both a duplicate name and an unknown categoryId gives 409, not 400.
- [low] Description is not trimmed; an empty or blank string is stored as sent.
- [low] GET /items?categoryId= (empty value) returns all items.

## 6. Gate 2: your decision (round 2)
Status: approved

Human's words: "accept"
