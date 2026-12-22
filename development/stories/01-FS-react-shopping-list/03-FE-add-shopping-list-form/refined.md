# 03-FE-add-shopping-list-form (refined)

Scope: A form to create a list.

## Decisions (gate 1, round 1)

**Backend facts this task relies on (read from `backend/`, not changed)**
- `POST /shopping-lists` takes `{name, description}`. `name` is `@NotBlank @Size(max=255)`; `description` is optional and `@Size(max=255)`. It returns 201 with `ShoppingListResponse` (id, name, description, active, itemCount); a new list is active with itemCount 0.
- There is no uniqueness rule and no custom error handling: a bad request gets Spring's default 400. `ApiError` carries only the HTTP status.

**Where the form is and what is in it**
- The form is always visible, as a card above the lists, in the style of the task 02 cards. There is no dialog, separate screen or collapsible panel.
- Fields: "Name" (required) and "Description" (optional, single-line), and an "Add list" button. `active` is not a field. Labels are in English. It is a real `<form>` element, so Enter in a field submits.
- No Cancel, Reset or Clear button.

**Validation and what is sent**
- Client-side validation mirrors the backend. Name must not be blank after trimming and at most 255 characters; description at most 255. The 255 limit is enforced with `maxLength`; there is no character counter.
- The checks run on submit. A blank name blocks the submit and shows an inline "Name is required".
- Name and description are trimmed before sending. An empty description is sent as `null`.
- Duplicate names are allowed (the backend has no rule). The frontend does not check for them.

**While sending, on success, on failure**
- While the request runs, the button and inputs are disabled and the button shows "Adding...", so the user cannot double-submit.
- On success: the form clears, focus returns to the Name field, and the lists screen goes back to page 1 and reloads (the list is sorted by name, so the new list may not be on the current page). The create response is not inserted locally. There is no snackbar or toast.
- On failure: the form shows the `ApiError` message ("Request failed with status N") and keeps the typed values so the user can resubmit. The message clears when the user edits a field or submits again. `ApiError` is unchanged (the error body is not parsed).

**Structure**
- A new `frontend/src/AddShoppingListForm.tsx` takes an `onCreated` callback and calls `createShoppingList`.
- `App.tsx` holds a refresh key that it bumps in `onCreated`. `ShoppingListsScreen.tsx` resets to page 1 and refetches when the key changes, and shows "Loading..." while it reloads, as it does today. The existing stale-response check covers a load still pending when the create finishes.
- The form is usable in every state of the screen (loading, error, empty).
- `createShoppingList` and the types in `frontend/src/api` are reused unchanged. No new dependency: only MUI and the existing theme.

**Out of scope**
- Frontend tests and a test runner, any backend change, docs (written by the doc-writer at the end of the story), a router or navigation, adding items or showing a list's items (task 04), favorites (tasks 05-07), editing or deleting lists.
