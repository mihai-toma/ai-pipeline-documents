# 02-FE-show-shopping-lists-screen (refined)

Scope: A screen listing all lists.

## Decisions (gate 1, round 1)

**What the screen shows**
- The lists returned by `GET /shopping-list-all` through the existing `getAllShoppingLists(page)` client function. The backend returns active lists only, 10 per page, sorted by name (case-insensitive) then id. There is no filter or sort UI.
- Each list is a row/card showing its name, its description and its item count. A missing (null) description shows nothing. `active` is not shown (every returned list is active). `totalElements` is not shown.
- Rows are not clickable. Opening a list's items is task 04, which adds the navigation.

**Paging**
- Previous/Next controls with a "Page X of Y" label, built on the backend paging (`page`, `totalPages`). The current page is kept in component state, so a reload goes back to page 1 (there is no router yet).
- Previous is disabled on the first page, Next on the last page. The controls stay usable while a page loads and after an error.
- An out-of-range page (lists removed between loads) is handled only by the empty state.

**States**
- Loading: "Loading..." (shown with a progress indicator).
- Error: the `ApiError` message ("Request failed with status N"), as in the task 01 proof. No Retry button.
- Empty: "No shopping lists yet".
- No refresh button and no polling. The screen loads on mount and on page change. Reloading after a create is wired in task 03.
- A response that arrives after the page has changed (stale) is ignored.

**Look**
- Clean modern cards: a centered column, each list as a rounded card with a soft shadow and a hover lift. The name is large, the description muted, the item count a small badge. Light theme, system font, a subtle accent color, and a styled pager at the bottom. The exact component choices and spacing are the implementer's call within this direction.
- Labels are in English.
- Built with MUI (Material UI). This task installs `@mui/material`, `@emotion/react` and `@emotion/styled`, and nothing else new. The "no UI/CSS framework" decision of task 01 is replaced by this one. A small MUI theme (accent color, border radius) is allowed.

**Structure**
- A new component file (for example `frontend/src/ShoppingListsScreen.tsx`) replaces the throwaway proof. `App.tsx` renders it with the "Shopping lists" heading, and the raw JSON proof is removed completely.
- The API client (`frontend/src/api/client.ts`) and the types are reused unchanged. Loading uses `useEffect` and `useState`.

**Out of scope**
- Frontend tests and a test runner, any backend change, docs (written by the doc-writer at the end of the story), creating lists (task 03), opening a list or showing its items (task 04), favorites (tasks 05-07).
