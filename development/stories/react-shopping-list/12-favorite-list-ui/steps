## 2. Agent A clarity check (round 1)
Status: done

Task 12-favorite-list-ui, round 1. Scope: "Frontend: mark a favorite and show it."

Backend facts (tasks 10 and 11, read from the refined files): PUT /shopping-lists/{listId}/favorite (no body, 200 with ShoppingListResponse incl. favorite, replaces the old favorite, no un-mark). GET /shopping-lists/favorite (200 with ShoppingListDetailResponse incl. items; 404 when there is no favorite, which is the state at every startup; an inactive favorite is returned as is; lowest id if several). `favorite` is on ShoppingListResponse and ShoppingListDetailResponse.

Carried over from earlier tasks, confirm?
- C1. (task 07/08/09) English labels, MUI light theme, card look, `sm` column, "Loading..." with a spinner, the ApiError message "Request failed with status N" as the error text, no Retry button, no snackbar, stale-response guard on loads, no frontend tests, no backend change. I would reuse all of these for task 12.
- C2. (task 06/09) `ApiError` carries only the status and error bodies are not parsed. I would tell "no favorite" from a real error by `status === 404`.
- C3. (task 10) No un-mark exists, so the UI has no way to clear the favorite. I would build no un-mark control.
- C4. (task 09) A card opens `/lists/:listId?page=N`, and Back to the lists screen reloads it. I would keep that.

1. Presumption: The story says only "show it". I would show the favorite as a "Favorite" card at the top of the lists screen, between the create form and the list cards, built from GET /shopping-lists/favorite, and not as a star on every card or a badge only on the detail view.
   Question: Where is the favorite shown? Options: (a) a separate "Favorite" card/section on the lists screen, (b) a filled/empty star on every list card, (c) a badge on the detail view, or a mix. Which ones?

2. Presumption: If (a) is chosen, I would show the same content as a list card (name, description, item count, clickable to `/lists/:id`) and I would NOT show its items, although the endpoint returns them (task 11 chose the detail shape so no second call is needed).
   Question: Should the favorite section show only name, description and item count, or also its items (and a total)? If it shows items, how many, and are they all shown? Is the item count taken from `itemCount` or from `items.length`?

3. Presumption: The favorite section is shown on every page of the lists screen (page 1 to Y), not only on page 1, and it is independent of paging.
   Question: Should the favorite section appear on every page or only on page 1?

4. Presumption: The favorite also stays in the normal paged list in its usual sorted position (get-all has no favorite-first ordering), so it appears twice when it is on the current page (in the section and as a card), and it is marked there with a star.
   Question: Is it fine that the favorite appears both in the favorite section and in the paged list? Or should the paged list hide it, or should there be no separate section at all?

5. Presumption: An inactive favorite is shown as it is (the backend returns it with `active: false`), with no special label. Because get-all returns active lists only, an inactive favorite would show in the favorite section but not in the paged list, and the user cannot reach it any other way than through the favorite section.
   Question: How is an inactive favorite shown? As a normal favorite with no hint, with an "inactive" label, or not shown at all? Should it still be clickable (the detail view loads inactive lists)?

6. Presumption: The mark control is a star icon button (filled when the list is the favorite, outlined otherwise) on each list card on the lists screen. MUI icons need `@mui/icons-material`, a new dependency (task 09 said "no icons package"). The alternative is a text button ("Make favorite") or an inline SVG or unicode star with no new dependency.
   Question: Where is the mark control: on each list card, on the detail view, or both? Is it a star icon button, a text button, or something else? May I install `@mui/icons-material` (or should I avoid a new dependency)?

