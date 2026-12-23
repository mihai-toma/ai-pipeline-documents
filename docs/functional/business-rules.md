# Business rules

## Lists

- A list needs a name. Two lists may have the same name.
- A list is **active** or not. Inactive lists are left out of the paged list, but can still be opened, added to and marked favorite. Nothing in the app changes this flag.
- Lists cannot be renamed or deleted.

## Lines

- An item appears **once** per list. Adding it again adds the quantities.
- Quantity is a whole number, at least 1. Left out, it is 1.
- A line cannot be changed or removed. It only goes away when its item is deleted from the catalog.
- Each line has a "checked" (in the basket) flag. It is stored, but nothing sets it yet.

## Totals

- A list's total is price × quantity, summed over all lines, checked or not.
- It is worked out each time, never stored, so a price change shows everywhere.
- The **item count** is the number of lines, not the sum of quantities. 3 × Spaghetti is 1 item.
- Prices have two decimals and no currency.

## Favorite

- There is at most one favorite for the whole app.
- Marking a list replaces the previous one. A favorite cannot be removed, only replaced.
- The favorite stays in the paged list too, so you may see it twice.

## Default and own entries

| | Default item | Own item | Default category | Own category |
|---|---|---|---|---|
| Change price | yes | yes | | |
| Change name, description, category | no | yes | no | yes (name) |
| Delete | no | yes | no | yes |

## Names and values

- Item names are unique among items, and category names among categories. Case and surrounding spaces do not count: "milk " and "Milk" are the same.
- Names and descriptions are at most 255 characters.
- An item's price is above 0 and at most 99999999.99. Extra decimals are cut off, not rounded: 1.509 becomes 1.50.
- An item needs a category.

## What deleting does

```mermaid
flowchart TD
    DI[Delete your own item] --> L[It is removed from every list] --> T[Those totals and counts drop]
    DC[Delete your own category] --> M[Its items move to Other] --> D[Category is gone]
```

Next: [Architecture](../technical/architecture.md)
