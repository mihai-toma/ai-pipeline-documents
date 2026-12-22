# 05-BE-get-shopping-list-with-items

Scope: An endpoint that returns one list with its items.

## Spec

### Endpoint

- `GET /shopping-list/{listId}`, JSON response.
- It returns one list and all its items. No paging of the items.
- Success: `200 OK` with a `ShoppingListDetailResponse` body (below).
- Unknown list: `404`. An id of `0` or a negative id is treated as an unknown list (`404`). A non-numeric `listId` gives `400`. Both use Spring's default error body.
- An inactive list is still returned, with `active` false. Only `GET /shopping-list-all` hides inactive lists.
- No security, no CORS.
- The `Location` header of `POST /shopping-lists` (`/shopping-lists/{id}`) and of add-item are not changed. They still point at paths that do not exist.

### Response model

New record `model.ShoppingListDetailResponse` in the existing `model` package:

```
ShoppingListDetailResponse(Long id, String name, String description, boolean active, int itemCount, List<ShoppingListItemResponse> items)
```

- The list fields are the same as in `ShoppingListResponse`. `itemCount` is the number of different items on the list and equals the size of `items`.
- Each entry of `items` is the existing `ShoppingListItemResponse` (`itemId`, `name`, `price` with 2 decimals, `quantity`, `checked`). The item's `description` is not part of the line.
- The response carries no total, no line total and no list price. The UI calculates the total from `price` and `quantity`.
- A list with no items gives `200` with `"items": []` and `itemCount` 0.

### Order of the items

By item `name` from A to Z, ignoring case, then by `itemId` ascending. The order is set explicitly and guaranteed.

### Layers

Changes to the existing classes under `org.sandbox.modules.shoppinglistsandbox`, no new layer:

- `controller.ShoppingListController`: a new `GET` method that takes `listId`. No logic. It calls the service and returns the response.
- `service.ShoppingListService`: all the logic, including finding the list (unknown gives `404`), loading and sorting its items, and mapping them to `ShoppingListDetailResponse`.
- `repository.ShoppingListItemRepository` (and the others): any method needed to read a list's items.
- `model.ShoppingListDetailResponse`: new record, as above.

### Unchanged

The existing endpoints and their responses, the entities, `data.sql` (no list items are seeded), `application.properties` and `pom.xml`.

### Tests

Added in fix round 2 at the human's request (gate 2): integration tests for the complete shopping-list feature, all four endpoints: `POST /shopping-lists`, `GET /shopping-list-all`, `POST /shopping-lists/{listId}/items` and `GET /shopping-list/{listId}`.

- Style: `@SpringBootTest` with `MockMvc` on the in-memory H2 database and the `data.sql` seed data. No new dependency (the test starter is already in `pom.xml`).
- The tests must not depend on each other or on their order, and must leave the shared database as they found it.
- They cover the behaviour in the `refined` specs of tasks 02 to 05 and in `docs/shopping-list-model.md`: the success cases and the 400 and 404 cases, the add-to-quantity behaviour, paging, the sort order, and the active-only filter of get-all. Cases that cannot be reached through the endpoints (an inactive list, mixed-case item names, equal item names) are set up through the repositories.
- The production code is not changed in this round, except for a bug that a test shows. Any such bug is reported, not silently fixed.

### Docs

The `doc-writer` adds the endpoint and the response to `docs/shopping-list-model.md` and a new entry to `docs/changelog.md`.

### Acceptance

The app compiles, starts, the context-load test passes and the new integration tests pass (`./mvnw test`).
