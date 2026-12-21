## 2. Agent A clarity check (round 1)
Status: done

Story: "Backend: mark a list as favorite." (task 10 of react-shopping-list). Tasks 11 (get the favorite list) and 12 (UI) come later and are out of scope.

1. Presumption: "Favorite" is a single, global favorite (at most one list is the favorite at a time), because task 11 is named "get the favorite list" (singular). I would assume marking list B as favorite un-marks the previous favorite, with no user or account concept.
   Question: Is there exactly one favorite list overall (marking a new one replaces the old), or can many lists be favorites at once (and task 11 then returns a collection or the first one)?

2. Presumption: The story says only "mark". I would assume the task adds a way to mark a list as favorite, and also a way to un-mark it (otherwise a favorite can never be cleared, and with a single favorite it could only be moved).
   Question: Does this task include un-marking (clear the favorite without choosing another), or only marking? If un-marking is included, is it a separate call or the same call with a value?

3. Presumption: No endpoint shape is given. The existing paths are inconsistent (/shopping-lists, /shopping-lists/{listId}/items, /shopping-list/{listId}, /shopping-list-all). I would assume a write under the plural collection, for example `PUT /shopping-lists/{listId}/favorite` (idempotent, no body) and, if un-marking is in scope, `DELETE /shopping-lists/{listId}/favorite`. The alternative is `PATCH /shopping-lists/{listId}` with a body such as `{"favorite": true}`.
   Question: Which HTTP method and path do you want? Is there a request body (and if so, what are its field name and validation), or no body?

4. Presumption: Marking a list that is already the favorite is not an error. I would assume it is idempotent and returns success again.
   Question: Should marking the current favorite again succeed silently (same result), or return an error such as 409?

5. Presumption: An unknown list id (including 0 or negative) returns 404, and a non-numeric id returns 400, both with Spring's default error body, as in add-item and get-one.
   Question: Confirm 404 for an unknown list and 400 for a non-numeric id, with Spring's default error body and no custom error handler?

6. Presumption: Inactive lists can exist (only reachable through the repositories; no endpoint sets `active`). Add-item and get-one accept inactive lists, but get-all hides them. I would assume an inactive list can be marked as favorite, as add-item allows it.
   Question: May an inactive list be marked as favorite, or should that be rejected (404 or 409)? Related: if the favorite list is inactive, task 11 would still find it, and get-all would not show it. Is that acceptable?

7. Presumption: Storage. I would add a `favorite` boolean column to `ShoppingList`, not null, default false, the same way as `active`. To keep "one favorite" I would, when marking, clear the flag on the other lists in the same transaction. The alternative is a separate table or a single-row "settings" table holding the favorite list id. In-memory H2 with `create-drop` means no migration is needed.
   Question: Is a `favorite` boolean on `shopping_list` the storage you want, or do you prefer another design? With the flag, there is no database constraint that enforces one favorite (the service enforces it). Is that acceptable, as with the "quantity at least 1" rule?

8. Presumption: Seed data. I would assume no list is the favorite at startup (`data.sql` unchanged, entity default false), so task 11 must handle "no favorite" (for example 404).
   Question: Should `data.sql` pre-mark one list as favorite, or start with none? (The `data.sql` insert has an explicit column list, so a new column with a default needs no change there.)

9. Presumption: The response of the new call. I would assume it returns the updated list as a `ShoppingListResponse` with the new `favorite` flag, `200 OK`. The alternative is `204 No Content` with no body. Because of the flag, `ShoppingListResponse` changes (new field), and `ShoppingListDetailResponse` too.
   Question: What should the call return: `200` with the updated list, or `204` with no body? (`201` and a `Location` header do not fit an idempotent mark.)

10. Presumption: Exposing the flag. Existing responses (`ShoppingListResponse`, used by create and get-all; `ShoppingListDetailResponse`, used by get-one) have `id, name, description, active, itemCount[, items]`. I would add a boolean `favorite` to both, so the frontend (`frontend/src/api/types.ts`, which has `active` on both) can show the star in task 12 with no extra request, and create returns `favorite: false`. This changes the JSON of three existing endpoints, and the frontend types would need the new field in task 12 (the extra field does not break the current frontend, because unknown fields are ignored).
    Question: Add `favorite` to both existing response records (name `favorite`)? Or keep the existing responses unchanged and leave the flag to task 11's endpoint only (then task 12 cannot show a star per list in the list screen without an extra call)?

11. Presumption: Get-all behaviour. I would assume the favorite is not treated specially in get-all: same filter (active only), same sort (name A to Z, then id), no "favorite first". 
    Question: Should get-all stay as it is, or should the favorite list come first or be filtered in some way? (Task 12 "show it" may need this decided here or there.)

12. Presumption: Concurrency. Two simultaneous mark calls could both succeed and leave two favorites (as the docs say about add-item, no locking is added). I would assume this is not handled.
    Question: Confirm no locking or database constraint against two favorites?

13. Presumption: Other layers and scope. I would assume no change to the frontend (task 12 does that), no CORS or auth, no tests written by the implementer (the pipeline rule), and docs written at the end of the story by the doc-writer (`docs/shopping-list-model.md` currently says "No endpoint changes `active`" and lists four endpoints).
    Question: Confirm this scope? In particular, confirm the story has no frontend work in this task.

