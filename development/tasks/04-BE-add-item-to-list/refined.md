# 04-BE-add-item-to-list

Scope: An endpoint to add an item to a list.

## Model

Items exist once, in a shared catalog. A list holds items through a link that carries the quantity and the checked flag.

- `Item` (new entity, table `item`): `id` (generated), `name` (VARCHAR(255), not null), `price` (DECIMAL(10,2), not null), `description` (VARCHAR(255), nullable). It has no quantity and no checked flag.
- `ShoppingListItem` (new entity, the link between a list and an item): the list, the item, `quantity` (whole number, at least 1, default 1) and `checked` (boolean, default false, meaning "added to the basket"). A list has at most one row per item.
- `ShoppingList` (existing entity) changes:
  - New field `active` (boolean, not null, default true). An inactive list is one the user deactivated, so it no longer shows in the UI. The flag is for hiding a list so its items can be bought again some other time.
  - The `price` column is removed. The list has no price in the backend: the frontend calculates it (the sum of `item.price * quantity`) wherever it gets a list with its items. The API does not return a list price.
  - It keeps `name` and `description`.

## Endpoint: add an item to a list

- `POST /shopping-lists/{listId}/items`, JSON body, JSON response.
- Request body `AddItemRequest`: `itemId` (required) and `quantity` (optional, whole number of at least 1, default 1). A client-sent unknown field is ignored. Validation is declarative (Bean Validation and `@Valid`), like `CreateShoppingListRequest`.
- If the item is not yet on the list: a link row is created with the given quantity and `checked` false.
- If the item is already on the list: the given quantity is added to the existing quantity. No new row.
- Success: `201 Created`, a body `ShoppingListItemResponse` with the line as it shows on the list (`itemId`, `name`, `price`, `quantity`, `checked`, where `quantity` is the quantity after the add), and a relative `Location` header (`/shopping-lists/{listId}/items/{itemId}`, a target that does not exist yet).
- Unknown list or unknown item: `404` with Spring's default error body.
- A non-numeric `listId`, a missing `itemId`, or a `quantity` below 1: `400` with Spring's default error body.
- Adding to an inactive list is allowed. `active` only affects visibility in get-all.
- No limit on the number of items per list, and no maximum quantity beyond the `int` range.
- Logic in the service, none in the controller. The endpoint goes in the existing `ShoppingListController` and `ShoppingListService`. `Item` and `ShoppingListItem` get their own repositories.

## Changes to the existing endpoints

- `ShoppingListResponse` becomes: `id`, `name`, `description`, `active` and `itemCount` (no `price`). `itemCount` is the number of different items on the list (the number of link rows).
- `POST /shopping-lists` takes only `name` and `description` (no `price`). The new list is active and has `itemCount` 0. Validation of `name` and `description` is unchanged.
- `GET /shopping-list-all` returns only active lists. Everything else about it is unchanged: the `page` parameter, page size 10, order by name ignoring case then id, and the response `ShoppingListsResponse`. `totalElements` and `totalPages` count only the active lists.
- The earlier price rules (rounding, the `0.005` to below `99999999.995` range) were for the list's `price` input and no longer apply, because the list has no price. `Item.price` is not entered by any endpoint in this task. The `ShoppingListItemResponse` still returns the item's `price` (2 decimals).

## Seed data (`data.sql`)

- The 20 seeded lists lose their `price` and are active.
- 20 catalog items are added, chosen by the implementer, with `name`, `price` (2 decimals, above zero) and some with a NULL `description`.
- No list starts with items.

## Unchanged

`application.properties` and `pom.xml`, apart from anything the new entities need. The context-load test stays as it is.

## Tests

None in this task. Integration tests are added later, when the human says so.

## Docs

The `doc-writer` updates `docs/shopping-list-model.md` (the model, the new endpoint, the changed list response and create body, the active filter) and adds a new entry to `docs/changelog.md`.

## Acceptance

The app compiles, starts and the context-load test passes.
