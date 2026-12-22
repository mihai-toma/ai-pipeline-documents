# 06-BE-get-favorite-list (refined)

Scope: Backend: get the favorite list.

## Decisions (gate 1, round 1)

**Endpoint**
- `GET /shopping-lists/favorite`, no parameters. It sits next to `PUT /shopping-lists/{listId}/favorite` (task 05) and `POST /shopping-lists`. A literal path segment wins over a `{listId}` variable, so it does not clash with `GET /shopping-list/{id}`. Task 07 uses this path.

**Success**
- `200` with a `ShoppingListDetailResponse` (`id`, `name`, `description`, `active`, `favorite`, `itemCount`, `items`), the same shape as `GET /shopping-list/{listId}`, so task 07 needs no second call.
- An inactive favorite is returned as it is, with `active: false` and no filtering. (It may therefore be missing from the active-only `GET /shopping-list-all`.)

**No favorite**
- When no list is the favorite (the state at every startup; task 05 has no un-mark), the endpoint returns `404` with Spring's default error body, as for an unknown list id. The frontend client already turns a non-OK status into an `ApiError(status)`, so no client special case is needed.

**More than one favorite**
- "At most one favorite" is enforced by the service only (task 05), so the database could in theory hold several. The endpoint does not defend against this: it returns the favorite with the lowest id and ignores the rest. No error.

**Errors**
- No extra error handling and no custom body beyond the 404 above. The endpoint takes no parameters, so there is no `400` case.

**Out of scope**
- The frontend (task 07; `frontend/src/api/types.ts` has no `favorite` yet), tests (the implementer writes code only; the existing backend tests must still pass, which the reviewer checks), docs (written by the doc-writer at the end of the story), the `/api` prefix, CORS, and any change to the existing endpoints.
