# User guide

The app has two pages: the **lists page** and the **catalog page**.

## Lists page

```
┌ Shopping lists ──────────────────────────────── [⚙ Manage catalog] ┐
│ ┌ New list ─────────┐   Lidl  22.49  ☆                            │
│ │ Name, Description │   Pasta night and coffee                    │
│ └───────────────────┘                                             │
│ ┌ Favorite ───── ★ ─┐   Drinks                                    │
│ └───────────────────┘     Ground coffee 250g                      │
│ ┌ Aldi  12.32     ☆ ┐     1 x 4.99                          4.99  │
│ ┌ Kaufland 20.12  ☆ ┐   Pantry                                    │
│ ...                     ...                                       │
│  < Page 1 of 1 >        ┌ Add item: Category, Item, Quantity ┐    │
└───────────────────────────────────────────────────────────────────┘
```

On a narrow screen the chosen list moves below the lists.

| To | Do this | What happens |
|---|---|---|
| Browse lists | Use Previous and Next. | 10 lists per page, A to Z. |
| Open a list | Click its card. | It shows on the right, grouped by category. The address changes, so reload and Back work. |
| Create a list | Enter a name (and a description), then **Add list**. | The column goes back to page 1. The new list is not opened, and may be on a later page. |
| Add an item | Pick an item and a quantity, then **Add item**. A category filter narrows the choices. | The total and item count update. Adding an item that is already there raises its quantity. |
| Add an item that does not exist | **New item** in the add form. | It is saved to the catalog and pre-selected. Press **Add item** to put it on the list. |
| Pin a list | Click its star. | It appears in the Favorite card. See the [favorite rules](business-rules.md#favorite). |

## Catalog page

Two columns, **Items** and **Categories**, each with a search box and a button to create a new one.

| To | Do this |
|---|---|
| Change your own item or category | **Edit** |
| Change the price of a default item | **Edit** (the other fields are locked) |
| Delete your own item or category | **Delete**, then confirm |

Before deleting an item, the app tells you which lists have it (or that more than 5 do). For what a delete changes, see [What deleting does](business-rules.md#what-deleting-does).

**Back to shopping lists** returns to the start: the list you had open is not kept. The browser's Back button keeps it.

## When something goes wrong

- A required field or a bad number is flagged under the field.
- A duplicate item or category name says so.
- Anything else shows "Request failed with status N". What you typed is kept.

For screen behaviour in detail, see [UI details](ui-details.md).

Next: [Business rules](business-rules.md)
