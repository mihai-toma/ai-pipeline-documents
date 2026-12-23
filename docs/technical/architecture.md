# Architecture

Two separate programs: a React app in `frontend/` and a Spring Boot app in `backend/`. They talk over JSON.

```mermaid
flowchart LR
    B[Browser: React app] -->|"/api/..."| V["Vite dev server :5173"]
    V -->|"proxy, /api removed"| C
    subgraph S["Spring Boot :8080"]
        C[Controllers] --> SV[Services] --> R[Repositories]
    end
    R --> DB[("H2, in memory")]
```

**Stack:** Java 21, Spring Boot, Spring Data JPA, Bean Validation, Lombok, H2. React, TypeScript, Vite, MUI, `react-router`, native `fetch`.

## Backend

Packages under `org.sandbox.modules.shoppinglistsandbox`:

| Package | Holds | Rule of thumb |
|---|---|---|
| `controller` | `ShoppingListController`, `CatalogController` | HTTP only: validate, call the service, set status. |
| `service` | `ShoppingListService`, `CatalogService` | Business rules and transactions. |
| `repository` | One per entity | Queries. |
| `entity` | `ShoppingList`, `ShoppingListItem`, `Item`, `Category` | Tables. No validation here. |
| `model` | Request and response records | The API's shapes. Input validation lives here. |

`ShoppingListService` covers lists, lines and the favorite. `CatalogService` covers items and categories.

Worth knowing:

- **Input is cleaned before it is checked.** `ItemRequest` and `CategoryRequest` trim the name (and `ItemRequest` cuts the price) in the record's constructor, so validation sees what will be saved.
- **Changes to loaded entities save themselves.** Inside a `@Transactional` method, calling a setter is enough (marking a favorite, renaming, moving items to Other).
- **Relations are lazy.** Queries that need related rows load them up front with `@EntityGraph`.
- **Totals** for a page of lists come from one grouped query. Item counts are one query per list.
- **Errors** are `ResponseStatusException` with Spring's default body. There is no custom error handler.

## Frontend

```mermaid
flowchart TD
    App["App (theme, router, top bar)"] --> LP["ListsPage: / and /lists/:listId"]
    App --> CS["CatalogScreen: /catalog"]
    LP --> ASF[AddShoppingListForm]
    LP --> SLS["ShoppingListsScreen (left)"]
    LP --> SD["ShoppingListDetail (middle)"]
    SD --> AIF[AddItemForm]
    AIF --> ID[ItemDialog]
    CS --> ID
    CS --> CD[CategoryDialog]
```

| File | Role |
|---|---|
| `api/client.ts` | One function per request. A non-2xx answer throws `ApiError` with the status. |
| `api/types.ts` | Copies of the backend records. Keep them in step. |
| `useCatalog.ts` | Loads items and categories together. |
| `money.ts` | Arithmetic in cents, to avoid rounding noise. |
| `sync.ts` | The "reload now" signal between the two panels. |

- **The URL holds the state** that must survive a reload: the chosen list in the path, the page in `?page=N`.
- **No data library.** Each component fetches in an effect and ignores answers that arrive too late.
- **No optimistic updates and no polling.** After a change, the screen asks the server again.

## Known limits

**Two requests at once** (nothing locks):
- two favorite marks can leave two favorites (the one with the lowest id is then shown);
- two creates can produce duplicate item or category names;
- two adds of the same item: if the line already exists, one of the added quantities can be lost with no error; if it does not, some of the adds can end in a `500`;
- deleting an item or category that is in use can end in a `500`.

**Stale screens:** changes made in another browser tab are not noticed until a reload.

**Edges:**
- a quantity sum past the `int` range gives a `500`;
- the price field rejects 99999999.999, which the backend would accept and cut;
- very long names without spaces can overflow on the list view;
- a catalog search stays filled after saving, so a renamed row can seem to vanish.

Next: [Running and testing](running-and-testing.md)
