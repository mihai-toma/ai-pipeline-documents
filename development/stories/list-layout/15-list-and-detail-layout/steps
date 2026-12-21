## 2. Agent A clarity check (round 1)
Status: done

Presumptions for 15-list-and-detail-layout, round 1. Items 1-26 are new questions; the "Carried over" block at the end is for confirmation only.

Routes and URL

1. Presumption: The list page is the same route as the detail today, with the page in the query, so a chosen list in the left column is `/lists/:id?page=N` and with nothing chosen it is `/?page=N`. I would render one layout (left column plus middle) for both routes, so the left column does not remount when a list is chosen. The story says only "the URL stays /lists/:id".
   Question: Is that right: one shared layout for `/` and `/lists/:listId`, the page always in `?page=N`? Or should the page leave the URL when a list is chosen?

2. Presumption: Clicking a left card changes the URL to `/lists/:id?page=<current page>` and is a normal history push (so Back goes to the previously chosen list or to "Select a list"), as the card links work today. Paging (Previous/Next) keeps the chosen list: `/lists/:id?page=N+1`.
   Question: Should Back step through chosen lists (push), or should choosing a list replace the history entry? Should paging keep the chosen list in the middle (my assumption: yes)?

3. Presumption: A list id that is not a number (`/lists/abc`) behaves like the existing detail (`Number('abc')` is NaN, the request fails and the generic error shows). A 404 (unknown list) shows the generic "Request failed with status 404" in the middle only, with no redirect and no "Select a list", as in task 09.
   Question: Confirm the generic error in the middle for 404 and a bad id, with the left column unaffected? Or should an unknown list show something else (for example "Select a list" or a redirect to `/`)?

4. Presumption: The chosen list does not have to be on the current page of the left column (for example after paging, or a link to a list on page 3 opened with `?page=1`). The middle still shows it, and nothing is highlighted on the left. The left column does not jump to the page that contains the chosen list.
   Question: Is that acceptable? Should opening `/lists/:id` without `?page` show page 1 (as today) even if the list is on another page?

5. Presumption: An inactive list can be reached by URL (get-one returns it) and by the Favorite card (get-favorite returns it). It shows in the middle as it does today. It is not in the paged left list, so nothing from the paged list is highlighted, but the Favorite card is.
   Question: Confirm there is no special handling for inactive lists?

Left column

6. Presumption: The left column contains, top to bottom: the "Shopping lists" heading, the create form, the Favorite card (if any), the paged cards, the pager (the same order as today). The "Shopping lists" heading stays at the top of the page (above both columns) or of the left column; the middle header shows the list name (today an h1 `h3`, now probably a smaller heading because the page already has the h1).
   Question: Where does the "Shopping lists" page title go (above both columns, or at the top of the left column)? Is the order create form / Favorite card / cards / pager right? Does the create form stay a full card there?

7. Presumption: Each left card keeps showing the name, the description (nothing if null), the item count badge and the star, and now also the total price next to the name. The card stays one link (`CardActionArea`) with the star outside the link, the Favorite label ("Favorite" overline) and the highlighted look stay.
   Question: Confirm the content of a card? Where exactly is the total "next to the name" (right of the name on the same line, under the name, beside the item count badge)? Does the total sit before or after the item count badge?

8. Presumption: The selected list is highlighted in the left column with a visible state that is different from the Favorite highlight (which is a yellow border and background today). For example a primary-color border or a light primary background, plus `aria-current`. If the selected list is also the favorite, the favorite look wins or both show (I would show both: favorite background, primary border).
   Question: How should the chosen list look on the left (border, background, color)? What if it is the favorite? If the favorite is shown twice (Favorite card and its row in the page), do both get the selected look, or only one?

9. Presumption: Clicking the already-selected card does nothing new (same URL, no reload, no history entry). It does not un-select the list.
   Question: Confirm? Or should it un-select and return to "Select a list"?

10. Presumption: The left column is a fixed width (for example 360-400 px) and scrolls on its own when the cards exceed the screen height (sticky or its own scroll area), and the middle takes the rest. Or the whole page scrolls and the columns are as tall as their content.
   Question: What widths do you want (fixed left and flexible middle, or a Grid split such as 4/8)? Does the left column scroll independently of the middle, or does the whole page scroll? What max page width replaces the current `Container maxWidth="sm"` (`md`, `lg`, `xl`, full width)?

11. Presumption: There is a narrow-screen rule. Below some breakpoint the two columns stack (left on top, middle below) and nothing is hidden. On a phone this means the left column is above the chosen list.
   Question: What should happen on narrow screens: stack (left over middle), show only one at a time (list or detail, like today), or ignore mobile for now? Which breakpoint?

"Select a list" and automatic selection

12. Presumption: With no list in the URL (`/` or `/?page=N`) the middle shows only the text "Select a list" (muted, centered, perhaps in a card). Nothing is opened automatically, not the favorite and not the first list. After page load the middle stays empty until the user clicks.
   Question: Confirm that nothing opens automatically? Should the favorite (if there is one) or the first list of the page open by default? Should "Select a list" show also while the left column is loading or failed to load?

13. Presumption: After creating a list (existing behavior: form clears, the left goes to page 1 and reloads) the chosen list in the middle stays as it was and the URL keeps `/lists/:id`, with only the page parameter reset to 1 (today `setSearchParams({})` would drop everything). The newly created list is not chosen automatically.
   Question: After create, should the middle keep the current list, show "Select a list", or open the new list? Should the page go to `?page=1` or without parameter, and keep `/lists/:id`?

