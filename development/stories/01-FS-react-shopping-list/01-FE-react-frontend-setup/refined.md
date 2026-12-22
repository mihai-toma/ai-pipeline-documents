# 01-FE-react-frontend-setup (refined)

Scope: A React app in a frontend folder, able to call the backend.

## Decisions (gate 1, round 1)

**Location and tooling**
- The app is in `frontend/` at the repo root, next to `backend/`. It is a standalone npm project (own `package.json`). Maven does not build or package it.
- Vite with the React template, TypeScript, latest stable React and Vite. No version pinning (no `engines`, no `.nvmrc`). `package-lock.json` is committed.
- Nothing else is installed: no router, no data library (TanStack Query, SWR), no HTTP library (native `fetch`), no UI/CSS framework, no Prettier, no linter beyond what the Vite template ships. Later tasks add what they need.
- The template demo content (logo, counter, sample CSS and assets) is removed.
- `frontend/.gitignore` (shipped by the Vite template) covers `node_modules` and `dist`. The root `.gitignore` is not changed.

**Reaching the backend**
- The dev server proxies `/api/*` to `http://localhost:8080` and strips the `/api` prefix. The client uses relative URLs such as `/api/shopping-list-all`.
- The backend is not changed in this task: no CORS config, no path changes. The existing paths are used as they are: `POST /shopping-lists`, `POST /shopping-lists/{listId}/items`, `GET /shopping-list/{listId}`, `GET /shopping-list-all`.
- Port 8080 is fixed in the proxy config. The frontend uses the default Vite port (5173).

**What is built**
- A small API client module: a `fetch` wrapper that sends and reads JSON, and throws an error carrying the HTTP status when the response is not 2xx. It does not parse or show the error body.
- TypeScript types for all six backend request/response records: `ShoppingListsResponse`, `ShoppingListResponse`, `ShoppingListDetailResponse`, `ShoppingListItemResponse`, `CreateShoppingListRequest`, `AddItemRequest`, mirroring `backend/src/main/java/org/sandbox/modules/shoppinglistsandbox/model`.
- Client functions for all four endpoints.
- A throwaway proof on the app page: on startup it calls `GET /shopping-list-all` and shows the result (or the error). No real screens (those come in task 02 onward).

**Run workflow**
- Two terminals. Backend: `cd backend && ./mvnw spring-boot:run`. Frontend: `cd frontend && npm install && npm run dev`. No root script that starts both.

**Out of scope**
- Frontend tests and a test runner (the implementer writes code only and does not write or run tests).
- Production build, serving the built files from Spring, Maven building the frontend.
- Any backend change.
- Docs: written by the doc-writer at the end of the story, not in this task.
