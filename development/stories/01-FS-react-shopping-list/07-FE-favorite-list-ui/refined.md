# 07-FE-favorite-list-ui (refined)

Scope: Frontend: mark a favorite and show it.

## Decisions (gate 1, round 1)

**Backend facts this task relies on (not changed)**
- `PUT /shopping-lists/{listId}/favorite`: no body, `200` with `ShoppingListResponse` (with `favorite`). It makes that list the favorite and clears the old one. There is no un-mark.
- `GET /shopping-lists/favorite`: `200` with `ShoppingListDetailResponse` (with items), `404` when no list is the favorite (the state at every startup). An inactive favorite is returned as is. If several lists are flagged, the lowest id.
- `favorite` (boolean) is on `ShoppingListResponse` (create, get-all, mark) and `ShoppingListDetailResponse` (get-one).

**Where the favorite is shown (lists screen)**
- A highlighted "Favorite" card above the paged lists, on every page (not only page 1). It shows the list's name, description (nothing if null) and item count, but not its items. It links to the list the same way the other cards do (`/lists/:id?page=N`). It has a filled star.
- The favorite also stays in the paged list, so it can appear twice. Its row there shows a filled star.
- If there is no favorite (`GET /shopping-lists/favorite` returns `404`, recognized by `ApiError.status === 404`), the section is not shown and no message is shown. Any other error in that section shows the `ApiError` message.
- An inactive favorite is shown in the section as is (the endpoint returns it), even though the active-only list hides it.
- The section has its own loading state, independent of the cards. On the first load it shows nothing until the data is back.

**How a list is marked**
- Every card has a star button in its corner, outside the clickable link area (no button nested in the link). An outline star on a non-favorite card marks it when clicked. The current favorite shows a filled star that is disabled (there is no un-mark).
- The star state comes from the `favorite` flag on each list.
- The detail view (`/lists/:listId`) has the same star button next to the list name: filled and disabled for the favorite, outline and clickable otherwise. After marking, the detail view reloads (without a spinner, like the add-item reload) so the star updates.
- While a mark request runs, all stars are disabled.
- This task installs `@mui/icons-material` (a new dependency) for the star icons. This replaces the "no icons package" decision of task 04.

**After a star is clicked**
- On success, the Favorite section and the current page of cards are refetched. There is no optimistic update. The cards keep their old content during the reload (no "Loading..." replacing them), like the add-item reload.
- A failed mark shows an inline message near the cards: "Request failed with status N". No snackbar.

**Frontend API layer**
- Types: `favorite: boolean` is added to `ShoppingListResponse` and `ShoppingListDetailResponse`.
- New functions: `markFavorite(listId)` (`PUT /api/shopping-lists/{listId}/favorite`) and `getFavoriteList()` (`GET /api/shopping-lists/favorite`).
- `request()` in `frontend/src/api/client.ts` gets a small change so it can send `PUT` (an exception to the "additions only" rule of task 04). Its existing behavior for GET and POST, and `ApiError` (status-only, error bodies not parsed), are unchanged.

**Carried over from earlier tasks (unchanged)**
- English labels, MUI light theme and card look, "Loading..." with a spinner, the `ApiError` message as error text, no Retry button, no snackbar, a stale-response guard on loads, Back reloads the lists screen, no frontend tests, no backend change.

**Out of scope**
- A favorites-only filter, sorting the favorite first, a refresh button, un-marking (the backend has none), any backend change, frontend tests, docs (the doc-writer documents the whole story after this task, the last of the story).
