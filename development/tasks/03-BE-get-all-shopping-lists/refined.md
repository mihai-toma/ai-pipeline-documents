# 03-BE-get-all-shopping-lists

Scope: An endpoint that returns all lists.

## Spec

### Endpoint

- `GET /shopping-list-all?page=<n>`, JSON response.
- It returns all lists of the `shopping_list` table, one page at a time. The page size is fixed at 10. There is no `size` parameter and no filters.
- `page` is zero-based (`page=0` is the first page). Without `page`, the first page is returned.
- `page` that is negative or not a number gives `400` with Spring's default error body.
- A `page` past the last page gives `200` with an empty `shoppingLists` and the real totals.
- Success: `200 OK` with a `ShoppingListsResponse` body (below). An empty table gives `200` with an empty `shoppingLists`, `totalElements` 0 and `totalPages` 0.
- Errors use Spring's default error body. No security, no CORS.
- Other new endpoints (get by id, update, delete) are out of scope. The `Location` header of `POST /shopping-lists` still points at `/shopping-lists/{id}`, which does not exist yet.

### Response model

New record `model.ShoppingListsResponse` in the existing `model` package:

```
ShoppingListsResponse(List<ShoppingListResponse> shoppingLists, int page, int size, long totalElements, int totalPages)
```

- `shoppingLists`: the items of the requested page, each a `ShoppingListResponse` (`id`, `name`, `description`, `price`). A NULL description is returned as `null`.
- `page`: the zero-based number of the returned page.
- `size`: the page size, always 10.
- `totalElements`: the number of lists in the table.
- `totalPages`: the number of pages.

Example: `{"shoppingLists": [ ... ], "page": 0, "size": 10, "totalElements": 20, "totalPages": 2}`.

### Order

- By `name` from A to Z, ignoring case (`apples`, `Bread`, `Zucchini`).
- Names that are equal (ignoring case) are ordered by `id` ascending, because duplicate names are allowed.
- The order is set explicitly and guaranteed, and it applies across pages: it is applied in the query, before the page is cut.

### Price format

The `price` is returned with 2 decimals (`1.50`, not `1.5`), as stored in the `DECIMAL(10,2)` column. The implementer checks this and reports if it is not so.

### Layers

Changes to the existing classes under `org.sandbox.modules.shoppinglistsandbox`, no new layer:

- `controller.ShoppingListController`: a new `GET` method that takes `page`. No logic. It calls the service and returns the response.
- `service.ShoppingListService`: all the logic, including the page size of 10, the sort order, and the mapping to `ShoppingListsResponse`.
- `repository.ShoppingListRepository`: paged reads through Spring Data JPA (it already extends `JpaRepository`).
- `model.ShoppingListsResponse`: new record, as above.
- The entity, `data.sql`, `application.properties`, `pom.xml` and the existing request and response records are unchanged.

### Tests

None in this task. Integration tests are added later, when the human says so.

### Docs

The `doc-writer` adds the endpoint, the `page` parameter and the response model to `docs/shopping-list-model.md` and a new entry to `docs/changelog.md`.

### Acceptance

The app compiles, starts and the context-load test passes.
