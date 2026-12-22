# 03-FE-list-and-detail-layout

Scope: Frontend: lists on the left, the chosen list in the middle, and the total price next to the list name.

Decisions from the human (before gate 1):
- Left column: the lists (with the create form, paging and the Favorite card). It stays visible when a list is chosen.
- Middle: the chosen list, with its items and the add-item form. The URL stays `/lists/:id` so Back, reload and links keep working. With nothing chosen, the middle shows "Select a list". The "Back to lists" button goes away. The stars stay on the left cards and next to the name in the middle.
- The total price is shown next to the list name, both on each list on the left and in the header of the chosen list in the middle.