The middle panel

14. Presumption: The middle shows, top to bottom: the header (list name, the star, the total price, the description), the items card (rows with `quantity x price` and line total, "No items yet" when empty), and the add-item form. The "Total" row at the bottom of the items card either stays or is removed because the total is now in the header.
   Question: Does the "Total" row in the items card stay (duplicate of the header total), or is it removed, since the header now shows the total? Is the middle header layout name + star + total on one line with the description under it? Is the item count shown in the middle?

15. Presumption: The totals are formatted as today: a plain number with 2 decimals, no currency symbol (for example `16.93`, `0.00`), with no label or with a small "Total" label? The story says only "the total price next to the list name".
   Question: Should the total next to the name have a label ("Total 16.93") or just the number (16.93)? Any currency symbol (still none, as the backend has none)?

16. Presumption: The total comes from the server field `totalPrice` (task 14) everywhere: in the left cards, the Favorite card and the middle header. `types.ts` gets `totalPrice: number` on `ShoppingListResponse` and `ShoppingListDetailResponse`, formatted with `toFixed(2)`. The detail view no longer sums the lines itself, so the `Total` row (if kept) and the header read the same server value. `money.ts` stays for the line totals (`toCents`, `formatCents`) and for the add-item chooser labels; I would reuse `formatCents(toCents(totalPrice))` or add a small formatter.
   Question: Confirm the server `totalPrice` is the only source of the totals (no client sum left)? Keep `money.ts` as it is, and format the total as `formatCents(toCents(totalPrice))`, or add a separate formatter? The line totals stay computed in the UI?

Keeping the two panels in sync

17. Presumption: After an item is added in the middle, the middle reloads silently as today, and the left column also reloads silently (without "Loading...") so that the card's item count and total are fresh. This means the left column refetches the current page and the Favorite card when an item is added, which needs a shared refresh signal between the two panels (for example a key kept in the parent layout, like `refreshKey` for create today).
   Question: Confirm that the left cards refresh after add-item (count and total)? Silent reload (cards keep their content) like after a mark? Should the Favorite card refresh too (it shows a total and a count)?

18. Presumption: After marking a favorite from a left star, the left column reloads as today (Favorite card and current page, silent), and the middle also reloads silently if the marked list is the chosen one (or always) so its star becomes filled. After marking from the middle star, the middle reloads as today and the left reloads too (Favorite card and page). Both panels keep one in-flight "marking" state so all stars are disabled while a mark runs (today the stars are disabled per screen; now there are two panels).
   Question: Confirm that a mark in either panel updates both panels, and that all stars (left and middle) are disabled while any mark request runs? Where does the mark error show (near the cards on the left, under the header in the middle, or both)? The old favorite loses its star on the next refetch; is the middle reloaded also when the old favorite is the chosen list?

19. Presumption: The mark error and the create-form error keep their current places. A failed mark started from the left shows on the left only, and one started from the middle shows under the middle header only.
   Question: Confirm?

States of each panel

20. Presumption: Each panel has its own loading, error and empty states, independent of the other: the left keeps "Loading...", the error message and "No shopping lists yet"; the middle keeps "Loading..." with a spinner (the first time a list is opened, and when switching to another list, the middle shows "Loading..." instead of the old list) and the generic error. Silent reloads (after add-item or mark) keep the content with no spinner. A response for a list that is no longer chosen is ignored (stale guard, as `[listId, reloadKey]` does today).
   Question: When the user clicks another list, should the middle show "Loading..." and clear the old list at once (as today) or keep the old list until the new one arrives? Confirm the stale guards and independent states?

21. Presumption: The add-item catalog (`GET /items`) is loaded once when the middle opens (a list is chosen) and is not reloaded when another list is chosen, because it lives in the part of the page that stays mounted (today it reloads on each detail view because the detail view is remounted). The add-item form resets (item chooser, quantity, error message) when another list is chosen, so a half-filled form does not carry over to a different list.
   Question: Should the add-item form reset when the chosen list changes? Should the catalog be fetched once per page load or once each time a list is opened (as today)?

Removals and scope

22. Presumption: The "Back to lists" button is removed with its dead code: the `Link` import, the `page` parameter read in `ShoppingListDetail` and the `Button`. `/lists/:id` pages no longer link back to `/`. The left cards link keeps the `?page=N` in the URL.
   Question: Confirm that nothing else replaces the Back button (no "close" button in the middle to go back to "Select a list")?

23. Presumption: Component structure is the implementer's call (for example a new layout component in `App.tsx` that owns the shared refresh state, `ShoppingListsScreen` as the left column, `ShoppingListDetail` as the middle), with the existing files kept and no new dependency. The same MUI theme and card look are kept.
   Question: Confirm the structure is left to the implementer, with no new dependency and the same theme? Is a theme change allowed (for example a wider `Container`)?

24. Presumption: The accessibility basics are kept: the page has one h1 (the page title), the middle list name is an h2, the left cards are links with `aria-current="page"` on the chosen one, and the star buttons keep their labels.
   Question: Confirm the heading levels (page title h1, list names h2, middle name h2 or h1)?

