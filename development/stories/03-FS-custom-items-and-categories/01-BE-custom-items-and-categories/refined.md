# 01-BE-custom-items-and-categories

Scope: Backend: users can add their own items to the catalog, items have a category, users can add their own categories, and the catalog can be filtered by category.

## Categories

- The default categories are Dairy & eggs, Bakery, Fruit & vegetables, Meat, Pantry, Drinks, Other. They are stored in their own table and seeded.
- The sample items get these categories:
  - Dairy & eggs: Whole milk 1L, Eggs (12), Cheddar cheese, Butter 250g, Natural yogurt 500g
  - Bakery: White bread
  - Fruit & vegetables: Apples 1kg, Bananas 1kg, Tomatoes 1kg, Onions 1kg, Potatoes 2kg
  - Meat: Chicken breast 500g
  - Pantry: Basmati rice 1kg, Spaghetti 500g, Corn flakes 500g, Olive oil 500ml, Dark chocolate 100g
  - Drinks: Ground coffee 250g, Green tea (20 bags), Orange juice 1L
- A user can add their own category when the one they need does not exist. It is a separate step, done before creating the item; creating an item never creates a category.
- `GET /categories` returns all categories, each with its id, name and whether the user created it.
- `POST /categories` adds one. `PUT /categories/{id}` renames and `DELETE /categories/{id}` deletes a user-created one.
- Deleting a category moves its items to `Other`; no item is deleted.

## Items

- `POST /items` adds an item to the catalog (201, `Location: /items/{id}`). Adding it to a list stays a separate call.
- `PUT /items/{id}` changes a user-created item (name, price, description, category). A new price also changes the totals of the lists that have the item.
- `DELETE /items/{id}` deletes a user-created item, even when it is on lists, and removes it from those lists.
- `GET /items/{id}/lists` returns the lists (id and name) the item is on, so the user can be warned before deleting.
- `GET /items` returns each item's category and whether the user created it. `GET /items?categoryId={id}` returns only that category's items; an unknown id gives an empty array.
- List lines carry the item's category. Lists stay flat and sorted by name; the frontend does the grouping.

## Rules

- Default categories and items cannot be edited or deleted (403). An unknown id in the path gives 404.
- A new or edited item must have a category; a missing or unknown one gives 400. A description is optional, at most 255 characters.
- Item name: required, not blank, trimmed, at most 255 characters. Price: required, at most 8 integer digits. Decimals beyond 2 are cut off, not rounded (1.509 becomes 1.50), and the result must be greater than 0.
- Category name: required, not blank, trimmed, at most 255 characters.
- A duplicate item or category name (trimmed, ignoring case) gives 409, on create and on edit. The check is in the service only, so two simultaneous requests could both get through.

## Out of scope

- Filtering a list's items by category.
- Writing new tests. Existing tests that this task breaks are fixed (the human's decision at gate 2).

## Note for task 02

- Its story does not yet mention editing, deleting or filtering the catalog by category (when adding an item to a list, pick a category and see only its items).
- Before deleting an item that is on lists, ask "are you sure you want to delete this, it exists in your list: <list names>". With more than 5 lists, say it is in more than 5 lists instead of naming them.
