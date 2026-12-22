# 02-BE-create-shopping-list

Scope: An endpoint to create a list.

## Spec

### Endpoint

- `POST /shopping-lists`, JSON request body, JSON response.
- Only `POST` is in scope. No `GET`, `PUT`, `PATCH` or `DELETE`.
- No `/api` prefix, versioning, authentication or CORS.
- Success: `201 Created`, a `ShoppingListResponse` body and a `Location: /shopping-lists/{id}` header.
- Bad input: `400`, with Spring's default error body. No custom error format, no global error handler.
- It creates one row in the existing `shopping_list` table. No items. Duplicate names are allowed.

### Request and response types

New package `org.sandbox.modules.shoppinglistsandbox.model`, with two records:

- `CreateShoppingListRequest(name, description, price)`: carries the validation annotations. It has no `id` field, so a client-sent `id` is ignored.
- `ShoppingListResponse`: the created list as returned to the client (`id`, `name`, `description`, `price`).

### Validation

Declarative, with `spring-boot-starter-validation` (new dependency) and `@Valid` on the controller parameter.

- `name`: required, not blank, at most 255 characters.
- `description`: optional, at most 255 characters.
- `price`: required. Any number of decimals is accepted. The service rounds it to 2 decimals with `RoundingMode.HALF_UP` before saving, so `1.500` is saved as `1.50` and `1.4944` as `1.49`.
  - It must still be above zero after rounding: the smallest accepted value is `0.005` (saved as `0.01`), and `0.004` gets a `400`.
  - It must still fit `DECIMAL(10,2)` after rounding, so at most 8 digits before the decimal point: the largest accepted value is below `99999999.995`, and `99999999.995` or more gets a `400`.
  - The limits are declared on the request record (for example `@DecimalMin("0.005")` and `@DecimalMax("99999999.995", inclusive = false)`), not checked in the controller. There is no `@Digits` limit on the decimals.

### Layers

New classes, in packages under `org.sandbox.modules.shoppinglistsandbox`:

- `controller.ShoppingListController`: no logic. It takes the validated request, calls the service and builds the response and `Location` header.
- `service.ShoppingListService`: all the logic, including building the `ShoppingList` entity from the request, saving it, and mapping it to a `ShoppingListResponse`.
- `repository.ShoppingListRepository`: a Spring Data JPA repository for `ShoppingList`.

### Unchanged

The `ShoppingList` entity, `data.sql` and `application.properties`.

### Tests

None in this task. Integration tests are added later, when the human says so.

### Docs

The `doc-writer` adds the endpoint to `docs/shopping-list-model.md` (which now says there is no controller or endpoint) and a new entry to `docs/changelog.md`.

### Acceptance

The app compiles, starts and the context-load test passes.
