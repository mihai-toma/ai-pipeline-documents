## 2. Agent A clarity check (round 1)
Status: done

Backend facts (read): POST /shopping-lists takes {name, description}. name is @NotBlank @Size(max=255); description is optional, @Size(max=255). It returns 201 with ShoppingListResponse (id, name, description, active, itemCount); new lists are active, itemCount 0. There is no uniqueness rule and no exception handler, so a bad request gives Spring's default 400 and there is no 409. The frontend ApiError carries only the status.

1. Presumption: The form is always visible on the page, above the list of lists, as a small card in the same style (MUI TextFields and a button). I would not use a dialog, a separate screen or a collapsible panel.
   Question: Where does the form go, and how is it opened: always visible above the lists, an "Add list" button that opens a dialog, or something else?

2. Presumption: The form has two fields, "Name" (required) and "Description" (optional, can be multiline or not), and one submit button, "Add list". `active` is not a field, because the backend always creates active lists. Labels are in English.
   Question: Are these the right fields, labels and button text? Should Description be a single line or multiline?

3. Presumption: Client-side validation mirrors the backend: Name is required (not blank after trimming) and at most 255 characters; Description is at most 255. The first one blocks the submit and shows an inline message such as "Name is required". The 255 limit is enforced with maxLength on the inputs, with no character counter.
   Question: Which client-side checks should there be, and when do they show (on submit, or while typing/on blur)? Do you want a character counter?

4. Presumption: The name and description are trimmed before sending. An empty description is omitted or sent as null, not as "". The backend does not trim, so it would otherwise store whitespace and empty strings.
   Question: Should the values be trimmed, and should an empty description be sent as null (or left out) or as ""?

5. Presumption: Duplicate names are allowed, because the backend has no uniqueness rule and returns no 409. The form does no duplicate check.
   Question: Confirm that two lists with the same name are fine and the frontend does not check for it.

6. Presumption: While the request is running, the submit button is disabled (with a small progress indicator or "Adding...") and the inputs are disabled, so the user cannot double-submit.
   Question: Is that the wanted behaviour while submitting?

7. Presumption: On success the form is cleared, the list reloads, and there is no success message or toast. The new list appearing in the list is the feedback.
   Question: Do you want a success message (for example a snackbar "List created"), or is the form clearing plus the list reload enough? Should the focus go back to the Name field?

8. Presumption: After a successful create the list screen reloads the page the user is currently on (the page state stays as it is). The backend sorts by name, so the new list may be on another page, and the screen does not look for it. The create response is not inserted locally.
   Question: After a create, should the screen (a) reload the current page, (b) go back to page 1, or (c) jump to the page where the new list sorts? (c) needs extra work, because the backend does not say which page that is.

9. Presumption: If the create fails (network error, 400, 500), the form shows the ApiError message ("Request failed with status N") under or above the form, the typed values are kept, and the user can submit again. The error body is not parsed and ApiError is not changed. That is the same error handling as task 06 and 07. Client-side validation makes a 400 unlikely.
   Question: Is showing the plain status message enough for a create error, or should the form show a friendlier text? Should ApiError be extended to carry the response body?

10. Presumption: The form clears its error when the user edits a field or submits again. There is no Cancel or Reset button, and pressing Enter in a field submits the form (a real `<form>` element).
   Question: Do you want a Cancel/Reset/Clear button? Is Enter-to-submit expected?

11. Presumption: The reload is wired by lifting a small "reload" trigger up to the page level. For example, `App.tsx` or a new parent component renders the form and `ShoppingListsScreen`, and the form calls an `onCreated` callback that makes the screen refetch, for example through a refresh key. The new form is a new component file, `frontend/src/AddShoppingListForm.tsx`. The existing API client (`createShoppingList`) and types are reused unchanged. When the reload runs, the screen's "Loading..." state shows as it does today.
   Question: Is it fine to change `ShoppingListsScreen.tsx` and `App.tsx` for the reload (the screen showing "Loading..." again), and to add one new component file? Is a refresh key acceptable, or do you want something else, for example moving the data loading up?

12. Presumption: If the lists are in an error or "No shopping lists yet" state when the user creates a list, the form still works and the reload after the create replaces that state. The form is shown in every state of the screen, including loading.
   Question: Confirm that the form is always usable, including while the lists are loading or in error. Should a create made while a page is still loading cancel and replace that pending load (the existing stale check already does this)?

13. Presumption: No new dependency. The form uses MUI components already installed (TextField, Button, Card) and the existing theme.
   Question: Confirm that nothing new is installed.

