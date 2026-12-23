# Request flows

What happens between the screen and the database for the main actions.

## Loading a list's page

```mermaid
sequenceDiagram
    participant UI as React
    participant API as Spring
    participant DB as H2
    par left column
        UI->>API: GET /shopping-list-all?page=0
        API->>DB: page of active lists, totals, counts
        UI->>API: GET /shopping-lists/favorite
        Note over UI,API: 404 = no favorite, section hidden
    and add-item form
        UI->>API: GET /items and GET /categories
    and middle panel
        UI->>API: GET /shopping-list/{id}
        API->>DB: list, then its lines with items and categories
        API-->>UI: flat list of lines, sorted by name
        Note over UI: groups by category, "Other" last
    end
```

Clicking a card when the page is already open sends only `GET /shopping-list/{id}`.

## Adding an item

```mermaid
sequenceDiagram
    participant UI as React
    participant S as ShoppingListService
    participant DB as H2
    UI->>S: POST /shopping-lists/{id}/items
    S->>DB: find list and item (404 if missing)
    S->>DB: find the line for this list and item
    alt line exists
        S->>DB: add to its quantity
    else
        S->>DB: insert line
    end
    S-->>UI: 201 with the line
    Note over UI: raises the sync signal
    UI->>S: reload cards, favorite and middle list
```

## Keeping the two panels in step

Adding an item and marking a favorite both change what both panels show. `ListsPage` raises one signal (`sync.ts`) and each panel reloads without a spinner. After a mark, the middle panel reloads only if it shows the old or the new favorite.

## Editing an item

```mermaid
flowchart TD
    A[PUT /items/id] --> V{Body valid?}
    V -- no --> B[400]
    V -- yes --> E{Item exists?}
    E -- no --> N[404]
    E -- yes --> O{Own item?}
    O -- no --> S{Only the price differs?}
    S -- no --> F[403]
    S -- yes --> P[Save price]
    O -- yes --> D{Name taken?}
    D -- yes --> C[409]
    D -- no --> K{Category exists?}
    K -- no --> B
    K -- yes --> U[Save all fields]
```

## Deleting from the catalog

```mermaid
sequenceDiagram
    participant UI as Catalog page
    participant S as CatalogService
    participant DB as H2
    UI->>S: GET /items/{id}/lists
    S-->>UI: lists that have the item
    Note over UI: user confirms
    UI->>S: DELETE /items/{id}
    S->>DB: delete its lines, then the item (one transaction)
    UI->>S: reload items and categories
```

Deleting a category skips the lookup and is also one transaction. For its effect on the items, see [What deleting does](../functional/business-rules.md#what-deleting-does).

Next: [API](api.md)
