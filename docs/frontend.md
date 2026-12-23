# Frontend

A React app in `frontend/`, next to the Spring Boot project in `backend/`. It is a standalone npm project: Maven does not build or package it. It talks to the endpoints described in [shopping-list-model.md](shopping-list-model.md).

## Repository layout and running

| Folder | Content |
|---|---|
| `backend/` | The Maven project (`pom.xml`, `mvnw`, `.mvn/`, `src/`). |
| `frontend/` | The React app (own `package.json`, committed `package-lock.json`). |
| `.claude/`, `development/`, `docs/` | At the repo root. |

Run both in two terminals. There is no root script that starts both.

```
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```

The frontend is on `http://localhost:5173`. The Vite dev server proxies `/api/*` to `http://localhost:8080` and strips the `/api` prefix, so the client calls `/api/shopping-list-all` and the backend sees `/shopping-list-all`. The backend has no CORS config. Port 8080 is fixed in `frontend/vite.config.ts`. The Vite template `build` and `preview` scripts exist, but the built files are not served by Spring and Maven does not build the frontend. The app has no tests.

## Stack

Vite, React, TypeScript, MUI (`@mui/material`, `@emotion/react`, `@emotion/styled`, `@mui/icons-material` for the icons) and `react-router`. HTTP is native `fetch`, with no data library. `npm run lint` runs oxlint. Labels are in English. The look is a light MUI theme with rounded cards and a soft shadow, in a container about 1200px wide.

## Screens and routes

A top bar is on every screen, with the "Shopping lists" title on the left and a "Manage catalog" button with a gear icon on the right.

