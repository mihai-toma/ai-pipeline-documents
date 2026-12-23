# Running and testing

## Run

You need Java 21 and Node.js 22.22 or newer: see [Requirements](../../README.md#requirements).

Two terminals:

```
cd backend && ./mvnw spring-boot:run
cd frontend && npm install && npm run dev
```

Open `http://localhost:5173`. The backend must be on port 8080: the proxy in `frontend/vite.config.ts` points there, and the backend has no CORS setup.

Maven does not build the frontend, and Spring does not serve it.

## Commands

| Where | Command | Does |
|---|---|---|
| `backend/` | `./mvnw verify` | Build and all tests |
| `backend/` | `./mvnw test -Dtest=ClassName` | One test class |
| `frontend/` | `npm run lint` | Lint |
| `frontend/` | `npm run build` | Type check and build |

## Tests

Backend only. The frontend has none.

The integration tests call the endpoints with `MockMvc` against the real H2 database and seed data. Each test is rolled back.

| Class | Covers | Tests |
|---|---|---|
| `CreateShoppingListIntegrationTest` | create a list | 7 |
| `GetAllShoppingListsIntegrationTest` | paging and sorting | 11 |
| `AddItemToListIntegrationTest` | add an item | 16 |
| `GetShoppingListIntegrationTest` | get one list | 13 |
| `TotalPriceIntegrationTest` | totals in every list response | 7 |

There is also one context-load test.

Watch out for:

- **No tests** for the item and category endpoints. Favorite is tested only for its totals.
- **Seed data is part of the tests.** Changing `data.sql` can break them.
- **Rollback hides commit-time behaviour.**

Next: [Data model](data-model.md)
