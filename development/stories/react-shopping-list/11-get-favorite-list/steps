## 2. Agent A clarity check (round 1)
Status: done

1. Presumption: The story gives no path. I would assume `GET /shopping-lists/favorite`, next to the existing `PUT /shopping-lists/{listId}/favorite` and `POST /shopping-lists`. The existing paths are inconsistent (`/shopping-lists`, `/shopping-list/{id}`, `/shopping-list-all`, `/items`). `GET /shopping-list/favorite` would also work, because a literal segment beats `{listId}`. Task 12 depends on this path.
   Question: What exact path and method should the endpoint have: `GET /shopping-lists/favorite` (my assumption), `GET /shopping-list/favorite`, or something else?

2. Presumption: The story does not say what happens when no list is the favorite. That is the state at every startup, and task 10 cannot clear a favorite. I would assume `404` with Spring's default error body, as for an unknown list id. The frontend client only handles non-OK as `ApiError(status)` and calls `response.json()` on success, so a `204` or an empty body would break it. A `200` with `null` would also need a special case.
   Question: With no favorite, should it return `404` (my assumption), `204 No Content`, or `200` with an empty or `null` body?

3. Presumption: The story does not say what the success body is. I would assume `ShoppingListDetailResponse` (`id`, `name`, `description`, `active`, `favorite`, `itemCount`, `items`). It is "the list" with its items, the same shape as `GET /shopping-list/{id}`, and it saves task 12 a second call. The alternative is `ShoppingListResponse` (no items, `itemCount` is a `long`), the same as the mark endpoint returns.
   Question: Should it return the detail shape with items (my assumption) or the summary shape `ShoppingListResponse` without items?

4. Presumption: Task 10 lets inactive lists be marked as favorite. I would assume the get-favorite endpoint returns the favorite whether it is active or not, with `active: false` in the body and no filtering. `GET /shopping-list-all` is active-only, so the favorite could be returned here and still be missing from the paged list.
   Question: If the favorite is inactive, should the endpoint still return it (my assumption), or treat it as "no favorite"?

5. Presumption: "At most one favorite" is enforced by the service only, so the database could hold several (two simultaneous mark calls). The existing repository method `findByFavoriteTrue()` returns a `List`. I would assume the endpoint does not defend against this. Taking the first by id would hide the problem, and a 500 on more than one would expose it. The simplest assumption is to return the first (lowest id) and ignore the rest.
   Question: If more than one list is flagged favorite, what should the endpoint do: return the lowest id (my assumption), return an error, or something else?

6. Presumption: Errors and codes follow the existing endpoints, with Spring's default error body and no custom message. The endpoint takes no parameters, so there is no `400` case.
   Question: Confirm that no extra error handling or custom body is needed beyond the "no favorite" case.

7. Presumption: Same as task 10: the frontend (task 12), tests, docs, the `/api` prefix (the frontend client already adds it), CORS and any change to the existing endpoints are out of scope. The frontend `types.ts` does not yet have `favorite`. That is task 12's job.
   Question: Confirm this is out of scope. (Carried over from task 10, confirm?)

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 7 presumptions with the recommended defaults: GET /shopping-lists/favorite; 200 with ShoppingListDetailResponse (with items); 404 with the default error body when there is no favorite; an inactive favorite is returned as is; if several are flagged, the lowest id is returned; no extra error handling; frontend, tests, docs, /api prefix, CORS and changes to existing endpoints out of scope. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed (all in backend/src/main/java/org/sandbox/modules/shoppinglistsandbox/):
- repository/ShoppingListRepository.java: added `Optional<ShoppingList> findFirstByFavoriteTrueOrderByIdAsc()` (lowest-id favorite).
- service/ShoppingListService.java: added `getFavorite()` (read-only transaction; 404 ResponseStatusException when no favorite). Extracted the detail-response building from `get(listId)` into private `toDetailResponse(ShoppingList)`, now used by both `get` and `getFavorite` (behavior of `get` unchanged).
- controller/ShoppingListController.java: added `GET /shopping-lists/favorite` returning `ShoppingListDetailResponse`.