14. Presumption (out of scope, carried over from tasks 06 and 07, confirm?): No frontend tests or test runner, no backend change, no docs (written at the end of the story), no router or navigation, no item adding or showing a list's items (task 09), no favorites (tasks 10-12), no edit or delete of lists.
   Question: Confirm this out-of-scope list.

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 14 presumptions with the recommended defaults: always-visible form card above the lists (Name required, Description optional single-line, "Add list" button); validation mirrors the backend on submit, values trimmed, empty description sent as null, no counter, duplicates allowed; on success clear the form, focus Name, go back to page 1 and reload, no toast; while sending the form is disabled with "Adding..."; on failure show the ApiError status message and keep the values, no Cancel/Reset, Enter submits; wiring through a refresh key in App.tsx and a new AddShoppingListForm.tsx with onCreated, API client and types unchanged, no new dependency; out-of-scope list confirmed. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files changed (all under frontend/src/):
- AddShoppingListForm.tsx (new)
- App.tsx
- ShoppingListsScreen.tsx

What I did:
- AddShoppingListForm: a card with a real <form> (Enter submits): "Name" (required) and "Description" fields, both with maxLength 255, and an "Add list" button. There is no Cancel/Reset button and no counter. On submit the name is trimmed. A blank name blocks the submit and shows "Name is required" inline. Description is trimmed and sent as null when empty. While the request runs, the inputs and the button are disabled and the button reads "Adding...". On success the form clears, flushSync re-enables the inputs, focus goes back to Name, and onCreated() is called. On failure the ApiError message is shown and the typed values are kept. The message clears when a field is edited or on the next submit. The name error clears when Name is edited. createShoppingList and the api types are reused unchanged.
- App.tsx: holds refreshKey state; renders the form above ShoppingListsScreen in a Stack; onCreated bumps the key.
- ShoppingListsScreen.tsx: takes a refreshKey prop. When the key changes it calls goToPage(0) (loading on, error cleared, page 0). The key is compared with a stored seenKey during render, not in an effect. The fetch effect now depends on [page, refreshKey], so it refetches even if already on page 1. The existing stale flag covers a load still pending.
- The form is always rendered by App, so it is usable in the loading, error and empty states.

Checks: `npx tsc -b` and `npm run lint` pass with no output. No tests written or run, nothing installed.

Not done / notes:
- Nothing was run in a browser.
- If the create succeeds but the refresh fails, the screen shows its normal error and the form has already cleared.

## 5. Agent C review (round 1)
Status: done

Implemented:
- Form card above the lists (AddShoppingListForm.tsx), real <form noValidate>, so Enter submits. Fields "Name" (required) and "Description" (single line), button "Add list". No Cancel/Reset/counter/toast.
- Validation on submit only: name.trim() empty blocks the submit and shows inline "Name is required". maxLength 255 on both inputs (UTF-16 units, same as Java String length).
- Request body matches CreateShoppingListRequest and POST /shopping-lists: {name: trimmed, description: trimmed || null}. Both fields are within the backend's @NotBlank/@Size(255) rules.
- While sending: both inputs and the button are disabled and the button reads "Adding...".
- Success: name and description cleared, flushSync re-enables the inputs, focus goes to Name, onCreated() is called. App bumps refreshKey. ShoppingListsScreen compares the key to seenKey during render, calls goToPage(0) (loading on, error cleared, page 0), and the fetch effect depends on [page, refreshKey]. It therefore refetches even when already on page 1, and a single effect run happens when the page also changes. The existing stale flag covers a pending load.
- Failure: ApiError message ("Request failed with status N") shown, typed values kept. The message clears on any field edit or on the next submit.
- The form is rendered by App outside the screen, so it is usable in the loading, error and empty states.
- No new dependency: package.json lists only @emotion/react, @emotion/styled and @mui/material (the three from task 07) plus react and the dev tools. frontend/src/api (client.ts, types.ts) is unchanged and reused as is: CreateShoppingListRequest already has description?: string | null, and createShoppingList and ApiError match the task 06 spec by inspection. git shows no change under backend/ (frontend/ is wholly untracked). `npx tsc -b` exit 0, `npm run lint` clean.
Not implemented:
- none
Not covered:
- Nothing was run in a browser or against the backend. Behavior was checked by reading the code only. No tests, as the spec says.
- Focus is not restored to Name after a failed create or a blank-name submit. The spec does not ask for it. Disabling the inputs while sending drops focus, so after a failure the user must click back into the field.
Edge cases:
- Create succeeds but the following reload fails: the screen shows its normal error and the form is already cleared (the implementer noted this). It is acceptable and the Previous/Next controls stay.
- A load already pending when the create finishes is marked stale by the effect cleanup, so only the page-1 reload is applied.
- A 201 with a body that fails response.json() is treated as a failure: the error shows and the values are kept, although the list was created. That is unlikely and the spec does not cover it.
- Name and Description are not cleared on a validation failure, and the name error clears when Name is edited. Resubmitting with a still-blank name re-shows the error.
- Whitespace-only description is sent as null. A name over 255 characters cannot be typed, but a paste is truncated by maxLength without any message.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human reviewed the reviewer report and will check the app by hand (backend and Vite dev server, in a browser). No fixes or additions requested: the reviewer edge cases (focus not restored to Name after a failed create, a 201 body that cannot be read counted as a failure, silent maxLength cut on a long paste, reload failure after a create) are left as they are. The orchestrator did not run an end-to-end check for this task.
