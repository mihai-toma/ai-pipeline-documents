# 02-FE-custom-items-and-categories

Scope: Frontend: users can create, edit and delete their own items and categories, filter the item chooser by category, and see a list's items grouped by category. Plus one backend change: the price of a default item can be edited.

## Add-item form

- A "Category" select above the item chooser, default "All categories", listing every category. Choosing one limits the chooser to its items and clears a chosen item from another category. It resets when another list is opened.
- A "New item" button opens a dialog: Name, Price, Category (required, nothing pre-selected), Description (optional, at most 255 characters). A new item can also be created on the catalog page.
- The new item goes into the catalog only and is then pre-selected in the chooser, so the user sets the quantity and presses "Add item". If the filter would hide it, the filter goes back to "All categories".
- A "New category" action next to the Category field asks for a name. The category is saved at once and selected in the field, and it stays even if the item is then cancelled.

## Manage catalog

- A top bar, on every screen, has the "Shopping lists" title on the left and a "Manage catalog" button with a gear icon on the right. It opens the `/catalog` page.
- The page lists all items and categories, side by side in two columns: Items and Categories.
- Each column has its own "New item" / "New category" button above it, and a small search box that narrows that column by name (ignoring case) as the user types.
- The user's own items and categories have Edit and Delete. Default items have Edit, for the price only, and no Delete. Default categories have neither.
- "Back to shopping lists" is an outlined button with a back arrow, not a text link.
- Editing an item uses the same dialog as creating one and sends the description back, so it is not lost. Editing a category changes its name.
- Deleting always asks first:
  - an item on no list: "Delete <name>?"
  - an item on lists: "are you sure you want to delete <name>, it exists in your list: <list names>"; with more than 5 lists, say it is in more than 5 lists instead of naming them
  - a category: "Delete <name>? Its items move to Other."

## Price of default items (backend and frontend)

- This replaces the task 01 rule that default items cannot be edited: their price can be changed. Name, category and description stay locked, and they still cannot be deleted.
- `PUT /items/{id}` on a default item changes the price when name, category and description are unchanged, and answers 403 otherwise. The price rules are the same as for other items.
- In the edit dialog for a default item only Price can be changed.
- A new price also changes the totals of the lists that have the item. It is lost when the backend restarts.

## Empty middle column

- It shows an empty state: a large muted list icon with "Select a list" under it in muted text, centred horizontally and vertically in the free area.

## A list's items

- Grouped by category. Groups are alphabetical with "Other" last; only categories with items on the list are shown. Items stay sorted by name inside a group.
- A group heading shows only the category name.

## Prices

- Every price shown (rows, totals, list cards, chooser) has commas as thousands separators, for example 9,000,000.00.
- The price field takes a dot for decimals and no commas while typing, at least 0.01 and at most 99999999.99. Extra decimals are cut by the backend without a message.

## Errors

- A duplicate name shows "An item with this name already exists" or "A category with this name already exists". Other errors stay generic.

## Constraints

- English labels, the current MUI look, no new dependency, no new tests. Existing tests must still pass.
