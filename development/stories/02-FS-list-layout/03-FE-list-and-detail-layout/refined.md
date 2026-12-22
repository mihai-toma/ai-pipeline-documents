# 03-FE-list-and-detail-layout (refined)

Scope: Frontend: lists on the left, the chosen list in the middle, and the total price next to the list name.

## Decisions (gate 1, round 1)

**Context**
- Tasks 01 and 02 (this story) made the seed 5 lists with items and added `totalPrice` (a JSON number such as 16.93, 0.00 for an empty list) to `ShoppingListResponse` and `ShoppingListDetailResponse`. This task is `frontend/` only.

**Layout**
- One shared two-column layout serves `/` and `/lists/:listId`. The left column holds the lists, the middle shows the chosen list. There is no third column.
- Left column, top to bottom: the "Shopping lists" title, the create form (react-shopping-list task 03), the Favorite card (react-shopping-list task 07), the list cards, the pager.
- `Container maxWidth="sm"` becomes a wide container (about 1200px). The left column has a fixed width of about 380px and the middle fills the remaining space. The whole page scrolls normally. Below 900px the columns stack: the lists above, the chosen list below.
- English labels. The MUI theme stays (the wider container is the only theme/layout change). No new dependency.

**URL, history and selection**
- The page of lists is always in `?page=N`, also when a list is chosen: `/lists/:listId?page=N`. Clicking a card pushes a history entry, so Back steps through the lists the user opened. Paging keeps the chosen list.
- With no list in the URL, the middle shows only "Select a list". Nothing opens automatically (not the favorite, not the first list).
- Clicking the already-selected card does nothing.
- If the chosen list is not on the current page of the left column, the middle still shows it, nothing is highlighted on the left, and the left column does not jump to the page that contains it.
- A 404 or an invalid id for the chosen list shows the generic error in the middle only, with no redirect. The left column is unaffected. Inactive lists (reached by URL or through the Favorite card) need no special handling.
- After a create (react-shopping-list task 03), the middle keeps the current list (the URL keeps `/lists/:listId`), the page resets to 1, and the new list is not auto-chosen. (The old `setSearchParams({})` that dropped the list from the URL is replaced.)
- Left-column paging behavior stays as it is: an out-of-range page shows the empty state, an invalid page means page 1.
- "Back to lists" is removed with its dead code, and nothing replaces it (no "Close" button).

**Left cards**
- Each card shows: the name with the total price right next to it on the same line (for example "Lidl   22.49"), the description below (nothing if null), then the item-count badge and the star. The card is a link to `/lists/:listId?page=N` (the star stays outside the link area, as in react-shopping-list task 07). It has `aria-current` when it is the chosen list.
- The selected card gets an accent-color border and a light tint. The Favorite card keeps its yellow highlight, so the two stay distinguishable. The favorite appears twice (the Favorite card and its row in the page); both get the selected style when it is the chosen list.

**Middle panel**
- Header: the list name with the total price next to it (a plain number with 2 decimals and no currency symbol, so 0 shows as 0.00), the star, then the description. The items card no longer has its own "Total" row.
- The server `totalPrice` is the only source of totals: the client sum in `ShoppingListDetail.tsx` goes away. `types.ts` gets `totalPrice: number` on both response types. `money.ts` stays for line totals and the item chooser labels.
- Items, the add-item form (react-shopping-list task 04) and the rest of the detail behavior stay.
- Clicking another list clears the middle and shows "Loading..." until the new list arrives (as today). The add-item form resets (empty chooser, Quantity 1) whenever the chosen list changes. The item catalog (`GET /items`) is fetched once while the middle stays mounted, not on every list open.

**Keeping the panels in sync**
- After an item is added in the middle, the left cards (item count and total) and the Favorite card reload silently, and the middle reloads too, with no "Loading..." flash. This needs a shared refresh signal between the panels.
- Marking a favorite from either panel updates both panels silently (the middle reloads when it shows the old or the new favorite). All stars are disabled while any mark runs. A mark error shows only in the panel where it was started.
- Each panel keeps its own independent loading, error and empty states and stale-response guards. Loading text is "Loading..." with a spinner; errors show the `ApiError` message; no Retry button, no snackbar, no polling, no optimistic update.

**Carried over (unchanged)**
- react-shopping-list task 03: after a create the form clears, focus goes to Name, and the left goes to page 1. react-shopping-list task 07: the star is filled and disabled for the favorite.

**Out of scope**
- Any backend change, tests, docs (this is the last task of the story, so the doc-writer documents the whole story afterwards, then the two checkers and gate 3). The component structure is the implementer's call. Accessibility beyond `aria-current` on the chosen card and sensible heading levels.