Behavior: 200 with the detail shape (inactive favorite returned as is); 404 with Spring's default body when none; with several favorites the lowest id wins. No frontend, test or doc changes.

Check: `./mvnw -q compile` in backend/ passes. Tests not written or run (not my role).
Not unsure about anything.

## 5. Agent C review (round 1)
Status: done

Implemented:
- Repository: `Optional<ShoppingList> findFirstByFavoriteTrueOrderByIdAsc()` (lowest-id favorite, as refined).
- Service: `getFavorite()` is `@Transactional(readOnly = true)`, throws `ResponseStatusException(NOT_FOUND)` when none, and returns the detail response.
- Service: `get(listId)` now calls the private `toDetailResponse(list)`. The same 404 comes from `findById`, the same item sort (item.name ignore case, then item.id) and the same fields. The only change to the body is the `favorite` field, which comes from task 10 and not from this refactor.
- Controller: `GET /shopping-lists/favorite` returns `ShoppingListDetailResponse`. It does not clash with `GET /shopping-list/{listId}` (different base path), `PUT /shopping-lists/{listId}/favorite` (different method) or `POST /shopping-lists`.
- `./mvnw verify` in backend/, output redirected to a file: exit code 0, BUILD SUCCESS, 47 tests, 0 failures, 0 errors, 0 skipped (AddItem 16, Create 7, GetAll 10, GetShoppingList 13, context load 1).
- Live check on a free port (18911, jar built by verify):
  - With no favorite, GET /shopping-lists/favorite gave 404 with Spring's default body (timestamp, status, error, path).
  - After PUT /shopping-lists/1/favorite it gave 200 with the detail shape, `favorite: true`, `itemCount: 0`, `items: []`.
  - After marking list 2 it returned list 2, and list 1 showed `favorite: false`.
  - After two items were added to list 2, `itemCount` was 2 and the items were sorted by name (White bread, then Whole milk 1L).
  - The favorite body was byte-identical to GET /shopping-list/2. GET /shopping-list/999 still gave 404.
  - I stopped only the java process I started (PID 33012); the port is free again.
- `frontend/` is not changed by this task. The newest file there is from 15:40, before the task 11 implementer step. (`frontend/` is untracked, so `git diff` cannot show it.)

Not implemented:
- none. All refined decisions are met.

Not covered:
- No automated test for the new endpoint. This is as refined, since the implementer writes no tests, and the existing 47 tests cover the refactored `get` path only.
- The "several favorites, lowest id wins" case was not exercised live. The service cannot create two favorites, so it would need a direct DB write. It is covered only by the derived query name `findFirst...OrderByIdAsc`.
- The inactive-favorite case was not exercised live. The code does not filter on `active`, so it is returned as is.

Edge cases:
- Every startup has no favorite, so the first call always returns 404. The frontend (task 12) must treat that as "no favorite".
- The favorite may be inactive and then be missing from GET /shopping-list-all. This is accepted in the spec.
- `GET /shopping-lists/favorite` and `POST /shopping-lists/{id}...` share the `/shopping-lists` prefix, but the literal segment `favorite` is matched before any variable, so there is no clash.
- The scope note holds: `git diff backend` also holds task 09 and 10 changes (`GET /items`, `favorite` column, `PUT .../favorite`, the `favorite` field in the responses). I judged only the task 11 additions.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human reviewed the reviewer report and asked to mark gate-2 done, with no fixes or additions. The reviewer edge cases (404 at every startup until a favorite is marked, an inactive favorite can be missing from get-all) are left as they are. The reviewer ran ./mvnw verify (exit 0, 47 tests pass) and a live run of the endpoint. The orchestrator did not re-run them.
