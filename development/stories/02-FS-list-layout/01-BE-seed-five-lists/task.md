# 01-BE-seed-five-lists

Scope: Backend: the seed data becomes 5 lists with other names, each with a few items, and the existing backend tests are updated to match.

Decisions from the human (before gate 1):
- The 5 lists are named: Grandma's list, Mother, Lidl, Kaufland, Aldi.
- Each list gets a few catalog items (so totals are not all 0.00).
- The existing backend tests that assume 20 lists, 2 pages of 10 and the old names (for example `GetAllShoppingListsIntegrationTest`) are updated so `./mvnw verify` stays green. This is a deliberate exception to the rule that the implementer writes no tests.
