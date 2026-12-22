## 2. Agent A clarity check (round 1)
Status: done

1. Presumption: The user must pick an item to add, but the backend has no endpoint that returns the item catalog. The only way to add an item is POST /shopping-lists/{listId}/items with a numeric `itemId`. No endpoint creates items either, and the 20 items exist only in data.sql. The story says only "add an item", so the UI has no source for the choices.
   Question: How does the user choose the item? (a) Change the backend in this task and add a catalog endpoint such as GET /items. Tasks 06-08 said "no backend change", so this is a change of direction. (b) Hard-code the 20 catalog items in the frontend. (c) The user types a numeric item id. (d) Something else. Also, if you pick (a), should the catalog endpoint be paged, and what should it return (id, name, price, description)?

2. Presumption: The story needs navigation from the lists screen to a list's items, and the earlier specs left that to this task. There is no router. I would assume the cheapest option, with no new dependency: state in App.tsx switches between the lists view and a detail view.
   Question: What kind of navigation do you want? (a) A state switch, so a reload returns to the lists screen and there are no URLs. (b) Install `react-router` so the detail page has a URL such as /lists/5 and survives a reload. (c) Show the items inline, expanding in the card or in a side panel, with no navigation at all.

3. Presumption: The list cards from task 07 become clickable, with the whole card as the click target and the existing hover lift as the cue. The detail view has a "Back" control.
   Question: Is the whole card the click target, or do you want a separate "Open" button? Does the detail view have a "Back to lists" button? When the user goes back, should the lists screen keep its current page, or is it fine to reset to page 1? The page is component state and would be lost if the screen unmounts.

4. Presumption: The detail view shows the list name and description as a header, then one row per item from GET /shopping-list/{listId}. The backend sorts items by name, ignoring case.
   Question: Which fields does each item row show? The API gives name, price, quantity and checked. Should the row show the unit price, the line total (price x quantity), or both? Should the view show a list total, which docs/shopping-list-model.md says the UI calculates? Should `checked` be shown as a read-only indicator or ignored? Task 09 has no endpoint to change `checked`, so I would show it read-only. Should the view show `itemCount`? And how should prices be formatted: a currency symbol or code (which one?) or plain two-decimal numbers?

5. Presumption: The detail view has three states, as the lists screen does. Loading shows "Loading..." and a spinner. Error shows the `ApiError` message "Request failed with status N", with no retry button. Empty (`items: []`) shows a text, which I would word as "No items yet". A 404 for an unknown list would show the generic error message.
   Question: Do you accept these states and wordings? Should a 404 (the list is gone) get a special message or an automatic return to the lists screen?

6. Presumption: The detail view loads on open with `getShoppingList`, and it uses the stale-response guard as in task 07. There is no polling and no refresh button.
   Question: Is that right?

7. Presumption: The add-item control sits on the detail view, as a card above or below the item rows, in the style of the task 08 form. It has an item chooser (see question 1), a "Quantity" field and an "Add item" button. The backend treats a missing quantity as 1, so I would pre-fill 1.
   Question: Where does the add-item control go and what does it look like? Is Quantity a required field pre-filled with 1, or optional and left empty (the backend then uses 1)? What is the client-side rule: a whole number of at least 1, with "Quantity must be at least 1" shown inline? Is there an upper limit? The backend has none, and a sum past the int range throws an unhandled ArithmeticException that returns a 500.

8. Presumption: The backend merges duplicates. Adding an item that is already on the list adds the quantity to the existing row and returns 201 with the total quantity, not a new row. I would assume the UI does nothing special for this.
   Question: Should the UI let the user pick an item that is already on the list, with the quantities merged silently? Or should it hide or disable those items, or show a hint such as "already on the list, quantity will be added"?

9. Presumption: After a successful add, the detail view reloads with `getShoppingList`, so the sorted order and quantities come from the server. The response of `addItem` is not merged locally. This matches the choice in task 08. The form resets, with the quantity back to 1 and focus back on the chooser. There is no snackbar.
   Question: Do you want a reload, or a local merge of the returned line? Should the form reset after a success? Does the "unsaved selection" go away on success?

10. Presumption: While the add request runs, the button and inputs are disabled and the button shows "Adding...". On failure the form shows the `ApiError` message ("Request failed with status N") and keeps the values. The message clears when the user edits a field or submits again. This follows task 08.
    Question: Do you want the same behaviour here? Does a 404 on add (the list or the item is gone) get the generic message?

