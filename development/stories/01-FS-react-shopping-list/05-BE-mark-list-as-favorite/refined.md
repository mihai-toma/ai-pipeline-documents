# 05-BE-mark-list-as-favorite (refined)

Scope: Backend: mark a list as favorite.

## Decisions (gate 1, round 1)

**Meaning**
- There is exactly one favorite overall, or none. Marking a list as favorite replaces the old favorite: the flag is cleared on the previous favorite and set on the new one, in the same transaction. There is no user concept.
- There is no un-mark call. A favorite can be replaced, not cleared. (Un-marking is not part of this story.)
- The design must let task 06 ("get the favorite list") and task 07 ("mark a favorite and show it", frontend) work. Task 06 must handle "no favorite".

**Endpoint**
- `PUT /shopping-lists/{listId}/favorite`, no request body.
- Success: `200` with the updated list as a `ShoppingListResponse` (with `favorite: true`).
- Marking the list that is already the favorite succeeds silently (idempotent), with the same `200` response.
- An unknown list id (including 0 or negative) gives `404`, and a non-numeric id gives `400`, both with Spring's default error body, as in add-item and get-one.
- Inactive lists may be marked as favorite, with no special handling (add-item and get-one also accept inactive lists).

**Storage**
- A new boolean `favorite` column on `shopping_list` (not null, default false), declared like the existing `active` column so the existing `data.sql` inserts keep working.
- "At most one favorite" is enforced by the service only: no database constraint and no locking. Two simultaneous mark calls could leave two favorites (same limitation as add-item).
- `data.sql` is unchanged: no list is the favorite at startup.

**Responses**
- `favorite` (boolean) is added to `ShoppingListResponse` (create, get-all and the new mark endpoint) and to `ShoppingListDetailResponse` (get-one). A newly created list returns `favorite: false`.
- `GET /shopping-list-all` is otherwise unchanged: same active-only filter, same name sort, no favorite-first ordering. The existing endpoints keep their paths and behavior otherwise.
- The frontend (`frontend/`) is not changed in this task. Its extra-field handling is ignore-by-default; task 07 updates its types.

**Out of scope**
- Un-marking, a "get favorite" endpoint (task 06), any frontend change (task 07), CORS, auth, `/api` prefix or versioning, and tests (the implementer writes code only; the existing backend tests must still pass, which the reviewer checks). Docs are written by the doc-writer at the end of the story.
