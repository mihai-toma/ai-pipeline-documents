# API

Fifteen endpoints. The browser calls them with an `/api` prefix, which the dev proxy removes.

## Lists

| Endpoint | Body | Success | Errors |
|---|---|---|---|
| `GET /shopping-list-all?page=` | | `200` page of active lists | `400` bad page |
| `GET /shopping-list/{listId}` | | `200` list with items | `404`, `400` non-numeric id |
| `GET /shopping-lists/favorite` | | `200` list with items | `404` no favorite |
| `POST /shopping-lists` | `name`, `description?` | `201` list summary | `400` |
| `POST /shopping-lists/{listId}/items` | `itemId`, `quantity?` | `201` line | `400`, `404` list or item |
| `PUT /shopping-lists/{listId}/favorite` | | `200` list summary | `404`, `400` non-numeric id |

`page` starts at 0 (the address bar in the app starts at 1). A page past the end is `200` with no lists.

## Catalog

| Endpoint | Body | Success | Errors |
|---|---|---|---|
| `GET /items?categoryId=` | | `200` array | `400` |
| `GET /items/{id}/lists` | | `200` array of `id`, `name` | `400`, `404` |
| `POST /items` | item | `201` | `400`, `409` |
| `PUT /items/{id}` | item (replaces all fields) | `200` | `400`, `403`, `404`, `409` |
| `DELETE /items/{id}` | | `204` | `400`, `403`, `404` |
| `GET /categories` | | `200` array | |
| `POST /categories` | `name` | `201` | `400`, `409` |
| `PUT /categories/{id}` | `name` | `200` | `400`, `403`, `404`, `409` |
| `DELETE /categories/{id}` | | `204` | `400`, `403`, `404` |

| Status | Means |
|---|---|
| `400` | Invalid input, a non-numeric id, or an unknown `categoryId` in an item body |
| `403` | Not allowed on a default entry |
| `404` | Unknown id in the path, or unknown list or item when adding |
| `409` | Name already taken |

A wrong content type gives `415`. Unknown JSON fields are ignored on list creation and add-item.

## Request bodies

### Create list: `POST /shopping-lists`

| Field | Type | Required | Rules |
|---|---|---|---|
| `name` | string | yes | Not blank, at most 255. Saved as sent (the app trims it first). |
| `description` | string | no | At most 255. |

### Add item: `POST /shopping-lists/{listId}/items`

| Field | Type | Required | Rules |
|---|---|---|---|
| `itemId` | number | yes | An existing item. |
| `quantity` | whole number | no | At least 1. Missing or `null` means 1. Added to the line if the item is already there. |

Example, `POST /shopping-lists/3/items`:

```json
{ "itemId": 9, "quantity": 2 }
```

### Item: `POST /items`, `PUT /items/{id}`

| Field | Type | Required | Rules |
|---|---|---|---|
| `name` | string | yes | Trimmed, then not blank and at most 255. |
| `price` | decimal | yes | Decimals past 2 are cut. Then above 0 and at most 99999999.99. |
| `description` | string | no | At most 255. Not trimmed. `PUT` without it clears it. |
| `categoryId` | number | yes | An existing category. |

On a default item, `PUT` must send `name`, `description` and `categoryId` as they are now.

### Category: `POST /categories`, `PUT /categories/{id}`

| Field | Type | Required | Rules |
|---|---|---|---|
| `name` | string | yes | Trimmed, then not blank and at most 255. |

## Response bodies

Each `201` also has a relative `Location` header. None of those addresses can be fetched with `GET`.

### List summary: `POST /shopping-lists`, `PUT /shopping-lists/{listId}/favorite`

Also each entry of a page.

| Field | Type | Meaning |
|---|---|---|
| `id` | number | |
| `name` | string | |
| `description` | string or `null` | |
| `active` | boolean | |
| `favorite` | boolean | |
| `itemCount` | number | Number of lines, not the sum of quantities. |
| `totalPrice` | decimal | Price × quantity over all lines. `0.00` when empty. |

### List with items: `GET /shopping-list/{listId}`, `GET /shopping-lists/favorite`

All fields of the list summary, plus:

| Field | Type | Meaning |
|---|---|---|
| `items` | array of line | All lines, not paged, sorted by item name. |

Example, `GET /shopping-list/3`, with two of its four lines left out:

```json
{
  "id": 3,
  "name": "Lidl",
  "description": "Pasta night and coffee",
  "active": true,
  "favorite": false,
  "itemCount": 4,
  "totalPrice": 22.49,
  "items": [
    {
      "itemId": 11,
      "name": "Ground coffee 250g",
      "price": 4.99,
      "quantity": 1,
      "checked": false,
      "category": { "id": 6, "name": "Drinks", "userCreated": false }
    },
    {
      "itemId": 9,
      "name": "Spaghetti 500g",
      "price": 1.45,
      "quantity": 3,
      "checked": false,
      "category": { "id": 5, "name": "Pantry", "userCreated": false }
    }
  ]
}
```

### Line: `POST /shopping-lists/{listId}/items`

Also each entry of `items` in a list with items.

| Field | Type | Meaning |
|---|---|---|
| `itemId` | number | |
| `name` | string | Item name. |
| `price` | decimal | Current item price. There is no line total. |
| `quantity` | number | Quantity now on the list. |
| `checked` | boolean | In the basket. Always `false` today. |
| `category` | category | |

Example, the answer to the add-item request above. The list already had 3:

```json
{
  "itemId": 9,
  "name": "Spaghetti 500g",
  "price": 1.45,
  "quantity": 5,
  "checked": false,
  "category": { "id": 5, "name": "Pantry", "userCreated": false }
}
```

### Page: `GET /shopping-list-all?page=`

| Field | Type | Meaning |
|---|---|---|
| `shoppingLists` | array of list summary | |
| `page` | number | The requested page, from 0. |
| `size` | number | Always 10. |
| `totalElements` | number | Number of active lists. |
| `totalPages` | number | |

### Item: `GET /items`, `POST /items`, `PUT /items/{id}`

`GET /items` returns an array of these.

| Field | Type | Meaning |
|---|---|---|
| `id` | number | |
| `name` | string | |
| `price` | decimal | 2 decimals. |
| `description` | string or `null` | |
| `category` | category | |
| `userCreated` | boolean | `false` means default. |

### Category: `GET /categories`, `POST /categories`, `PUT /categories/{id}`

`GET /categories` returns an array of these. Also the `category` of an item or line.

| Field | Type | Meaning |
|---|---|---|
| `id` | number | |
| `name` | string | |
| `userCreated` | boolean | `false` means default. |

### List name: `GET /items/{id}/lists`

An array, one entry per list that has the item, inactive ones included.

| Field | Type | Meaning |
|---|---|---|
| `id` | number | |
| `name` | string | |

Both `DELETE` endpoints answer `204` with no body.

All sorting is by name ignoring case, then by id.

Back to the [start](../README.md)
