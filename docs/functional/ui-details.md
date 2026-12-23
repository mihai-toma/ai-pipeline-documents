# UI details

Layout and behaviour of the screens, for when you change a screen. For what a user can do, see the [User guide](user-guide.md).

## Layout

- A top bar on every page: the title **Shopping lists** and a **Manage catalog** button with a gear.
- Lists page: a 380px left column and the chosen list beside it. Below 900px they stack.
- Prices have two decimals, commas for thousands and no currency: `9,000,000.00`.

## List cards

| Element | Looks like |
|---|---|
| Card | Name with total, description if there is one, badge "1 item" or "N items". |
| Chosen card | Accent border and light tint. Clicking it again does nothing. |
| Favorite card | Label "Favorite", amber border and tint, above the paged cards. When it is also chosen, it takes the chosen style. |
| Star | Filled and disabled on the favorite, outline and clickable on the others. |

All stars are disabled while a mark is running. If the chosen list is on another page, no card is highlighted, unless it is the favorite: then the Favorite card is.

## Chosen list

- Header: name, total, star, description.
- One heading per category that has lines, A to Z, **Other** last.
- A line shows the name, `quantity x price` and the line total.

## Loading and empty states

- The lists column, the chosen list and the catalog page each show a spinner while loading. The two panels reload without one after an item is added or a favorite is marked.
- There is a message for no lists, no list chosen and a list without lines (`ShoppingListsScreen.tsx`, `ShoppingListDetail.tsx`).
- There is no Retry button. With no favorite, the Favorite card is simply absent.

## Forms

| Form | Component | After success |
|---|---|---|
| New list | `AddShoppingListForm.tsx` | Fields clear, focus on Name. |
| Add item | `AddItemForm.tsx` | Item clears, quantity 1, focus on the item chooser. The category filter stays. |
| Item dialog | `ItemDialog.tsx` | Dialog closes. |
| Category dialog | `CategoryDialog.tsx` | Dialog closes. |

- A missing or invalid field gets a message under it, and nothing is sent.
- While sending, the two forms disable their inputs and buttons. The dialogs disable Save (or Delete) and Cancel, and cannot be closed.
- The item chooser shows each item with its price. The category filter starts at all categories, and picking a category clears an item from another one.
- Opening another list resets the add-item form.
- The item dialog focuses Name, or Price for a default item, whose other fields are locked.
- **New category** inside the item dialog saves the category at once. It stays even if you cancel the item.
- An item created from the add form is pre-selected. If the category filter would hide it, the filter goes back to all categories.

## Error messages

A duplicate name has its own message in each dialog. Any other failed request shows a general one with the status (`ApiError` in `api/client.ts`).

## Delete confirmations

Every delete asks first. The texts are in `CatalogScreen.tsx`.

| Deleting | The question |
|---|---|
| Item on no list | Asks only for confirmation. |
| Item on 1 to 5 lists | Names the lists. |
| Item on more than 5 lists | Says it is on more than 5, without names. |
| Category | Says where its items go. |

## Catalog page

- **Back to shopping lists**, then the heading "Manage catalog".
- Columns "Items" and "Categories", stacked below 900px, each with a **New item** or **New category** button and a search box ("Search items", "Search categories") that matches names, ignoring case.
- An item row shows the name, then `price - category`. A category row shows the name.
- **Edit** and **Delete** appear only where allowed by the [business rules](business-rules.md#default-and-own-entries).