11. Presumption: The item count shown on the lists screen cards goes stale after items are added. The lists screen reloads when the user returns to it, because it remounts or because a refresh key changes.
    Question: When the user goes back to the lists screen after adding items, should it reload so the count is right? Should it keep its page or go to page 1? Should the item count on the detail header update right away?

12. Presumption: This task is limited to viewing items and adding items. Changing quantity, removing an item, checking an item, creating catalog items and editing a list are out of scope, and so are favorites (tasks 10-12). The frontend has no tests, and docs are written at the end of the story.
    Question: Is that scope correct? In particular, no remove/edit/check, and no favorite marker on the detail view (tasks 10-12 own it).

13. Presumption: Inactive lists are never listed on the lists screen, so the user never opens one. The backend accepts items on an inactive list and `GET /shopping-list/{id}` returns it. I would show no "inactive" marker in the detail view and add no special handling.
    Question: Is that right?

14. Presumption: Labels are in English, and the look uses MUI cards, the existing theme and no new dependency. The one exception is a router, which question 2 asks about. The detail view uses the same centered `sm` column as the lists screen.
    Question: Is that right? Is a new dependency (a router, or an MUI extra such as @mui/icons-material for a back arrow) acceptable? If the chooser is an autocomplete or a select, should it be searchable? I would use the MUI Select/Autocomplete that is already in `@mui/material`.

Carried over from earlier tasks (confirm?):
- Carried over from 08: "no snackbar or toast, the error message shows inline, the typed values are kept on failure" (covered in 10).
- Carried over from 07/08: the stale-response check and the "Loading..." wording (covered in 5 and 6).
- Carried over from 06: `ApiError` is unchanged and carries only the status. A 400 or 404 body is not parsed. Confirm that it stays so.

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 14 presumptions. Item 1: add a read-only GET /items endpoint to the backend (unpaged array sorted by name, id/name/price/description) - this reverses the no-backend-change stance of tasks 06-08, no backend test by the implementer. Item 2: react-router with /lists/:listId. The lists page is kept in the URL (/?page=N); whole card clickable, "Back to lists" button, lists reload on return; create still goes to page 1. Detail view: name and description header, rows with name, quantity, unit price, line total, plus a list total, plain two-decimal prices; states as on the lists screen, generic 404 message. Add form: searchable Autocomplete, Quantity pre-filled with 1, whole number >= 1, no upper limit, silent merge, reload after add, reset form and focus chooser, no snackbar, errors as in task 08. Only new dependency: react-router. Out-of-scope list confirmed. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed or created

Backend (only GET /items):
- backend/src/main/java/org/sandbox/modules/shoppinglistsandbox/model/ItemResponse.java (new record: id, name, price, description)
- backend/.../service/ShoppingListService.java (new getItems(): all items sorted by name ignore-case, then id)
- backend/.../controller/ShoppingListController.java (new GET /items returning List<ItemResponse>)

Frontend:
- frontend/package.json, package-lock.json: added react-router (^8.5.5), the only new dependency
- frontend/src/api/types.ts: ItemResponse type; frontend/src/api/client.ts: getItems() (GET /api/items). Nothing existing changed.
- frontend/src/App.tsx: BrowserRouter with routes "/" (heading, create form, lists screen) and "/lists/:listId" (detail). Creating a list clears ?page (page 1) and bumps refreshKey.
- frontend/src/ShoppingListsScreen.tsx: page now lives in the URL as ?page=N (1-based, matches "Page X of Y"; invalid values fall back to 1). Reload happens when page or refreshKey changes (adjusted during render, as before). Cards are wrapped in CardActionArea linking to /lists/:id?page=N.
- frontend/src/ShoppingListDetail.tsx (new): "Back to lists" button (to /?page=N from the page param it was opened with), getShoppingList with stale guard, name/description header, item rows (name, qty x unit price, line total), list total, Loading/error/"No items yet" states, loads getItems() once for the form.
- frontend/src/AddItemForm.tsx (new): real form, MUI Autocomplete ("name (price)"), Quantity number field (default 1), "Add item" / "Adding..." button, validation ("Choose an item", whole number >= 1), generic error kept with values, errors clear on edit, on success resets, focuses the chooser and tells the view to reload via getShoppingList. If the catalog fails, it shows the ApiError message in place of the chooser and disables the button.
- frontend/src/money.ts (new): small cents helpers so line totals and the total have no float noise; two-decimal display.