25. Presumption: Scope is `frontend/` only: no backend change, no frontend tests and no test runner, and the docs (`docs/frontend.md`: routes table, mermaid diagram, "Detail view", "Lists screen" and "Known limits" sections, and the lines in `docs/shopping-list-model.md` about the UI calculating the total) are written by the doc-writer at the end of the story, which is this task (the last one, 15), so the doc-writer, the two checkers and gate 3 run after it.
   Question: Confirm the scope and that this is the last task of the story, with docs after it?

26. Presumption: The page-load behavior with an out-of-range `?page=N` (empty state) and an invalid `page` (page 1) stays as it is on the left, with the middle independent of it.
   Question: Confirm there is no change to paging beyond keeping the chosen list in the URL?

Carried over (confirm, do not re-decide)

- Carried over from task 12: the star is filled and disabled for the favorite (no un-mark), and all stars are disabled while a mark runs. Confirm it holds across both panels (see item 18).
- Carried over from tasks 07-09: English labels, "Loading..." with a spinner, the `ApiError` message as the error text, no Retry button, no snackbar, no polling, no refresh button, no optimistic update, the create response is not inserted locally. Confirm they all stay.
- Carried over from task 08: after a create, the form clears and focus returns to Name, and the left goes to page 1 (the part about the middle is item 13).
- Carried over from task 14: the total is a JSON number with 2 decimals (`0.00` for an empty list, which JSON delivers as `0`), so the UI must format with `toFixed(2)`: `0` shows as `0.00`. Confirm.

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 26 presumptions with the recommended defaults: one shared layout for / and /lists/:id with ?page=N always in the URL, Back steps through lists, nothing opens automatically, a 404 shows the generic error in the middle only; left column order title, create form, Favorite card, cards, pager with the total beside the name and the selected card tinted; wide container, left about 380px, stack below 900px, whole page scrolls; middle header with the name and server totalPrice, no separate Total row, money.ts stays for line totals; add-item and star clicks refresh both panels silently; Loading and cleared old list on a new selection, catalog fetched once, add form reset on a new list; scope frontend only. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed (all in frontend/src, backend untouched, no new dependency):
- api/types.ts: added `totalPrice: number` to ShoppingListResponse and ShoppingListDetailResponse.
- sync.ts (new): the shared refresh signal type `Sync { n, markedId? }`; a new object means "reload silently".
- App.tsx: one shared layout route (`ListsPage`) serves `/` and `/lists/:listId` as a CSS grid, 380px left column plus fluid middle, stacked below 900px (md). Container is `maxWidth="lg"` (1200px). Left column: "Shopping lists" h1, create form, ShoppingListsScreen. Middle: ShoppingListDetail. ListsPage owns refreshKey (create), `sync` (item added / favorite marked), `marking` (one mark at a time, all stars disabled) and the `mark(id)` function (rejects on failure so the starting panel shows the error). After a create it calls `setSearchParams({}, {replace:true})`, which drops only `?page` and keeps `/lists/:listId`, then bumps refreshKey (page 1, chosen list kept, new list not chosen).
- ShoppingListsScreen.tsx: cards show name + total price (formatCents) on one line, description, item-count chip; star stays outside the link area. Card link has `aria-current="page"` when chosen and the click is a no-op (preventDefault) when already chosen. Selected style (primary border + light tint) applies to both the Favorite card and its row in the page; Favorite keeps its yellow when not chosen. Own internal reloadKey/marking state removed; the page and favorite fetches reload silently on the `sync` prop. Mark errors stay local to this panel. Paging keeps the path via setSearchParams({page}).
- ShoppingListDetail.tsx: now the middle panel. Outer component renders "Select a list" with no id, owns the item catalog (`GET /items` once while mounted) and renders `ListContent key={listId}`, so changing the list remounts it: "Loading..." again, form reset (empty chooser, Quantity 1), local mark error cleared, stale guard via effect cleanup. Header = name, total price (2 decimals, no currency), star, description. "Back to lists" and the client-side sum and the "Total" row removed. Item add calls onItemAdded -> sync bump -> left reloads and the middle reloads silently. For a favorite mark the middle reloads only if it currently shows the old favorite (`data.favorite`) or the newly marked list (`data.id === markedId`). 404 or invalid id shows the ApiError message in the middle only, no redirect.
- `npx tsc -b` and `npm run lint` pass.

Not done / notes:
- No tests written or run, no browser check of the layout (visual spacing and the 900px stacking are unverified).
- The catalog is fetched when the page loads even if no list is chosen (the middle panel is mounted then); it is still fetched only once.
- The middle's silent reload relies on `data` at the time of the signal; if the middle is still loading its first response when a sync arrives, the already-running fetch is used as is.
- Invalid id (e.g. /lists/abc) is sent to the backend as `NaN` as before and shows its ApiError message; no client-side id check.

## 6. Gate 2: your decision (round 1)
Status: done

Round 1. The human asked twice to mark gate-2 done, the second time after being told the reviewer (step 5, round 1) had not reported yet. So gate-2 is recorded BEFORE the review report exists: the reviewer was still running and its section may be added after this one. The implementer reported tsc and lint clean; the layout was not viewed in a browser by anyone. No fixes or additions requested. If the reviewer report later shows a problem, the human decides whether to fix it.

## 5. Agent C review (round 1)
Status: done

