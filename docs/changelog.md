# Changelog

## 2026-12-23: 03-FS-custom-items-and-categories (tasks 01-02)
What changed: Users can add, edit and delete their own items and categories on a new "Manage catalog" page, filter the item chooser by category and see a list grouped by category. Default items allow only a price change, default categories are fixed, and deleting an item warns which lists it is on and removes it from them.
Docs updated: docs/frontend.md, docs/shopping-list-model.md
Task: development/stories/03-FS-custom-items-and-categories

## 2026-12-17: 02-FS-list-layout (tasks 01-03)
What changed: The seed is now 5 lists with items (Grandma's list, Mother, Lidl, Kaufland, Aldi), and every list response carries a server-computed `totalPrice`, so the UI no longer sums the items. The frontend shows the lists on the left and the chosen list in the middle, with the total next to each list name.
Docs updated: docs/frontend.md, docs/shopping-list-model.md
Task: development/stories/02-FS-list-layout

## 2026-12-17: 01-FS-react-shopping-list (tasks 01-07)
What changed: A React frontend in `frontend/` now shows the lists, creates a list, shows a list with its items, adds an item and marks a favorite. The backend gained `GET /items`, the `favorite` flag and the two favorite endpoints, and the Maven project moved into `backend/`.
Docs updated: docs/frontend.md (new), docs/shopping-list-model.md
Task: development/stories/01-FS-react-shopping-list

## 2026-12-16: 05-BE-get-shopping-list-with-items
What changed: A client can read one list with its items with `GET /shopping-list/{listId}`, an unknown id gives 404, and integration tests now cover all four endpoints (46 new tests, 47 in total).

Docs updated: docs/shopping-list-model.md
Task: development/tasks/05-BE-get-shopping-list-with-items

## 2026-12-16: 04-BE-add-item-to-list
What changed: A client can now add an item from a shared catalog to a list with `POST /shopping-lists/{listId}/items` (item id, optional quantity, default 1). Adding an item already on the list adds to its quantity. A list no longer has a price (the UI calculates the total from item price times quantity) and has an `active` flag. Lists are returned with `active` and `itemCount`, create takes only name and description, and get-all returns only active lists. 20 sample items are loaded at startup.
Docs updated: docs/shopping-list-model.md
Task: development/tasks/04-BE-add-item-to-list

## 2026-12-16: 03-BE-get-all-shopping-lists
What changed: A client can now read the shopping lists with `GET /shopping-list-all?page=<n>`, 10 per page (zero-based, first page by default). The lists are sorted by name ignoring case, then by id.Docs updated: docs/shopping-list-model.md
Task: development/tasks/03-BE-get-all-shopping-lists

## 2026-12-16: 02-BE-create-shopping-list
What changed: A client can now create a shopping list with `POST /shopping-lists` (name, optional description, price). Invalid input gets a 400. A price with more than 2 decimals is rounded to 2 (half up) instead of rejected. A valid request returns 201 with the saved list and its location.
Docs updated: docs/shopping-list-model.md
Task: development/tasks/02-BE-create-shopping-list

## 2026-12-16: 01-BE-shopping-list-model
What changed: A shopping list (id, name, description, price) is now stored in an in-memory H2 database, with 20 sample lists loaded at startup. Nothing is exposed over HTTP yet.
Docs updated: docs/shopping-list-model.md
Task: development/tasks/01-BE-shopping-list-model
