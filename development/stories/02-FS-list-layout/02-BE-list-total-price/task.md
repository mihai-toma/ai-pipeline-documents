# 02-BE-list-total-price

Scope: Backend: the list responses carry the total price of the list (sum of item price x quantity).

Decisions from the human (before gate 1):
- The total is needed next to the list name, both in the list on the left and in the header of the chosen list (task 03 shows it), so the list responses (get-all, create, mark-favorite, get-one, get-favorite) need it, not only the detail view.