Implemented:
- Shared layout for "/" and "/lists/:listId" (ListsPage in App.tsx, one layout route so the left column and the catalog do not remount). Container lg, grid "380px minmax(0,1fr)" from md (900px), 1 column below. Whole page scrolls.
- Left column order: h1 "Shopping lists", create form, Favorite card, cards, pager. Card: name + total (formatCents(toCents(totalPrice))) on one row, description, item-count chip, star outside the CardActionArea link to /lists/:id?page=N. aria-current="page" and the selected style (primary border + tint, overrides the yellow) on both the Favorite card and its row in the page. Click on the selected card is preventDefault (react-router Link skips navigation, no history entry).
- Middle: "Select a list" for no id, no auto-selection. Header = name, server totalPrice (toFixed(2), 0 shows 0.00, no symbol), star, description; mark error under the header. "Back to lists", client sum and Total row are gone; no dead code or unused imports (tsc and lint clean). money.ts is still used for line totals, chooser labels (AddItemForm) and the totals.
- Catalog (GET /items) fetched once in the outer ShoppingListDetail (stays mounted); ListContent key={listId} gives Loading... on a new list, a reset add form, a cleared local mark error and a stale guard per mount.
- Sync: one Sync {n, markedId} object. Add-item bumps it: left page, Favorite card and middle reload silently (no spinner: loading is only set on page/refreshKey change). Mark: ListsPage.mark sets marking for the whole page (all stars disabled), rejects on failure so only the starting panel shows its error; marking resets in finally. Middle reload rule (markedId undefined || data.favorite || data.id === markedId) is correct for a normal flow: data.favorite true means it shows the old favorite, data.id match means the new one.
- 404 / invalid id: middle shows the ApiError message only; left untouched; no redirect. ?page: Math.max(parseInt||1,1)-1, so ?page=0, ?page=abc, ?page=-3 give page 1; paging uses setSearchParams({page}) which keeps the pathname (chosen list stays); cards link with page+1.
- Create: setSearchParams({}, {replace:true}) is a search-only navigation, so react-router resolves "?" against the current pathname (/lists/:id kept, only ?page dropped), then refreshKey bump reloads page 1 (render-time adjust shows Loading...). Form behavior (clear, focus Name, error handling) is untouched; AddShoppingListForm only receives onCreated as before.
- types.ts: totalPrice: number on both response types; matches backend ShoppingListResponse / ShoppingListDetailResponse. Verified live on a backend I started on 8081 from the current source: /shopping-list-all and /shopping-list/1 return totalPrice (16.93 for list 1).
- No new dependency (package.json: react, react-dom, MUI, icons, emotion, react-router). backend/ untouched by task 15: no backend file is newer than the task 15 refined file (latest backend change 17:41, task 15 work 18:44+); the modified backend files are tasks 13/14.
- npx tsc -b: exit 0, no output. npm run lint: exit 0, no warnings.

Not implemented:
- none against the spec.

Not covered:
- The visual result (spacing, 900px stacking, sticky behavior) and all runtime flows (select, page, create, add item, mark, Back) were not clicked through: no browser, no tests (out of scope).
- The backend already listening on 8080 (pid 18988, not mine) is a stale build: through the Vite proxy /api/shopping-list-all and /api/shopping-list/1 return NO totalPrice. With it the UI shows "NaN" for every total (formatCents(toCents(undefined))). Restart the backend from current source before gate 2. Vite on 5173 (pid 2500, not mine) serves the changed App/ShoppingListsScreen/ShoppingListDetail (they contain the sync code, no "Back to lists"). Started and stopped only my own backend on 8081; 8081 is free, 8080 and 5173 were left as I found them.
- Heading levels: left card names are h3 under the h1 with no h2 on the left (middle is h2). Minor, spec only asks for sensible levels.

Edge cases:
- Left page error is never cleared by a successful silent reload: the page effect success does setData/setLoading but not setError(undefined); error is reset only on a page/refreshKey change. If a sync reload (add item, mark) fails once, the left shows the error until the page changes or a list is created, even after later successful syncs. The middle clears its error on success. Low severity, no Retry by spec.
- Sync during the middle's first load with a mark (markedId set): data is still undefined so the rule does not reload; the in-flight request is used as is. If that request started before the mark finished and the list is the old favorite or the marked one, its star can be stale until the next sync. For add-item syncs (markedId undefined) the effect restarts correctly. Narrow race.
- Catalog error is permanent for the page life (fetched once, no retry); before, reopening a list retried. Follows the spec ("fetched once"); the add form then shows the catalog error for every list. Also the catalog is fetched at page load even with no list chosen (implementer noted).
- Rapid list switching is safe: each list is its own mounted ListContent with its own stale flag; a sync that arrives after the switch only affects the new mount (seenSync starts from the current sync).
- A failed silent reload in the middle replaces the whole panel (header, items and add form) with the error text; same as before, no retry.
- /lists/abc: selectedId NaN, no card selected, request goes to /shopping-list/NaN, backend answers 400, shows "Request failed with status 400" in the middle. /lists/9999 gives 404 message. /lists/ (empty id) matches no route and renders nothing (pre-existing).
- Create from page 3 while a list is open: the router navigation is a transition while refreshKey is urgent, so two left fetches may start (old page, then page 1); the stale guard drops the first. No visible bug.
- Mark failing: marking resets in finally and no sync is sent, so no panel reloads and all stars are re-enabled; the error shows only where it started.