Carried over from earlier tasks, confirm?
- Unknown JSON fields are ignored, and a malformed body or wrong content type gives 400 or 415 with the default error body (task 02), if a body is used.
- No `/api` prefix, versioning, security (tasks 02, 03, 06; the Vite proxy adds `/api` on the frontend side only).

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 13 presumptions with the recommended defaults: one global favorite, replaced when another list is marked, no un-mark; PUT /shopping-lists/{listId}/favorite, no body, 200 with the updated ShoppingListResponse, idempotent; 404 unknown id, 400 non-numeric id; inactive lists may be marked; boolean favorite column on shopping_list (default false), no seed favorite, service-only enforcement, no locking; favorite added to ShoppingListResponse and ShoppingListDetailResponse, get-all unchanged; backend only, no tests by the implementer, docs at the end of the story. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed (all under backend/src/main/java/org/sandbox/modules/shoppinglistsandbox/):
- entity/ShoppingList.java: new `favorite` boolean field, `@Column(nullable = false)` plus `@ColumnDefault("false")`, so the data.sql inserts that omit it still work (the `active` column has no DB default, but data.sql sets it explicitly; `favorite` is not in data.sql, so it needs a DB default). Added an explicit 4-arg constructor (id, name, description, active) that delegates with favorite=false, so existing callers (the service and the test base class) still compile. @AllArgsConstructor is kept (now 5 args).
- model/ShoppingListResponse.java: added `boolean favorite` after `active`.
- model/ShoppingListDetailResponse.java: added `boolean favorite` after `active`.
- repository/ShoppingListRepository.java: added `List<ShoppingList> findByFavoriteTrue()`.
- service/ShoppingListService.java: new `@Transactional markFavorite(Long listId)`. It finds the list (404 ResponseStatusException if missing), clears the flag on all current favorites, sets it on the target, and returns toResponse. Marking the current favorite again gives the same result (idempotent). `get` and `toResponse` now pass `list.isFavorite()`. `create` goes through the 4-arg constructor, so a new list has favorite=false.
- controller/ShoppingListController.java: `PUT /shopping-lists/{listId}/favorite`, no body, returns 200 with ShoppingListResponse. A non-numeric id gives 400 and a missing id gives 404, through the same Spring handling as the other endpoints.

Not changed: data.sql, frontend/, get-all (same filter and sort), tests. `./mvnw -q compile` in backend/ passes. I did not run the tests.

Notes: no DB constraint and no locking for "at most one favorite", as specified. The 4-arg constructor was added so the existing tests (ControllerIntegrationTestBase and GetShoppingListIntegrationTest call `new ShoppingList(null, ..., active)`) keep compiling.

## 5. Agent C review (round 1)
Status: done

Implemented:
- `favorite` boolean column on ShoppingList (`@Column(nullable = false)` + `@ColumnDefault("false")`, field default false). data.sql is unchanged and still loads (app started, `./mvnw verify` passes).
- Repository `findByFavoriteTrue()`. Service `markFavorite` is `@Transactional`: 404 ResponseStatusException for an unknown id, clears all current favorites, sets the target, returns toResponse. It is idempotent, and I confirmed it live.
- `PUT /shopping-lists/{listId}/favorite`: no body, 200 with ShoppingListResponse.
- `favorite` added to ShoppingListResponse and ShoppingListDetailResponse (after `active`). It is filled in create (via the 4-arg constructor, so false), toResponse (create, get-all, mark) and get-one. add-item returns an item line, not a list record, so nothing is needed there.
- get-all is unchanged (active-only filter, name sort); frontend/ and data.sql untouched; other endpoints keep paths and behavior, and the only change to them is the new `favorite` field.
- `./mvnw verify` in backend/ (output redirected to a file): exit code 0, BUILD SUCCESS, 47 tests, 0 failures, 0 errors, 0 skipped (AddItem 16, Create 7, GetAll 10, GetOne 13, context load 1).
- Live run on port 18089 (the process I started was stopped afterwards): PUT /shopping-lists/1/favorite twice gives 200, favorite true both times. PUT on list 2 gives 200, and GET /shopping-list/1 then shows favorite false while /shopping-list/2 shows true. get-all shows exactly one `favorite:true` across all pages. Unknown id 99999, 0 and -5 give 404; `abc` gives 400; all with Spring's default error body. POST create returns `favorite:false`. GET on the favorite path gives 405.
- The 4-arg constructor is needed: ControllerIntegrationTestBase and GetShoppingListIntegrationTest call `new ShoppingList(null, ..., active)`, and the service's create does too. It delegates with favorite=false. @AllArgsConstructor still generates the 5-arg one, and @NoArgsConstructor is kept, so JPA and Lombok are unaffected.

Not implemented:
- none

Not covered:
- No tests for the new endpoint or for `favorite` in the responses. This is by design: the implementer writes no tests, and the 47 existing tests pass.
- Docs (shopping-list-model.md, changelog) are left to the doc-writer at the end of the story.

Edge cases:
- Concurrent mark calls can leave two favorites (no lock or constraint), as the spec accepts.
- An inactive list can be marked and then will not show in get-all (active-only), as the spec accepts.
- The diff in backend/ also contains `GET /items`, `ItemResponse` and `getItems` in the controller and service. They belong to task 09 (its refined specifies them) and are still uncommitted, so they are not part of task 10.
- The 404 for 0 and -5 comes from the findById miss, not from validation, as specified.
- If the DB ever held several favorites, markFavorite clears all of them (findByFavoriteTrue returns a list), so it self-heals.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human reviewed the reviewer report and said "continue", read by the orchestrator as: correct as it is, no fixes or additions. The reviewer edge cases (concurrent marks can leave two favorites, an inactive list can be marked and is then hidden from get-all) are left as they are. The reviewer ran ./mvnw verify (exit 0, 47 tests pass) and a live run of the endpoint. The orchestrator did not re-run them.
