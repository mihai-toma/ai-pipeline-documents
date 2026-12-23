# Changes to make in the docs

From the review of `docs-preview/` on 2026-12-23. Paths are relative to `docs-preview/` unless they start with the project root. Line numbers are from before any change, so go by the section name once you start editing.

## 1. Corrections

### 1.1 "Opening a list" shows the wrong flow
- **Where:** `technical/request-flows.md`, section "Opening a list", lines 5-25.
- **Problem:** the four parallel requests happen on a first load or reload of a list's URL. Clicking a card only sends `GET /shopping-list/{id}`, because the left column and the catalog are already loaded.
- **Change:** rename the section to "Loading a list's page" and add below the diagram: "Clicking a card when the page is already open sends only `GET /shopping-list/{id}`."

### 1.2 Leftover file
- **Where:** `technical/api.before.md`, the whole file.
- **Problem:** it is an older version of `api.md` and no page links to it.
- **Change:** delete it.

### 1.3 Missing `400` errors
- **Where:** `technical/api.md`, section "Catalog", the endpoint table (lines 20-30) and the status table (line 34).
- **Problem:** a non-numeric id gives `400` on every endpoint that takes an id, but the catalog table does not say so.
- **Change:**
  - Add `400` to the Errors column of `GET /items?categoryId=`, `GET /items/{id}/lists`, `DELETE /items/{id}` and `DELETE /categories/{id}`.
  - Change the meaning of `400` to: "Invalid input, a non-numeric id, or an unknown `categoryId` in an item body".

### 1.4 Two adds at once
- **Where:** `technical/architecture.md`, section "Known limits", line 71.
- **Problem:** "can clash" hides that a quantity can be lost with no error.
- **Change:** replace the line with: "two adds of the same item: if the line already exists, one of the added quantities can be lost with no error; if it does not, one add can end in a `500`;"
- **Note:** this comes from reading the code. It was not reproduced.

### 1.5 Highlighted card
- **Where:** `functional/ui-details.md`, section "List cards", line 20.
- **Problem:** "If the chosen list is on another page, no card is highlighted" is not true when the chosen list is the favorite.
- **Change:** "If the chosen list is on another page, no card is highlighted, unless it is the favorite: then the Favorite card is."

### 1.6 Defaults that are not in the database
- **Where:** `technical/data-model.md`, the diagram (lines 12, 19 and 20) and the sentence on line 50.
- **Problem:** the defaults of `active`, `quantity` and `checked` are set in Java. Only `favorite` and `user_created` have a database default.
- **Change:** after line 50 add: "The defaults of `active`, `quantity` and `checked` are set in Java, so an SQL insert must give them a value."

## 2. Additions

### 2.1 Prerequisites
- **Where:** `technical/running-and-testing.md`, section "Run", before "Two terminals:" (line 5).
- **Change:** add "You need Java 21 and Node.js 22.22 or newer: see [Requirements](../../README.md#requirements)."

### 2.2 JSON examples
- **Where:** `technical/api.md`:
  - "Add item" under "Request bodies" (after line 55): one request.
  - "Line" under "Response bodies" (after line 111): the response to that request.
  - "List with items" (after line 98): one response, shortened to one or two lines.
- **Change:** copy the examples from real responses of the running app.

### 2.3 Changelog
- **Where:** `README.md`, after the reading order table (line 16), and a new `changelog.md` next to it.
- **Problem:** the changelog is not in the preview, and the `doc-writer` agent adds an entry to it for each task.
- **Change:** when the preview replaces `docs/`, keep `docs/changelog.md` as it is and link to it from `README.md`.

## 3. Repeated facts

Keep each fact in one place and link to it from the others.

| Fact | Keep in | Shorten or link in |
|---|---|---|
| Favorite rules (only one, replaced, not removable) | `functional/business-rules.md`, "Favorite" | `functional/user-guide.md` line 30 |
| Deleting a category moves its items to Other | `functional/business-rules.md`, "What deleting does" | `functional/user-guide.md` line 42, `technical/request-flows.md` line 85 |
| Stars are disabled while a mark is running | `functional/ui-details.md`, "List cards" | `technical/request-flows.md` line 49 |

## 4. UI details

- **Where:** `functional/ui-details.md`, sections "Loading and empty states" (line 28), "Forms" (line 40), "Error messages" (line 56) and "Delete confirmations" (line 64).
- **Problem:** they copy exact texts from the code, so they go stale at the first wording change.
- **Change:** keep the behaviour (focus, what is reset, what is disabled, when each delete warning is used). Remove most of the literal texts and name the component that holds them, for example `ItemDialog.tsx`.

## 5. When the preview replaces `docs/`

| Where (from the project root) | Change |
|---|---|
| `.claude/agents/doc-writer.md`, the "Write:" list (line 24) | Add a rule for what goes where: user-visible rules in `functional/business-rules.md`, screens in `functional/`, code, API and data in `technical/`, each fact in one place. |
| `README.md` line 199 | Replace the old doc file names with the new structure. |
| `.claude/CLAUDE.md` line 27, last sentence | Same as above. |
| `docs-preview/README.md` lines 1 and 3 | Remove "(preview)" and the sentence "The current `docs/` is unchanged." |

## Suggested order

1. 1.1 to 1.6.
2. Section 2.
3. Agree on sections 3 and 4.
4. Section 5, together with the move to `docs/`.
