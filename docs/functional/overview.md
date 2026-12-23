# Overview

A web app for keeping shopping lists. You make lists (for a shop or a person), put items from a shared catalog on them, and see what each list will cost.

It is a sandbox project: there are no user accounts, and everything you change is lost when the backend stops. It is also the playground for an agent pipeline that builds it task by task (see the [root README](../../README.md)).

## Words used

| Word | Meaning |
|---|---|
| **Shopping list** | A name, an optional description and the things to buy. |
| **Catalog** | All the items that can be put on a list, shared by all lists. |
| **Item** | A product in the catalog, with a price and a category. |
| **Line** | One item on one list, with a quantity. |
| **Category** | A group of items, such as Bakery or Drinks. |
| **Default** | An item or category that comes with the app. Mostly locked. |
| **Favorite** | The one list pinned to the top. |

```mermaid
flowchart LR
    L["Shopping list<br/>(Lidl)"] -->|has| N["Line<br/>(3 x Spaghetti)"]
    N -->|points to| I["Item<br/>(Spaghetti 500g, 1.45)"]
    I -->|belongs to| C["Category<br/>(Pantry)"]
```

A line does not copy the price. Change an item's price and every list that has the item shows a new total.

## What you start with

Five lists (Grandma's list, Mother, Lidl, Kaufland, Aldi), seven categories and twenty items. No list is the favorite.

Next: [User guide](user-guide.md)