| Route | Shows |
|---|---|
| `/` or `/?page=N` | The two-column layout with the "Select a list" empty state in the middle. |
| `/lists/:listId?page=N` | The same layout with the chosen list in the middle. |
| `/catalog` | The [catalog page](#catalog-page). |

The first two routes render one `ListsPage` in `App.tsx`, so moving between them does not remount the panels. The left column is 380px wide and the middle fills the rest. Below 900px the columns stack, the lists above and the chosen list below.

```mermaid
flowchart TD
    App["App: theme + BrowserRouter + top bar"] --> LP["ListsPage (both list routes)"]
    App --> CS["CatalogScreen (/catalog)"]
    LP --> ASF[AddShoppingListForm]
    LP --> SLS["ShoppingListsScreen (left)"]
    LP --> SD["ShoppingListDetail (middle)"]
    SLS --> LC["ListCard (Favorite card and one per list)"]
    LC --> FS[FavoriteStar]
    SD --> LCT[ListContent]
    LCT --> FS
    LCT --> AIF[AddItemForm]
    AIF --> ID[ItemDialog]
    CS --> ID
    CS --> CD[CategoryDialog]
    ID --> CD
```

`ListsPage` holds the state shared by the two panels: the refresh signal (`sync.ts`), the "a mark is running" flag and the `mark` call. See [Keeping the panels in sync](#keeping-the-panels-in-sync).

### Lists screen (left column)

From top to bottom: the create form, the Favorite card, the list cards and the pager.

- The page is in the URL as `?page=N`, 1-based, the same number as the "Page X of Y" label (the backend page is N - 1). A reload stays on the same page and Back returns to the page the user left. A missing or invalid `page` means page 1. Paging keeps the chosen list.
- Each card shows the name with the list's `totalPrice` next to it, the description (nothing if `null`) and an item count badge. The card links to `/lists/:id?page=N`, so the page stays in the URL when a list is chosen (after a create the `page` parameter is dropped, which means page 1). Clicking the chosen card does nothing, and the other cards push a history entry.
- The chosen card has `aria-current`, an accent border and a light tint. When the chosen list is also the favorite, both its Favorite card and its row get this style. If the chosen list is not on the current page, nothing is highlighted and the column does not jump to its page.
- Previous is disabled on the first page and Next on the last. `active` and `totalElements` are not shown.
- States: "Loading..." with a spinner, the error message, and "No shopping lists yet". There is no Retry button. A response that arrives after the page changed is ignored.

### Create form

An always-visible card above the lists: Name (required) and Description, in a real `<form>`, so Enter submits.

- The checks run on submit and mirror the backend. A blank name (after trimming) shows "Name is required". Both fields have `maxLength` 255.
- Name and description are trimmed. An empty description is sent as `null`.
- While sending, the inputs are disabled and the button reads "Adding...".
- On success the form clears, focus returns to Name, and the lists screen goes to page 1 and reloads (the lists are sorted by name, so the new list may be on another page). The chosen list stays open and the new list is not chosen. The create response is not inserted locally.
- On failure the form shows the generic error and keeps the typed values. The message clears when the user edits a field or submits again.

### Chosen list (middle)

- With no list in the URL it shows an empty state: a large muted list icon with "Select a list" under it, centred. At 900px and wider it is centred in the screen area below the top bar, and below 900px it sits under the lists. Nothing opens automatically.
- Loads with `GET /shopping-list/{listId}`. The header shows the name with the server `totalPrice` next to it, the star and the description. An unknown id gives 404 and a non-numeric id such as `/lists/abc` calls `/shopping-list/NaN`, which the backend answers with 400. The middle then shows the generic error ("Request failed with status 404" or "Request failed with status 400") only, with no redirect, and the left column is unaffected.
- Choosing another list clears the middle and shows "Loading..." until the new list arrives. The add-item form resets ("All categories", empty chooser, quantity 1) whenever the chosen list changes.
- Each item row shows the name, `quantity x price` and the line total (price times quantity). The arithmetic is done in cents to avoid float noise. There is no "Total" row and no client-side sum: the total is the one the server sends. Every price in the app (rows, totals, list cards, chooser, catalog page) has two decimals, commas as thousands separators (9,000,000.00) and no currency symbol. `checked` is ignored in the line totals.
- Items are grouped by category. The groups are alphabetical with "Other" last, only categories with items on the list are shown, and a heading shows only the category name. Items stay sorted by name inside a group.
- An empty list shows "No items yet".

### Add-item form

A card in the middle panel. The chooser options and the categories come from `GET /items` and `GET /categories`, fetched together once while the middle panel stays mounted, not on every list open.

- A "Category" select above the chooser, default "All categories", lists every category. Choosing one limits the chooser to its items and clears a chosen item from another category. The filtering is done in the browser.
- A searchable Autocomplete shows options as "name (price)". Quantity is a number field pre-filled with 1.
- On submit an item must be chosen ("Choose an item") and the quantity must be a whole number of at least 1. There is no upper limit in the UI. A quantity whose sum with the quantity already on the list passes the int range makes the backend answer 500. A single quantity outside the int range cannot be read into an `Integer`, so the backend rejects it as an unprocessable value. The UI shows the status in the generic error in both cases.
- Items already on the list stay selectable. The backend adds the quantity to the existing row.
- While sending, the inputs are disabled and the button reads "Adding...". On success both panels reload (see [Keeping the panels in sync](#keeping-the-panels-in-sync)), the form resets (quantity 1, chooser cleared, focus on the chooser) and there is no snackbar. On failure the form shows the generic error and keeps its values.
- A "New item" button opens the [item dialog](#item-and-category-dialogs). The new item goes into the catalog only and is pre-selected in the chooser, so the user sets the quantity and presses "Add item". If the category filter would hide it, the filter goes back to "All categories".
- If `GET /items` or `GET /categories` fails, the form shows the error instead of the chooser and cannot be submitted. The rest of the view still shows.

### Catalog page

An outlined "Back to shopping lists" button with a back arrow goes to `/`, so the chosen list and page are not kept (browser Back keeps them).

- Two columns, Items and Categories, side by side (stacked below 900px). Each has its own "New item" or "New category" button above it and a small search box that narrows that column by name, ignoring case, as the user types.
- An item row shows the name, price and category. A category row shows the name.
- The user's own items and categories have Edit and Delete. Default items have Edit, for the price only, and no Delete. Default categories have neither.
- Delete always asks first. For an item, the page first calls `GET /items/{id}/lists` to pick the question, then `DELETE /items/{id}`. The page reloads the catalog after a save or delete made from it.

| Deleting | Question asked |
|---|---|
| An item on no list | "Delete `<name>`?" |
| An item on 1 to 5 lists | "are you sure you want to delete `<name>`, it exists in your list: `<list names>`" |
| An item on more than 5 lists | "are you sure you want to delete `<name>`, it exists in more than 5 lists" |
| A category | "Delete `<name>`? Its items move to Other." |

### Item and category dialogs

The same item dialog creates and edits an item, from the add-item form (create only) or the catalog page. Editing a category changes its name.

- Fields: Name, Price, Category (required, nothing pre-selected for a new item) and Description (optional, at most 255 characters). Editing sends the description back, so it is not lost.
- The price takes a dot for decimals and no commas, from 0.01 to 99999999.99. Extra decimals are cut by the backend without a message (1.509 is saved as 1.50).
- "New category", next to the Category field, asks for a name. The category is saved at once and selected, and it stays even if the item is then cancelled.
- A duplicate name shows "An item with this name already exists" or "A category with this name already exists". Other errors are the generic error, and the dialog stays open with the typed values.

### Keeping the panels in sync

A successful add-item or mark raises one shared signal (`sync.ts`, held by `ListsPage`). Both panels reload silently: the left cards (item count and total) and the Favorite card, and the middle list, with no "Loading..." flash. After a mark, the middle reloads only when it shows the old or the new favorite. Each panel keeps its own loading, error and empty states and ignores stale responses. There is no polling and no optimistic update.

### Favorite

One list is the favorite (see [Mark-favorite endpoint](shopping-list-model.md#mark-favorite-endpoint)).

- In the left column a highlighted "Favorite" card with a filled star sits above the paged lists, on every page. It shows the name with its total, the description and the item count, not the items, and links like the other cards. The favorite also stays in the paged list, so it can appear twice. An inactive favorite is shown in the section even though the paged list hides it.
- Every card has a star button in its corner, outside the link area, and the middle header has the same star next to the list name. An outline star on a non-favorite marks it when clicked. The favorite's star is filled and disabled, because there is no un-mark.
- While a mark request runs, all stars in both panels are disabled.
- If there is no favorite (`GET /shopping-lists/favorite` answers 404), the section is not shown and no message appears. Any other error in the section shows its message.
- A failed mark shows the generic error only in the panel where it was started: near the cards on the left, under the header in the middle.

```mermaid
sequenceDiagram
    participant U as User
    participant UI as Left or middle panel
    participant API as Backend
    U->>UI: click the outline star of a list
    UI->>API: PUT /shopping-lists/id/favorite
    alt success
        Note over UI: shared signal, both panels reload
        UI->>API: GET /shopping-lists/favorite
        UI->>API: GET /shopping-list-all?page=N-1
        UI->>API: GET /shopping-list/id (only if the middle shows the old or new favorite)
    else failure
        UI-->>U: generic error in the panel that started it
    end
```

## API client

`frontend/src/api/client.ts` wraps `fetch`. It sends and reads JSON and throws an `ApiError` carrying the HTTP status when the response is not 2xx. The message is "Request failed with status N", called the generic error in this doc. The error body is not parsed. The method is `GET` without a body and `POST` with one, and `PUT` and `DELETE` are passed explicitly. A `204` answer has no body to read. `frontend/src/api/types.ts` mirrors the backend response and request records.

| Function | Request |
|---|---|
| `getAllShoppingLists(page = 0)` | `GET /shopping-list-all?page=` |
| `getShoppingList(listId)` | `GET /shopping-list/{listId}` |
| `createShoppingList(req)` | `POST /shopping-lists` |
| `addItem(listId, req)` | `POST /shopping-lists/{listId}/items` |
| `getItems()` | `GET /items` |
| `createItem(req)` | `POST /items` |
| `updateItem(itemId, req)` | `PUT /items/{itemId}` |
| `deleteItem(itemId)` | `DELETE /items/{itemId}` |
| `getItemLists(itemId)` | `GET /items/{itemId}/lists` |
| `getCategories()` | `GET /categories` |
| `createCategory(req)` | `POST /categories` |
| `updateCategory(categoryId, req)` | `PUT /categories/{categoryId}` |
| `deleteCategory(categoryId)` | `DELETE /categories/{categoryId}` |
| `markFavorite(listId)` | `PUT /shopping-lists/{listId}/favorite` |
| `getFavoriteList()` | `GET /shopping-lists/favorite` |

## Known limits

- Marking from another browser tab is not noticed: the Favorite card is fetched when the page opens and after an add-item or a mark, not on page changes.
- After a mark, the stars are enabled again when the mark request ends, while the reload may still be running.
- A failed mark message stays in its panel until the next mark from that panel.
- Catalog changes made in another browser tab are not noticed until the page is opened again or, on the catalog page, until a save or delete made there reloads it. A delete or edit of something already removed shows the generic error and the row stays until a reload.
- On the catalog page a search stays filled after saving, so a new or renamed row that does not match it is hidden. A search with no match leaves the column empty, with no message.
- The price field rejects 99999999.999, which the backend would cut to 99999999.99.
- A very long name without spaces does not wrap in the list's item rows, group headings or the delete question, and can overflow.