7. Presumption: The whole card is a `CardActionArea` link (`<a>`), so a button inside it would be a nested interactive element, and clicking it must not open the list. I would place the star outside the link area (for example in the card's corner as a sibling of the `CardActionArea`) so a click on the star does not navigate.
   Question: Is this placement acceptable (the card layout changes slightly, the star sits next to the item-count badge)? Or do you prefer marking only on the detail view so the cards stay unchanged?

8. Presumption: On the card that is already the favorite, the star is shown filled and is disabled (or not clickable), because there is no un-mark and marking it again would do nothing.
   Question: What does the control do on the current favorite: disabled filled star, or still clickable (the PUT is idempotent), or hidden?

9. Presumption: To know which card is the favorite, I need `favorite` on the types: add `favorite: boolean` to `ShoppingListResponse` and `ShoppingListDetailResponse` (task 10 said task 12 updates the types). Get-all returns it for every list, so the star state comes from the get-all response, and I would not compare ids with the favorite section.
   Question: Confirm adding `favorite` to both types and using it for the star state? Should the favorite section's data (GET favorite) and the cards' `favorite` flag both be used, or only one of them?

10. Presumption: `client.ts` `request` only knows GET and POST. I would add a method parameter (a small change to `request`) and new functions `markFavorite(listId)` (PUT, no body, returns ShoppingListResponse) and `getFavoriteList()` (GET /shopping-lists/favorite, returns ShoppingListDetailResponse). Existing functions and `ApiError` stay as they are.
    Question: Is changing `request` to support PUT acceptable (task 09 said "additions only" for the API layer, but PUT is impossible without touching `request`)? Any objection to the two function names?

11. Presumption: The 404 from GET /shopping-lists/favorite means "no favorite yet" and is not an error. The favorite section then shows an empty state, or nothing at all.
    Question: With no favorite, what is shown: nothing, or a card with text such as "No favorite yet" (and a hint "Mark a list with the star")? What do other errors (500, network) show in that section: the ApiError message, inside the section only, while the rest of the screen still works?

12. Presumption: After a successful mark, the UI reloads both the favorite section (GET favorite) and the current page of lists (so the stars and the old favorite's star update), with no optimistic update and no local merge of the PUT response (as in tasks 08 and 09). The reload keeps the current page and shows no full "Loading..." spinner over the cards (the star shows a busy state only).
    Question: Is this the intended refresh? Should the list cards show the "Loading..." state during the reload (as after create), or reload quietly in the background?

13. Presumption: While the PUT runs, only that star button is disabled (the other stars stay usable, but a second mark replaces the first, so I would disable all stars during the request to avoid races). On a PUT failure I would show the ApiError message in some place and leave the old favorite unchanged. A 404 on mark (the list was removed) gets the same generic message.
    Question: Where does a mark error show (a text line above the cards, under the card, inline next to the star)? Disable only the clicked star or all stars while sending?

14. Presumption: The favorite section loads on mount of the lists screen, with its own loading state ("Loading..." small spinner, separate from the list cards' spinner) and its own stale guard. It does not reload after creating a list (a new list is never the favorite) and it reloads when the user returns from the detail view (the lists screen remounts, so it refetches).
    Question: Is a separate loading state for the favorite section right, or should the screen wait for both loads before it shows anything? Is a flash of "no favorite" before the load finishes acceptable (I would show the spinner, not the empty state, until the load ends)?

15. Presumption: If the mark control is also (or only) on the detail view, it is a button next to the list name that shows "Favorite" (filled star, disabled) when `data.favorite` is true, and after a mark it reloads the detail with `getShoppingList` like after add-item (no spinner). The favorite badge on the detail view is shown even if the user came from a list card and the star was not used there.
    Question: Does the detail view show a favorite badge/star (read-only), a mark button, or nothing? Should it be shown for an inactive favorite?

16. Presumption: The favorite section links to the favorite's detail view with the current `?page=N`, so "Back to lists" returns to the page the user left, like the cards.
    Question: Confirm the favorite card opens `/lists/:id?page=<current page>` (same as the other cards)?

17. Presumption: Because this is the last task of the story, nothing else changes: no docs (the doc-writer writes them at the end), no backend change, no frontend tests. Task 09's "favorites are out of scope" note is now lifted, and the earlier tasks' behavior (paging in the URL, create goes to page 1, add-item) must not change.
    Question: Is there anything outside the favorite feature this task should also change (for example, a refresh button for the favorite section, a favorites-only filter, sorting the favorite first)? Or is the scope exactly as in items 1-16?

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 17 presumptions and the carried-over rules with the recommended defaults: a highlighted Favorite card above the lists on every page (name, description, item count, filled star; hidden on 404; shown as is when inactive), the favorite also stays in the paged list with a filled star; star buttons on every card (outside the link) and next to the name on the detail view, filled and disabled for the favorite; @mui/icons-material installed (replaces the task 09 no-icons decision); markFavorite and getFavoriteList added, favorite added to the types, request() changed to allow PUT; errors inline; all stars disabled while a mark runs; after a mark the Favorite card and the current page are refetched without optimistic update and without a Loading flash, the detail view reloads without a spinner; scope limited to the favorite feature. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed or created (all in frontend/):
- package.json, package-lock.json: added @mui/icons-material ^9.6.0 (only new dependency).
- src/api/client.ts: request() takes an optional third `method` argument (default stays GET without body, POST with body); GET/POST behavior and ApiError unchanged. Added markFavorite(listId) (PUT /shopping-lists/{id}/favorite) and getFavoriteList() (GET /shopping-lists/favorite).
- src/api/types.ts: `favorite: boolean` on ShoppingListResponse and ShoppingListDetailResponse.
- src/FavoriteStar.tsx (new): star IconButton; filled + disabled (kept in warning color) for the favorite, outline + clickable otherwise; also disabled while a mark request runs.
- src/ShoppingListsScreen.tsx: card extracted into ListCard (link area plus a separate star button beside it, so no button inside the link). Highlighted "Favorite" card above the paged lists on every page, from getFavoriteList(), with its own state and no loading text (shows nothing until data arrives). A 404 (ApiError.status) shows nothing; other errors show the ApiError message. The favorite also stays in the paged list with a filled star. Clicking a star calls markFavorite, then bumps an internal reloadKey that refetches the favorite and the current page without a spinner and keeps the old cards. All stars are disabled while the request runs. A failed mark shows the ApiError message inline above the cards.
- src/ShoppingListDetail.tsx: FavoriteStar next to the list name; on success reloadKey is bumped (silent reload, as for add-item); a failed mark shows the error message under the description.

Checks: `npx tsc -b` and `npm run lint` in frontend/ pass. No tests written or run. backend/ not touched by me (the backend changes in git status were already there).

Not done or unsure:
- The spec only names an inline mark-error message "near the cards". I used the same inline message in the detail view too.
- Favorite card highlight is a warning-colored 2px border with a pale yellow background (#fff8e1), my choice since the spec only says "highlighted".
- The Favorite section is not refetched on page change or refreshKey (create), only on mount and after a mark; its link uses the current page.

## 5. Agent C review (round 1)
Status: done

Implemented:
- Only new dependency is @mui/icons-material ^9.6.0 (package.json); matches the other @mui versions.
- client.ts: request() got an optional third `method` arg (default GET without body, POST with body); fetch/headers/ApiError unchanged. markFavorite = PUT /api/shopping-lists/{id}/favorite, getFavoriteList = GET /api/shopping-lists/favorite; both match the controller mappings.
- types.ts: `favorite: boolean` on ShoppingListResponse and ShoppingListDetailResponse; matches the backend records (itemCount is on both).
- Favorite card above the paged lists on every page: name, description (hidden if null), item count, filled star, "Favorite" label, link /lists/:id?page=N with the current page. Hidden on ApiError 404; other errors show the message. Own state, shows nothing until loaded. Inactive favorite is shown as returned.
- Star sits in a Box next to CardActionArea, not inside the link (no nested interactive elements). FavoriteStar: filled and disabled for the favorite, outline and clickable otherwise; all stars disabled while marking.
- After a successful mark, reloadKey refetches the favorite and the current page; no optimistic update, loading is not set, so the old cards stay. A failed mark shows "Request failed with status N" inline above the cards. No snackbar.
- Detail view: star next to the name; success bumps reloadKey (silent reload); error shown under the description.
- Earlier behavior intact in the code: create still goes through refreshKey/page 1 (App.tsx unchanged since task 09), page in the URL, Back link with page, add-item form.
- Checks run by me: `npx tsc -b` exit 0; `npm run lint` exit 0.
- Live run (backend on 8080, Vite on 5173, both started by me and stopped by PID afterwards): GET /api/shopping-lists/favorite -> 404 at startup; PUT /api/shopping-lists/3/favorite -> 200 with favorite:true; GET favorite -> 200 with the detail incl. items; get-all returns favorite on every row; PUT on missing id 99 -> 404. Vite serves FavoriteStar.tsx, ShoppingListsScreen.tsx and client.ts (200, PUT present in client.ts).
- backend/ untouched by task 12: all backend files are older than task 11's last log entry; frontend files were written afterwards.

Not implemented:
- none against the spec.

Not covered:
- Not exercised in a browser (clicks, the UI states, hover/transform look), only the API through the proxy and static checks. No frontend tests (by spec).
- The mark-error message is not cleared on page change or after later success of a load; it clears only on the next mark attempt.

Edge cases:
- Staleness of the Favorite section: it refetches only on mount and after a mark. Create cannot change it (a new list is never the favorite) and page change cannot change it, so it is not stale in the current flow. It can be stale only if the backend changes from outside the UI (another tab) until the next mark or remount. Acceptable per spec.
- Mark succeeds while a page load is pending (page change just happened): reloadKey bump cleans up the pending effect (stale = true) and starts a new fetch for the current page; `loading` stays true from the page change and is cleared by the new response. No stale data is applied. The favorite load and the page load each have their own stale guard.
- setMarking(false) runs right after setReloadKey, so stars are enabled again while the refetch is still in flight; for a short moment the old cards still show the old star state and are clickable (marking an already-new favorite again is an idempotent PUT). The spec says disabled "while a mark request runs", so this matches the letter; it is a small gap if "until the reload ends" was meant.
- If the favorite refetch after a mark fails with non-404, the old favorite card disappears and the error text shows (favorite is set to undefined). If the page refetch fails, the page error replaces the cards (setError, same as before for loads; loading is false). This is consistent with earlier tasks.
- The page refetch after a mark does not clear a previous `error`; the cards are hidden while `error` is set, but mark stars are only on the cards, so no conflict.
- Favorite on a page beyond totalPages after removal is not relevant (no delete exists).
- Detail view: if marking while the reload fails, the error replaces the whole view (same as add-item). markError text is under the description, not "near the cards" (spec only names the lists screen; detail was the implementer's choice, flagged in the implementer note).
- Highlight color #fff8e1 is hard-coded (implementer's choice, spec only says "highlighted"); the favorite card also shows the hover lift like other cards.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human reviewed the reviewer report and asked to mark gate-2 done, with no fixes or additions. The reviewer edge cases (stars re-enable while the refetch is still running, the mark error stays until the next mark, the Favorite card can be stale after a change from another tab, hard-coded highlight color) are left as they are. The reviewer ran tsc and lint (exit 0) and a live check through the proxy. The orchestrator did not re-run them and no browser click-through was done.

## 7. doc-writer drafts docs (round 1)
Status: done

docs/frontend.md (new)
  - whole file: repo layout (backend/, frontend/, root folders), how to run both (two terminals, port 5173, /api proxy with prefix stripped), stack, routes and component diagram (Mermaid), lists screen (?page=N), create form, detail view, add-item form, favorite (card, stars, flow diagram in Mermaid), API client functions and ApiError, known limits.

docs/shopping-list-model.md
  - Intro: seven endpoints instead of four, link to frontend.md.
  - `shopping_list` entity: added the `favorite` field and the one-favorite rule (service only, no constraint or locking); `active` sentence kept.
  - `item` entity: GET /items reads the catalog.
  - Seed data: no list is the favorite at startup.
  - Responses and get-one: `favorite` added to ShoppingListResponse and ShoppingListDetailResponse.
  - New sections: Items endpoint (GET /items), Mark-favorite endpoint, Get-favorite endpoint (404 when none, lowest id when several), with a Mermaid flow.
  - Integration tests: note that the three new endpoints have no integration tests.
  - Layers: service and repository descriptions cover mark/get favorite and the catalog. Paths already use backend/src/..., consistent.

docs/changelog.md
  - Added entry on top:
    ## 2026-12-17: react-shopping-list (tasks 06-12)
    What changed: React frontend (lists screen with page in URL, create form, list view with items and totals, add-item form, favorite star and Favorite card); backend GET /items, favorite flag, PUT /shopping-lists/{listId}/favorite, GET /shopping-lists/favorite; Maven project moved into backend/.
    Docs updated: docs/frontend.md (new), docs/shopping-list-model.md
    Task: development/stories/react-shopping-list

## 8. bloat-checker (round 1)
Status: done

Scope: the whole story (docs/frontend.md as it is on disk now, the git diff of docs/shopping-list-model.md, the new top entry of docs/changelog.md). Nothing was edited.

1. docs/frontend.md, intro (line 3) and "Repository layout and running" (line 20)
   Kind: redundant summary
   Cut: "Maven does not build or package it" (intro) and "There is no production build setup: the built files are not served by Spring" (line 20) say the same thing. Keep the line-20 sentence, drop the Maven clause from the intro. The intro's "in frontend/, next to the Spring Boot project in backend/" is also repeated by the layout table; keep the table.

2. docs/frontend.md, layout table, last row (`.claude/`, `development/`, `docs/` at the repo root)
   Kind: filler
   Cut: remove the row. It says nothing about the frontend and the root folders are in CLAUDE.md.

3. docs/frontend.md, Stack, last two sentences
   Kind: filler
   Cut: "Labels are in English. The look is a light MUI theme with a centered column, rounded cards and a soft shadow." This is decoration only, with no behavior to document. "MUI" in the stack list already covers it.

4. docs/frontend.md, "Screens and routes" table vs the component diagram
   Kind: redundant summary
   Cut: the table's "Component" column repeats the route nodes of the diagram (`ListsPage`, `ShoppingListDetail`). Drop the Component column (or the two route nodes' component names). Keep the "Shows" column and the diagram, which adds the child components.

5. docs/frontend.md, "Request failed with status N" repeated
   Kind: redundant summary
   Cut: the exact message is stated in the API client section and again in Create form, Detail view (404), Add-item form and Favorite (4 places). Keep the definition in "API client" and write "the generic error" in the other places.

6. docs/frontend.md, Create form and Add-item form, "While sending, the inputs are disabled and the button reads 'Adding...'"
   Kind: redundant summary
   Cut: the same sentence is in both forms. State it once (for example under "Screens and routes") and drop it from the second form.

7. docs/frontend.md, Favorite sequence diagram
   Kind: diagram clutter
   Cut: the `else failure` branch repeats the bullet "A failed mark shows ..." just above it, and the Note "cards keep their content while reloading" is a side detail that is not part of the call flow. Remove the `else` branch and the Note, so the diagram shows only the success flow (PUT, then the two GETs). The sentence after the diagram ("no optimistic update ... detail view reloads") can stay.

8. docs/frontend.md, Add-item form, "Items already on the list stay selectable. The backend adds the quantity to the existing row."
   Kind: redundant summary
   Cut: the second sentence is backend behavior that the model doc covers in the add-item endpoint section. Keep only "Items already on the list stay selectable".

9. docs/shopping-list-model.md, Intro, last sentence ("The [React frontend](frontend.md) uses all of them.")
   Kind: filler
   Cut: remove it. frontend.md already links to this doc and says it uses the endpoints. If a back link is wanted, keep only the link, not the claim.

10. docs/shopping-list-model.md, `item` entity, "`GET /items` reads it."
    Kind: redundant summary
    Cut: remove the sentence. The Items endpoint section covers it.

11. docs/shopping-list-model.md, Items endpoint, last sentence ("The frontend uses it to fill the item chooser, because the `itemId` of add-item has no other source.")
    Kind: redundant summary
    Cut: the same fact is in frontend.md (Add-item form: "The chooser options come from GET /items"). Keep it in frontend.md only.

12. docs/shopping-list-model.md, `shopping_list` entity paragraph, Mark-favorite table and diagram, and the service bullet
    Kind: redundant summary
    Cut: "marking clears the flag on the previous favorite and sets it on the new one, in one transaction" is stated in the entity paragraph, in the Mark-favorite table ("The previous favorite loses the flag"), in the diagram node and in the service bullet ("in a transaction"). Keep the entity paragraph (it also has the no-constraint caveat). Shorten the table cell to the `200` and the response, and shorten the service bullet.

13. docs/shopping-list-model.md, Get-favorite table, "(the state at every startup)"
    Kind: redundant summary
    Cut: the seed-data section already says no list is the favorite at startup. Remove the parenthetical.

14. docs/shopping-list-model.md, Get-favorite, "A literal path segment wins over `{listId}`, so it does not clash with `GET /shopping-list/{listId}`."
    Kind: filler
    Cut: remove it. The paths differ (`/shopping-lists/favorite` against `/shopping-list/{listId}`), so there is nothing to explain, and the Spring routing rule is something a developer already knows. (The claim-checker may also want to look at it.)

15. docs/shopping-list-model.md, flowchart under Get-favorite
    Kind: diagram clutter
    Cut: it draws two unrelated endpoints in one chart (no edge between the two flows). The end nodes (404, 200 + response) repeat the two result tables right above and below it, and the "List exists?" and "A list has favorite true?" branches are fully described by the tables. Remove the diagram, or at least split it. The tables carry the same information.

16. docs/changelog.md, new top entry "What changed"
    Kind: filler / redundant summary
    Cut: earlier entries are one or two sentences. This one lists every endpoint with its behavior (the model doc has it), the star and card UI (frontend.md has it) and "run the backend and the frontend in two terminals" (frontend.md has it). Shorten to about two sentences: a React frontend in `frontend/` (lists, create, list view with items, add item, favorite); the backend gained `GET /items`, the `favorite` flag and the two favorite endpoints; the Maven project moved into `backend/`.

## 8. claim-checker (round 1)
Status: done

Claim check, round 1 (story react-shopping-list, tasks 06-12). Checked docs/frontend.md (as it is on disk now), the diff of docs/shopping-list-model.md and the new top entry of docs/changelog.md against the seven `refined` files, backend/ and frontend/.

Findings:

1. docs/frontend.md, "Add-item form" (third bullet)
   Problem: contradicted
   Detail: The doc says "A huge quantity overflows in the backend, which answers 500, shown as the generic error." In the code the 500 path exists only when the quantity is added to an existing row: `ShoppingListService.addItem` uses `Math.addExact(existing.getQuantity(), quantity)`, and docs/shopping-list-model.md says the same ("A sum past the int range throws an ArithmeticException"). `AddItemRequest.quantity` is an `Integer`, so a single quantity above the int range (for example 3000000000) fails JSON binding. I expect Spring to answer 400 for that (not run). The wording from refined 09 is too broad. Suggest: "a quantity whose sum with the quantity already on the list exceeds the int range gives 500; a single value above the int range gives 400 (to be confirmed)". The UI shows "Request failed with status N" in both cases.

2. docs/frontend.md, "Repository layout and running" (last sentences of the section: "There is no production build setup ...")
   Problem: contradicted (minor, wording)
   Detail: `frontend/package.json` has the Vite template scripts `"build": "tsc -b && vite build"` and `"preview": "vite preview"`. So a build command exists. Refined 06 only puts "Production build, serving the built files from Spring, Maven building the frontend" out of scope. The doc could say "no production deployment: the built files are not served by Spring, and Maven does not build the frontend". The claim "no production build setup" is stronger than the code.

3. docs/frontend.md, "Lists screen"
   Problem: missing (minor)
   Detail: refined 07 says the Previous/Next controls stay usable while a page loads and after an error, and that an out-of-range page (for example `?page=999`) is handled only by the empty state ("No shopping lists yet", with the pager still shown). The code does this (`ShoppingListsScreen.tsx`: the buttons are disabled only by `page`/`totalPages`; an empty `lists` shows the empty state). The doc does not mention either behavior, nor that the Favorite card still shows when the paged request fails.

4. docs/frontend.md, "Favorite" (lists screen)
   Problem: missing (minor)
   Detail: refined 12 says the Favorite section has its own loading state, independent of the cards, and shows nothing until its data is back (no "Loading..." text for it). The doc does not say this. The code matches (`favorite` and `favoriteError` state in `ShoppingListsScreen.tsx`, no loading text). Also not documented, but in refined 08: duplicate list names are allowed and the form does not check for them.

Everything else in the scope was checked and is supported by refined or the code: the seven endpoints and their paths/status codes (404 for unknown id, 0 or negative, 400 for a non-numeric id, 404 for no favorite, lowest id when several), the `favorite` column and its default, the `ItemResponse` fields and sort, the service/repository descriptions (`findByFavoriteTrue`, `findFirstByFavoriteTrueOrderByIdAsc`, `ItemRepository.findAll(Sort)`), the "no integration tests yet" note (no test touches the three new endpoints), the proxy (`/api` stripped, target 8080 in `vite.config.ts`, default port 5173, no CORS config in backend/), the routes and the component diagram (App, ListsPage in App.tsx, AddShoppingListForm, ShoppingListsScreen, ListCard, FavoriteStar, ShoppingListDetail, AddItemForm), the 1-based `?page=N`, the labels and messages ("Loading...", "No shopping lists yet", "No items yet", "Name is required", "Choose an item", "Adding...", "Back to lists", "Total"), the cents arithmetic, the API client table and the `PUT` handling, the sequence diagram of the mark flow, the three Known limits, and the changelog entry.

## 9. Gate 3: your review (round 1)
Status: change requested

Round 1. The human reviewed the docs and both checker reports and sent the docs back for these changes only; everything else is accepted as it is.

Must fix (claim-checker, wrong statements):
1. docs/frontend.md, Add-item form: a huge quantity does not always give a 500. A 500 happens only when the quantity is added to an existing row and the sum overflows the int range (Math.addExact, unhandled ArithmeticException). A single value outside the int range should fail JSON binding with 400 (verify in the code, do not assume). The UI shows Request failed with status N in both cases.
2. docs/frontend.md, repo layout and running: replace "There is no production build setup" with the true statement: the Vite template build and preview scripts exist, but the built files are not served by Spring and Maven does not build the frontend.

Also fix (bloat-checker):
3. docs/changelog.md: cut the new top entry to about two sentences, like the earlier entries.
4. docs/shopping-list-model.md: remove the flowchart under Get-favorite (it repeats the tables and mixes two flows).
5. docs/shopping-list-model.md: remove the sentence about a literal path segment winning over {listId} (the paths differ, there is no clash to explain).
6. docs/frontend.md: state "Request failed with status N" once (in the API client section) and refer to it as the generic error elsewhere.
7. docs/shopping-list-model.md: state the mark-favorite rule (clears the old favorite, sets the new one, in one transaction) once, in the entity paragraph, and shorten the other places.

Not requested (leave as they are): claim items 3 and 4 (missing minor behaviors) and the remaining bloat items. The bloat-checker and claim-checker do not run again.

## 7. doc-writer drafts docs (round 2)
Status: done

Doc-writer round 2: all 7 gate-3 items changed, nothing else touched.

docs/frontend.md
  - Add-item form (item 1): the 500 is now stated only for a sum with the quantity already on the list that passes the int range (Math.addExact). A single quantity outside the int range is described as rejected by the backend as an unprocessable value, with no status named (AddItemRequest.quantity is an Integer, there is no exception handler in backend/src/main, and the app was not run). The UI shows the status in the generic error in both cases.
  - Repository layout and running (item 2): "no production build setup" replaced by: the Vite template build and preview scripts exist, but the built files are not served by Spring and Maven does not build the frontend.
  - API client (item 6): "Request failed with status N" is stated once here and named "the generic error".
  - Create form, Detail view, Add-item form, Favorite (text and sequence diagram) (item 6): the repeated message replaced by "the generic error".

docs/shopping-list-model.md
  - Get-favorite endpoint (items 4, 5): the sentence about a literal path segment winning over {listId} removed; the flowchart removed.
  - Mark-favorite endpoint table (item 7): "The previous favorite loses the flag" removed from the Success cell.
  - Layers, service bullet (item 7): "(in a transaction)" removed after "marks the favorite". The rule stays in the entity paragraph.

docs/changelog.md
  - Top entry (item 3): "What changed" cut to two sentences (frontend features, backend additions, move into backend/).

## 9. Gate 3: your review (round 2)
Status: approved

Round 2. The human reviewed the docs after the second doc-writer round (the 7 requested changes) and asked to mark gate-3 done, with no further changes. Left as they are: claim-checker items 3 and 4 (missing minor behaviors) and the remaining bloat-checker items. The bloat-checker and claim-checker did not run again after round 2. The orchestrator checked the changed passages by reading them; nothing was run.