Checks run: ./mvnw -q compile (backend), npx tsc -b and npm run lint (frontend): all clean. No tests written or run.

Notes / choices
- The page is carried to the detail view as /lists/:id?page=N so Back works after a reload of the detail page too (no reliance on history).
- Reload after add does not show the spinner (the form keeps focus); old data stays until the new response arrives.
- The form only shows once the list has loaded, so it is hidden on a list error (for example 404).
- Changing :listId in the URL while on the detail view without a full reload is not handled (not reachable from the UI).

## 5. Agent C review (round 1)
Status: done

Implemented:
- Backend: GET /items returns an unpaged List<ItemResponse> (id, name, price, description), sorted by name ignore-case, then id. Only ItemResponse (new), ShoppingListService.getItems and one controller method changed. The four existing endpoints are untouched. `./mvnw -q verify` runs and the context-load test starts (the exit code was masked by a pipe, so I read the log, not the code).
- api additions only: ItemResponse type and getItems() (GET /api/items). ApiError, the existing functions and the existing types are unchanged. The shapes match the backend records.
- Dependencies: react-router is the only addition. `npx tsc -b` and `npm run lint` are clean.
- Routes: "/" is the lists page and "/lists/:listId" is the detail view. The page is in the URL as ?page=N, 1-based, so it matches "Page X of Y". Invalid values fall back to 1. Cards are CardActionArea links to /lists/:id?page=N. "Back to lists" returns to /?page=N, and the lists screen remounts and reloads on return. Creating a list clears ?page and bumps refreshKey, so it goes to page 1 and reloads once. The task 08 form still lives on the lists page only.
- Detail view: stale-guarded getShoppingList on open, name and description header (description omitted if null), rows with name, "qty x unit price" and line total, a Total row, and prices as two decimals with no currency symbol, calculated in cents (money.ts). Loading spinner, ApiError message (generic 404) and "No items yet" are all present. checked and itemCount are not shown. There is no Retry button.
- Add form: real <form>, so Enter submits. MUI Autocomplete shows "name (price)" and filters as the user types. Quantity is pre-filled with 1. Validation shows "Choose an item" and a whole number >= 1 message. The button and inputs are disabled while sending and the button reads "Adding...". On success it resets (quantity 1, chooser cleared), focuses the chooser and reloads via getShoppingList, with no snackbar. On failure it shows the generic error and keeps the values. The error clears on edit and on resubmit. Catalog failure shows the ApiError message in place of the chooser and disables Quantity and the button.
Not implemented:
- none against the spec.
Not covered:
- No frontend or backend tests (out of scope per the spec). I did not run the app in a browser, so the focus and reset behaviour, the Autocomplete and the router flow are checked by reading only.
- The catalog is fetched once per detail-view mount, so a catalog change in the DB is not seen until the view is reopened (matches "loaded when the detail view opens").
Edge cases:
- If the reload after a successful add fails (network or 500), `error` is set and the whole detail view, including the form, is replaced by the error text. The user cannot retry in place. The spec says nothing about this.
- The form renders only after the list has loaded, so on a list error (for example 404) there is no form and no catalog error shown. Consistent with the spec's "the rest of the detail view still shows".
- Changing :listId without a remount (not reachable from the UI) does not reset `loading`, so the old data would show until the new response arrives. The implementer already noted this.
- Quantity like 1e21 or a huge integer passes the client check (Number.isInteger) and the backend answers 400 or 500, shown as the generic message. This matches the spec's "no upper limit".
- Reload after add shows no spinner and keeps the old rows until the response arrives, so a fast second add may show stale totals briefly. This is a deliberate implementer choice.
- Opening /lists/abc gives listId NaN and the request goes to /shopping-list/NaN, so the user sees a generic 400 or 404 message. Acceptable under "generic error".
- The Back link carries the raw ?page value, so /?page=abc is passed through and the lists screen falls back to page 1. Harmless.
- No dev-server/production fallback to index.html was added or checked for deep links such as /lists/5 on reload. Vite dev handles this, but a production static host would need it. Out of scope for now.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human reviewed the reviewer report and asked to mark gate-2 done, with no fixes or additions. The reviewer edge cases (reload failure after an add replaces the whole detail view and form with the error, no form when the list load fails, /lists/abc requests NaN, no upper limit on quantity, no spinner on reload after an add) are left as they are. The orchestrator ran ./mvnw -q verify in backend/ (exit 0, 47 existing tests pass). No end-to-end run against the servers and no browser check was done by the orchestrator.