## 6. Gate 2: your decision (round 2)
Status: change requested

Round 2. The human read the reviewer report (which arrived after gate-2 round 1 was written done) and asked for one fix: edge case 1. In ShoppingListsScreen.tsx the page effect never clears the error on a successful load, so if a silent sync reload fails once, the left column keeps showing the error until the page changes or a list is created, even after later successful reloads. Fix: clear the error when a load succeeds (the middle panel already does this). Nothing else changes: the other edge cases (the narrow race in the middle, the permanent catalog error, heading levels) are left as they are.

## 4. Agent B implement (round 3)
Status: done

Files changed: frontend/src/ShoppingListsScreen.tsx

What I did: in the page-loading effect, the success handler now calls setError(undefined) (same approach as ShoppingListDetail.tsx). A failed silent sync reload no longer leaves the left column stuck on the error after a later successful load.

Favorite card load: it already clears its error on success (setFavoriteError(undefined)), and a 404 still maps to "no favorite" with no error, so no change was needed.

Checks: `npx tsc -b` passes, `npm run lint` (oxlint) reports nothing. No tests written. Other reviewer edge cases, backend/ and the spec untouched.

## 6. Gate 2: your decision (round 3)
Status: approved

Round 3. The human asked to mark gate-2 done after the one requested fix. The implementer (round 3) added setError(undefined) in the success handler of the page load in ShoppingListsScreen.tsx, the same approach as ShoppingListDetail.tsx; the Favorite card needed no change. The orchestrator checked the changed line and ran npx tsc -b and npm run lint in frontend/ (both exit 0). The reviewer did not run again after the fix. Left as they are: the other reviewer edge cases (the narrow race in the middle, the permanent catalog error, heading levels, the unclicked layout). Note for the human: a backend on port 8080 (pid 18988) is an old build without totalPrice; restart it before looking at the UI.

## 7. doc-writer drafts docs (round 1)
Status: done

docs/shopping-list-model.md
  - Intro list notes under "shopping_list": the "UI calculates the total / no list price" statement replaced by a pointer to the computed `totalPrice`.
  - Seed data: 20 lists replaced by the 5 lists (Aldi has a NULL description), 20 catalog items, 20 seeded unchecked lines (looked up by name), table with item counts and totals per list, one page at startup.
  - Startup flow diagram: "20 lists, 20 items" now "5 lists, 20 items, 20 lines".
  - Responses: `totalPrice` added to `ShoppingListResponse` (meaning, 2 decimals, 0.00 for empty, computed on read: one grouped query for get-all and mark-favorite, 0.00 on create, summed lines for get-one and get-favorite, add-item and GET /items have none).
  - Get-one `ShoppingListDetailResponse` table: `totalPrice` row; the "No totals: the UI calculates them" line reversed (no per-line total, the UI multiplies price and quantity).
  - Integration tests: GetAll count 10 to 11, new `TotalPriceIntegrationTest` row (7), note on what it covers, the seed-dependence note (5 lists, startup-state test, extra lists in paging and sort tests), the "no tests for mark-favorite and get-favorite" note narrowed.
  - Layers: service fills `totalPrice`; repository gets `sumTotalPriceByShoppingListIdIn`.

docs/frontend.md
  - Stack: look line (container about 1200px).
  - Screens and routes: rewritten as one two-column layout for `/` and `/lists/:listId?page=N` (380px left column, stacks below 900px); Mermaid component diagram updated (ListsPage with the form, the left screen, the middle ShoppingListDetail and ListContent).
  - Lists screen (left column): order of the column, `?page=N` and links, total beside the name, chosen-card style and `aria-current`, no jump to the chosen list's page; removed "opening a list and coming back reloads the screen".
  - Create form: the chosen list stays open and the new list is not chosen.
  - Detail view renamed "Chosen list (middle)": "Select a list" empty state, header with server total, 404 in the middle only, loading and form reset on change, no "Total" row or client sum, "Back to lists" removed.
  - Add-item form: catalog fetched once by the middle panel, both panels reload after a success.
  - New section "Keeping the panels in sync": shared signal, silent reloads, mark reloads the middle only when it shows the old or new favorite.
  - Favorite: left column wording, star in the middle header, all stars disabled during a mark, errors only in the panel that started the mark; mark sequence diagram updated for the shared signal.
  - Known limits: reworded for the shared signal and the per-panel mark message.

