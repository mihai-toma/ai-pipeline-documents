# 04-FS-show-and-add-items-ui (refined)

Scope: View a list's items and add an item.

## Decisions (gate 1, round 1)

**Why the backend changes (reverses "no backend change" of tasks 01-03)**
- The backend has no endpoint that lists the item catalog. `POST /shopping-lists/{listId}/items` needs a numeric `itemId`, nothing creates items, and the 20 items exist only in `data.sql`. The user chose to add one read-only endpoint so the chooser always matches the database.

**Backend: new `GET /items`**
- Returns a plain, unpaged JSON array of every catalog item, sorted by name (case-insensitive, then id). Each element is a new `ItemResponse` record with `id`, `name`, `price` and `description` (description may be null).
- New controller method and service method, in the existing layers (`model`, `service`, `controller`). No change to the four existing endpoints. No backend test is added by the implementer (the implementer writes code only). The doc-writer documents the endpoint at the end of the story.

**Navigation (react-router)**
- Installs `react-router` (the only new dependency; no icons package). Routes: `/` is the lists screen (with the page in the URL as `/?page=N`, 1-based as shown to the user or the backend's 0-based `page`: the implementer's call, but it must be consistent with the "Page X of Y" label), and `/lists/:listId` is a list's detail view.
- The page of lists lives in the URL, not in component state: Back returns to the page the user left, and a reload stays on the same page. This replaces the task 02 rule that a reload goes back to page 1. Creating a list (task 03) still takes the user to page 1 and reloads.
- The task 02 cards become clickable: the whole card opens `/lists/:listId`. The detail view has a "Back to lists" text button (returns to `/?page=N` of the page the user left). When the user returns, the lists screen reloads so item counts are fresh.
- The task 03 create form stays on the lists screen only.

**Detail view (`/lists/:listId`)**
- Loads with `getShoppingList` on open, with the stale-response guard. No polling, no refresh button.
- Header: the list name and description (nothing if description is null).
- Item rows: item name, quantity, unit price and line total (price x quantity). A list total (the sum of line totals) is shown. Prices are plain numbers with two decimals (for example 12.50), no currency symbol (the backend has none). The totals are calculated in the UI. `checked` is ignored and `itemCount` is not shown separately.
- States: "Loading..." with a spinner; the `ApiError` message on error (a 404 for an unknown list gets the generic "Request failed with status 404", no special message and no automatic redirect); "No items yet" when the list is empty. No Retry button.
- Inactive lists do not appear on the lists screen, so there is no special handling for them.

**Add-item form (on the detail view)**
- A card in the style of the task 03 form, with a searchable MUI Autocomplete chooser (options shown as "name (price)", filtering as the user types), a Quantity number field pre-filled with 1, and an "Add item" button. It is a real `<form>`: Enter submits. The chooser options come from `GET /items`, loaded when the detail view opens.
- Validation on submit: an item must be chosen ("Choose an item" inline); Quantity must be a whole number of at least 1 (inline message). There is no upper limit (the backend has none; an extremely large quantity overflows there and returns a 500, shown as the generic error).
- Items already on the list stay selectable. Adding one merges the quantity into the existing row (backend behavior) and the UI does nothing special.
- While sending, the button and inputs are disabled and the button shows "Adding...". On success the view reloads with `getShoppingList` (the `addItem` response is not merged locally), the form resets (Quantity back to 1, the chooser cleared, focus on the chooser) and there is no snackbar. On failure the form shows the "Request failed with status N" message (a 404 on add gets the same generic message) and keeps its values. The message clears when the user edits a field or submits again.
- If loading the catalog (`GET /items`) fails, the form shows the `ApiError` message instead of the chooser options and cannot be submitted. The rest of the detail view still shows.

**Frontend API layer**
- `frontend/src/api` gets additions only: an `ItemResponse` type and a `getItems()` function (`GET /api/items`). `getShoppingList`, `addItem`, the other existing functions, the existing types and `ApiError` (status-only, error bodies not parsed) are unchanged.
- English labels. Existing MUI theme, card look and `sm` column.

**Out of scope**
- Changing quantity, removing or checking items, creating catalog items, editing or deleting lists, favorites (tasks 05-07), frontend tests and a test runner, docs (written by the doc-writer at the end of the story), any backend change other than `GET /items`.