docs/changelog.md
  - New top entry:
    ## 2026-12-17: list-layout (tasks 13-15)
    What changed: The seed is now 5 lists with items (Grandma's list, Mother, Lidl, Kaufland, Aldi), and every list response carries a server-computed `totalPrice`, so the UI no longer sums the items. The frontend shows the lists on the left and the chosen list in the middle, with the total next to each list name.
    Docs updated: docs/frontend.md, docs/shopping-list-model.md
    Task: development/stories/list-layout

Note: the brief said 19 seeded lines; data.sql has 20 (5+4+4+4+3, by list), and the docs say 20.

## 8. bloat-checker (round 1)
Status: done

Bloat check, story list-layout (tasks 13-15), round 1. Scope: the parts of docs/frontend.md, docs/shopping-list-model.md and docs/changelog.md changed by this story. The changelog entry is clean. The two diagrams have one minor point (finding 8).

1. docs/shopping-list-model.md, "Entities" (shopping_list note) and "Responses"
   Kind: redundant summary
   Cut: The same fact is stated twice: "computed on read from its lines (see Responses)" and "The total is computed on every read: there is no column for it". Keep the "Responses" sentence. In the note, shorten to "The list has no stored price; see `totalPrice` in [Responses](#responses)." and drop "The API returns no other list price."

2. docs/shopping-list-model.md, "Layers" (`ShoppingListItemRepository` bullet)
   Kind: redundant summary
   Cut: The parenthetical "(a list with no lines is missing from its result and gets `0.00`)" and the "one grouped query for the totals of several lists" explanation repeat the "Responses" paragraph (grouped query, `0.00` for lists with no lines). Keep the explanation in "Responses". In "Layers" write only "`sumTotalPriceByShoppingListIdIn` for the totals".

3. docs/shopping-list-model.md, "Seed data"
   Kind: filler
   Cut: "At startup there is one page of lists (page size 10)." It follows from 5 lists and the page size stated in the Get-all section. Also cut "The catalog has one price per item, so the shops share prices.", which is an aside and not needed for the seed.

4. docs/shopping-list-model.md, "Integration tests" (`TotalPriceIntegrationTest` bullet)
   Kind: redundant summary
   Cut: The bullet lists every case again in one long sentence ("covers the seed totals, an empty list (...), a quantity above 1, checked lines, ..."). Several of these are already in the "Responses" rules (empty list is 0.00, checked lines are included, inactive lists get a total). Shorten to "`TotalPriceIntegrationTest` covers the totals in every list response, including add-item and the empty, inactive and checked-line cases."

5. docs/frontend.md, "Add-item form" (success bullet), "Favorite" (sequence diagram note) and "Keeping the panels in sync"
   Kind: redundant summary
   Cut: "On success both panels reload without a spinner" in the add-item bullet, and the diagram note "shared signal, both panels reload without a spinner", both repeat the "Keeping the panels in sync" section. Keep that section. In the add-item bullet say "On success the panels reload (see Keeping the panels in sync)". Keep the diagram note short, for example "shared signal reloads both panels".

6. docs/frontend.md, "Screens and routes" (the sentence under the component diagram)
   Kind: redundant summary
   Cut: "`ListsPage` holds the state shared by the two panels: the refresh signal (`sync.ts`), the 'a mark is running' flag and the `mark` call." Then the "Keeping the panels in sync" section says again that the signal is "held by `ListsPage`". Keep one: leave the sentence under the diagram and drop "(`sync.ts`, held by `ListsPage`)" from the sync section, or drop the whole sentence under the diagram and keep only the link.

7. docs/frontend.md, "Lists screen (left column)" (card bullet) and "Create form" / "Chosen list (middle)"
   Kind: redundant summary
   Cut: Three small repeats.
   - "(after a create the `page` parameter is dropped, which means page 1)" repeats the Create form bullet "goes to page 1 and reloads". Cut it from the card bullet.
   - "(2 decimals, no currency symbol)" in the card bullet repeats "Prices are plain numbers with two decimals and no currency symbol" in the chosen-list section. State it once, in the chosen-list bullet, and say "plain, as in the chosen list" or nothing in the card bullet.
   - "A response that arrives after the page changed is ignored" (left column) and "ignores stale responses" (sync section) cover the same point. Keep the sync-section sentence and cut the one in the states bullet.

8. docs/frontend.md, component diagram (Screens and routes)
   Kind: diagram clutter
   Cut: Node `ListContent` (`SD --> LCT`) is never mentioned in the text. Remove it and link `SD` directly to `FS` and `AIF` (`SD --> FS`, `SD --> AIF`). The flow the doc describes stays the same. The other nodes and the mark sequence diagram carry meaning, so keep them.

9. docs/frontend.md, "Chosen list (middle)" (last bullet)
   Kind: filler
   Cut: "There is no 'Back to lists': the lists stay visible in the left column." It describes something that does not exist. The layout section already says the lists stay visible. Cut the whole sentence and keep "An empty list shows 'No items yet'."

## 8. claim-checker (round 1)
Status: done

Claim check, story list-layout (tasks 13-15), round 1.

Findings (doc problems):

1. docs/frontend.md, "Chosen list (middle)", second bullet
   Problem: contradicted
   Detail: "An unknown or invalid list shows the generic error (status 404)". Only an unknown or non-positive id gives 404. An invalid id such as /lists/abc goes through Number('abc') = NaN in App.tsx / ShoppingListDetail.tsx, so the client calls GET /shopping-list/NaN and the backend answers 400 (type mismatch on the Long path variable; docs/shopping-list-model.md itself says non-numeric ids give 400 for mark-favorite, and the same binding applies to get-one). The generic message then reads "Request failed with status 400". The spec (task 15 refined) says only "A 404 or an invalid id ... shows the generic error", with no status. Fix wording: "(status 404 for an unknown id, 400 for a non-numeric one)".

2. docs/frontend.md, "Screens and routes", paragraph under the Mermaid diagram
   Problem: unsupported (incomplete, minor)
   Detail: "ListsPage holds the state shared by the two panels: the refresh signal, the 'a mark is running' flag and the mark call." App.tsx also keeps a third state, refreshKey (bumped by a create so the left column reloads), and it is left-only, not shared. Nothing in the doc is false about the three named items; this is only an omission. Also in docs/shopping-list-model.md, "Get-favorite endpoint": the table starts on the line right after the paragraph with no blank line, so many Markdown renderers will not render it as a table (formatting, not a claim).

Everything else in the scope checked out against refined and the code (see the verified list at the end).

Point 1: seed line count (settled)
- backend/src/main/resources/data.sql has 20 shopping_list_item rows: Grandma's list 5, Mother 4, Lidl 4, Kaufland 4, Aldi 3 (5+4+4+4+3 = 20). The doc's 20 is right. The task 13 implementer report of "19 rows" was a miscount (the refined table itself lists 5+4+4+4+3 items). No doc change needed; the steps entry of task 13 is the one that is off.
- Totals recomputed from the catalog prices and quantities in data.sql: Grandma's 2x1.29 + 1.99 + 3.49 + 2.89 + 2x2.99 = 16.93; Mother 2.60 + 2x1.99 + 2x1.35 + 2.15 = 11.43; Lidl 3x1.45 + 2x3.10 + 4.99 + 6.95 = 22.49; Kaufland 2x5.99 + 3.25 + 2x1.20 + 2.49 = 20.12; Aldi 4.75 + 3.79 + 2x1.89 = 12.32. All five match the doc table, the refined table and the tests.
- Also verified: the item counts per list in the doc table (5/4/4/4/3), Aldi is the only NULL description, all lists active, favorite not set, 20 catalog items with prices 1.20 to 6.95 and 8 NULL descriptions, startup page of 5 lists with page size 10, diagram text "5 lists, 20 items, 20 lines".

Point 2: the URL (settled; doc matches code, code differs a little from spec)
What the code does (App.tsx ListsPage, ShoppingListsScreen.tsx, ShoppingListDetail.tsx):
- First load of `/`: the URL stays `/` (no `?page`). page = 0 is derived from the missing parameter. The cards already link to `/lists/:id?page=1`.
- Click on a card: pushes `/lists/:id?page=N` (N = current page + 1). The selected card swallows the click (preventDefault), so no history entry.
- Click on Next or Previous: setSearchParams({page: N}) on the current path, so `/?page=2` with no list, or `/lists/:id?page=2` with a list (the chosen list is kept). It pushes a history entry.
- After a create: onCreated calls setSearchParams({}, {replace: true}) and bumps refreshKey. The path stays (the chosen list stays) and the `page` parameter is dropped, so `/lists/5?page=3` becomes `/lists/5` and `/?page=3` becomes `/`. The left column reloads page 1. The new list is not chosen.
- ShoppingListDetail only reads the :listId path parameter; the middle never touches `page`.
Doc versus code: docs/frontend.md matches (routes table `/` or `/?page=N`; card links carry `?page=N`; "after a create the page parameter is dropped, which means page 1"; Back returns to the page left; paging keeps the chosen list; selected card click does nothing, others push).
Code versus spec (for the human, not a doc error): task 15 refined says "The page of lists is always in `?page=N`, also when a list is chosen: `/lists/:listId?page=N`". In the code the URL carries `?page=N` only after a card click or a Next/Previous click. It is missing on the first load of `/`, and after a create the chosen list's URL has no `?page` (`/lists/5`, not `/lists/5?page=1`). The same spec bullet list says after a create "the page resets to 1", so dropping the parameter is one reading, but "always" is not literally met. The doc describes the real behaviour, so the doc is not at fault. The human may want either to accept this or to ask for `?page=1` after a create.
Second code-versus-spec note: task 15 refined says "The Favorite card keeps its yellow highlight, so the two stay distinguishable" and the favorite also gets the selected style when chosen. In ShoppingListsScreen.tsx the `selected` style spreads after `highlighted`, so a chosen favorite card loses the yellow border and tint (primary border and tint replace them); only the "Favorite" overline and the filled star mark it. The doc says "both its Favorite card and its row get this style" which matches the code, so the doc is fine.

Other checks, all supported
- totalPrice: field on ShoppingListResponse and ShoppingListDetailResponse (all five responses), BigDecimal, 0.00 for empty (ZERO_PRICE), checked lines counted, inactive lists get one, create returns 0.00, get-all and mark-favorite use one grouped query (sumTotalPriceByShoppingListIdIn, missing list gets 0.00), get-one and get-favorite sum the loaded lines (toDetailResponse), add-item response and GET /items have none. Endpoint count seven is right. Layers text matches the service and repositories.
- Tests (counted from the classes, nothing run): Create 7, GetAll 11, AddItem 16, GetShoppingList 13, TotalPrice 7 (total 54). TotalPriceIntegrationTest has 7 tests and they cover exactly what the doc lists (seed totals, empty 0.00 in get-one/get-all/create/mark-favorite, quantity above 1, checked lines, inactive list, per-list totals on a page, add-item and merged quantities, mark-favorite and get-favorite). GetAll startup-state test asserts 5 lists, order, item counts and totals. Paging and sort tests add extra lists (addExtraLists). No test references GET /items; favorite endpoints appear only in TotalPriceIntegrationTest. ControllerIntegrationTestBase is @Transactional. The changelog gives no test count, so no mismatch there.
- Layout and UI: container maxWidth lg (1200px), grid 380px left column, md breakpoint (900px) stacks, one ListsPage for both routes (layout route, no remount), left column order (title, form, Favorite card, cards, pager), total shown next to the name with 2 decimals and no currency symbol, aria-current on the chosen card, "Select a list" when no id, loading cleared and form reset through key={listId}, catalog fetched once in ShoppingListDetail, silent reloads on the sync signal in both panels, mark reloads the middle only for the old or new favorite, stars disabled while marking, per-panel mark errors, sequence diagram order, Known limits (favorite fetched on [sync] only, marking flag cleared in finally, mark message kept until the next mark), Mermaid component diagram matches the component tree.
- Total handling: no claim says the UI calculates the list total; the doc says the total is the server's and that the UI multiplies only price and quantity per line (code does exactly that in ShoppingListDetail.tsx). "Back to lists" appears only in the sentence "There is no 'Back to lists'" and nowhere in frontend/src.
- Changelog entry: 5 seed lists with those names, server-computed totalPrice, lists left and chosen list middle, total next to the list name are all supported. The second (react-shopping-list) entry is also supported (GET /items, favorite flag, two favorite endpoints, backend/ move). "so the UI no longer sums the items" is true for the list total; the UI still multiplies line price x quantity, which the doc says.
- missing: every requirement in the three refined files is covered by the docs (seed, descriptions, totals, tests note, totalPrice rules and efficiency, layout, URL/history/selection, left cards, middle panel, sync, carried-over create and star behaviour, "Back to lists" removed).

## 9. Gate 3: your review (round 1)
Status: change requested

Round 1. The human agreed to the orchestrator suggestion and sent the docs back for these changes only; everything else is accepted as it is.

Must fix (claim-checker):
1. docs/frontend.md, Chosen list (middle), second bullet: an unknown or invalid list does not always give 404. An unknown id gives 404, a non-numeric id such as /lists/abc calls /shopping-list/NaN and the backend answers 400. Write it that way: the generic error shows "Request failed with status 404" or "Request failed with status 400" respectively.
2. docs/shopping-list-model.md, Get-favorite endpoint: put a blank line between the paragraph and the table so it renders as a table.

Also fix (bloat-checker items 1-5 and 9):
3. docs/shopping-list-model.md: the "computed on read" fact is stated twice (shopping_list note and Responses): keep the Responses sentence, shorten the note to a pointer, and drop "The API returns no other list price."
4. docs/shopping-list-model.md, Layers, ShoppingListItemRepository bullet: cut it down to the method name and its purpose (the grouped query and 0.00 explanation repeats Responses).
5. docs/shopping-list-model.md, Seed data: cut "At startup there is one page of lists (page size 10)." and "The catalog has one price per item, so the shops share prices."
6. docs/shopping-list-model.md, Integration tests, TotalPriceIntegrationTest bullet: shorten the long case list to one line.
7. docs/frontend.md: "both panels reload without a spinner" is stated three times (Add-item success bullet, the Favorite sequence diagram note, Keeping the panels in sync): keep it in the sync section and shorten the other two.
8. docs/frontend.md, Chosen list, last bullet: cut "There is no Back to lists: the lists stay visible in the left column." (it describes something that does not exist and the layout section already says the lists stay visible).

Not requested (leave as they are): claim item 2 (the ListsPage / refreshKey wording), bloat items 6, 7 and 8 (ListsPage description repeat, the three small repeats in the left column, create form and states sections, the ListContent node in the diagram). The two code-versus-spec differences (the page not always in the URL, a chosen favorite losing its yellow) are accepted as they are: the docs match the code. The bloat-checker and claim-checker do not run again.

## 7. doc-writer drafts docs (round 2)
Status: done

Round 2, gate-3 changes (all 8 items done, only under docs/):
docs/frontend.md
  - Chosen list (middle), second bullet (item 1): unknown id gives 404, non-numeric id such as /lists/abc calls /shopping-list/NaN and the backend answers 400 (path variable is Long; the code does Number(listId)); the generic error shows "Request failed with status 404" or "... 400".
  - Chosen list, last bullet (item 8): removed the "no Back to lists" sentence.
  - Add-item form, success bullet (item 7): shortened to a link to "Keeping the panels in sync".
  - Favorite sequence diagram (item 7): note shortened to "shared signal, both panels reload".
docs/shopping-list-model.md
  - Get-favorite endpoint (item 2): blank line before the table.
  - shopping_list note (item 3): now a pointer to Responses; dropped "The API returns no other list price."
  - Layers, ShoppingListItemRepository bullet (item 4): cut to method names and purpose.
  - Seed data (item 5): removed the page-size-10 sentence and the shared-prices sentence.
  - Integration tests, TotalPriceIntegrationTest bullet (item 6): shortened to one line.
Changelog: unchanged (clean).

## 9. Gate 3: your review (round 2)
Status: approved

Round 2. The human reviewed the docs after the second doc-writer round (the 8 requested changes) and asked to mark gate-3 done, with no further changes. Left as they are: claim item 2 (the ListsPage / refreshKey wording), bloat items 6, 7 and 8, and the two code-versus-spec differences (the page not always in the URL: dropped after a create and absent on the first load of /; a chosen favorite shows the selected style instead of the yellow), which are accepted because the docs match the code. The bloat-checker and claim-checker did not run again after round 2. The orchestrator spot-checked the changed passages by reading them; nothing was run.
