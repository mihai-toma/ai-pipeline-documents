## 2. Agent A clarity check (round 1)
Status: done

1. Presumption: "A React app" says nothing about the build tool. I would assume Vite (the current standard; Create React App is deprecated).
   Question: Which build tool and dev server: Vite, or something else (Next.js, CRA, Parcel)?

2. Presumption: The story does not say JavaScript or TypeScript. I would assume TypeScript, because the backend has typed contracts (the `model` records) that the frontend can mirror.
   Question: TypeScript or plain JavaScript?

3. Presumption: "A frontend folder" has no name or location. I would assume `frontend/` at the repository root, next to `src/` and `pom.xml`, as a separate npm project (own `package.json`), not inside the Maven `src/` tree and not built by Maven.
   Question: Is the folder `frontend/` at the repo root, and is it a standalone npm project that Maven does not build or package?

4. Presumption: "Able to call the backend" does not say how the browser reaches the backend. The backend (Spring on 8080) has no CORS config (I found none in `src/`). I would assume the dev server proxies API paths to `http://localhost:8080`, so no backend change (no CORS) is needed and the frontend uses relative URLs.
   Question: Should the frontend reach the backend through a dev-server proxy (no backend change), or through direct calls to `http://localhost:8080` with CORS added to the Spring app (a backend change in this task)? Is the 8080 port fixed, or should it be configurable (for example an env variable)?

5. Presumption: Nothing says how far "able to call the backend" must go. I would assume the minimum: a small API client module (a fetch wrapper with the base URL and JSON/error handling) plus the TypeScript types for the existing responses, and a visible proof that works, for example the app page showing the result of `GET /shopping-list-all` on startup. No real screens (those come in later tasks).
   Question: What is the acceptance bar? Just a client module, or also a throwaway proof (one call shown on the page, a "backend reachable" indicator)? Should the types cover all four endpoints now (`ShoppingListsResponse`, `ShoppingListResponse`, `ShoppingListDetailResponse`, `ShoppingListItemResponse`, `CreateShoppingListRequest`, `AddItemRequest`) or only what the proof uses?

6. Presumption: HTTP library is not named. I would assume the native `fetch` with no extra dependency (no axios).
   Question: Native `fetch`, or a library (axios, TanStack Query, SWR)? The same question applies to routing (react-router) and data caching: should this task install them, or leave them to the later screen tasks?

7. Presumption: The story does not say what else the setup includes. I would assume the plain Vite React template: no UI/CSS framework, no router, no state library, no linter/formatter beyond what the template ships, and the template demo content (logo, counter) removed.
   Question: Is a UI/CSS library (MUI, Tailwind, Bootstrap, none) chosen in this task or left to later ones? Is a linter/Prettier wanted? Should the template demo content be removed?

8. Presumption: Frontend tests are not mentioned. The project rule is that the implementer writes code only and does not write or run tests. I would assume no test runner (Vitest etc.) is set up.
   Question: Is a frontend test setup out of scope for this task?

9. Presumption: Run instructions are not mentioned. I would assume the human starts the backend with `./mvnw spring-boot:run` and the frontend with `npm install` then `npm run dev` in two terminals, and that the frontend gets a short README or section in `docs/` (docs are written by the doc-writer at the end of the story).
   Question: Is two separate processes the intended workflow? Should the frontend dev port be the default (5173), or fixed to something else? Is a root-level script that starts both wanted?

10. Presumption: Build output and dependencies must stay out of git. The root `.gitignore` has no `node_modules` or `dist` entry. I would assume a `.gitignore` inside `frontend/` (the Vite template ships one) covers them, and the root `.gitignore` is left alone.
    Question: Is a `frontend/.gitignore` enough, or should the root `.gitignore` change?

11. Presumption: The environment has Node 26.1.0 and npm 11.13.0. I would assume these are the versions to target, with the latest stable React (19) and the current Vite.
    Question: Is there a Node/React version you want pinned (for example an `engines` field or `.nvmrc`), or do I take the latest?

12. Presumption: Production serving (the Spring jar serving the built React files, or the frontend built by Maven) is not mentioned. I would assume it is out of scope: dev mode only.
    Question: Confirm that a production build and serving from Spring are out of scope?

13. Presumption: The existing endpoint paths are inconsistent (`/shopping-list/{id}`, `/shopping-list-all`, `/shopping-lists`, `/shopping-lists/{id}/items`). I would assume the client uses them exactly as they are and the backend paths are not changed.
    Question: Confirm the frontend adapts to the current paths and the backend API is not changed in this task? A proxy for these paths needs a prefix rule: I would list the four path prefixes (`/shopping-list`, `/shopping-lists`, `/shopping-list-all`) in the proxy config, or alternatively the client uses a `/api` prefix that the proxy strips. Which do you prefer? (The `/api` prefix would also fit a later Spring-served build.)

14. Presumption: Backend errors are returned as Spring's default error body (400/404/415). I would assume the API client only throws an error with the HTTP status and does not parse or show the body in this task.
    Question: Confirm the client's error handling is that minimal for now?

## 3. Gate 1: your answers (round 1)
Status: approved

Round 1. The human answered all 14 presumptions with the recommended defaults: Vite + TypeScript + native fetch, nothing else installed; frontend/ standalone npm project with its own .gitignore; dev proxy /api -> localhost:8080 (prefix stripped), backend unchanged; client + types for all six records + throwaway GET /shopping-list-all proof; no tests, no production serving; two terminals, default port 5173; latest versions, no pinning; minimal error handling (status only). Item 3 updated: frontend/ sits next to backend/. Refined written to refined.

## 4. Agent B implement (round 1)
Status: done

Files created (all under `frontend/`):
- Vite react-ts template output: `package.json`, `package-lock.json`, `index.html`, `.gitignore`, `.oxlintrc.json`, `tsconfig.json`, `tsconfig.app.json`, `tsconfig.node.json`, `src/main.tsx`
- `vite.config.ts`: react plugin plus dev proxy `/api` -> `http://localhost:8080`, `/api` prefix stripped
- `src/api/types.ts`: TypeScript types for the six backend records (`ShoppingListsResponse`, `ShoppingListResponse`, `ShoppingListDetailResponse`, `ShoppingListItemResponse`, `CreateShoppingListRequest`, `AddItemRequest`)
- `src/api/client.ts`: `fetch` wrapper (JSON in and out, throws `ApiError` with `status` on non-2xx, error body not read) and four functions: `createShoppingList`, `addItem`, `getShoppingList`, `getAllShoppingLists(page = 0)`. Relative URLs such as `/api/shopping-list-all?page=0`.
- `src/App.tsx`: throwaway page that calls `GET /shopping-list-all` on startup and shows the JSON, the error, or "Loading..."

Removed from the template: `src/App.css`, `src/index.css` (and its import), `src/assets/`, `public/` (favicon and icons, plus the favicon link in `index.html`), the template `README.md`. Page title changed to "Shopping List".

What I did:
- Nothing extra installed. Versions are the latest at scaffold time (React 19.3, Vite 8, TypeScript 7, `^` ranges as the template writes them), no pinning, no `engines`, no `.nvmrc`.
- Ran `npm install` to create the lockfile. Ran `tsc -b` and `oxlint` as a compile check; both clean. I did not write or run tests, and did not start the dev server against the backend.
- Backend and root `.gitignore` untouched.

Notes:
- The template ships `oxlint` and a `lint` script; kept as "linter the Vite template ships".
- The `build` script (`tsc -b && vite build`) is the template default. It was not changed, and a production build is out of scope.
- `description` and `quantity` in the request types are optional and nullable, matching the backend (`description` has no `@NotBlank`, `quantity` has only `@Min(1)`). `price` is `number` (BigDecimal serialized as a JSON number).

## 5. Agent C review (round 1)
Status: done

Implemented:
- `frontend/` is a standalone Vite + React 19 + TypeScript project with its own `package.json`, a committed-ready `package-lock.json` and the template `.gitignore` (covers `node_modules`, `dist`). The root `.gitignore` and `backend/` are unchanged (`git status backend` is clean).
- Dependencies are the template's only (react, react-dom, vite, plugin-react, typescript, oxlint, @types/*). No router, data library, HTTP library, UI framework or Prettier. No pinning, `engines` or `.nvmrc`.
- Template demo content is removed (`App.css`, `index.css`, `assets/`, `public/`, README). Title is "Shopping List".
- `vite.config.ts` proxies `/api` to `http://localhost:8080` and strips the prefix. Port 8080 is fixed. The Vite port is the default.
- `src/api/types.ts` has all six types. They match the Java records field by field: `Long` and `int` map to `number`, `BigDecimal price` to `number`, `String description` to `string | null`, `boolean` to `boolean`. The request types' optional or nullable `description` and `quantity` match the backend (no `@NotBlank` on `description`, `@Min(1)` only on `quantity`).
- `src/api/client.ts` has a `fetch` wrapper that sends and reads JSON. It throws `ApiError(status)` on non-2xx and does not read the error body. It has four functions with paths and verbs matching the controller: `POST /shopping-lists`, `POST /shopping-lists/{id}/items`, `GET /shopping-list/{id}`, `GET /shopping-list-all?page=`. All go through relative `/api` URLs.
- `src/App.tsx` is a throwaway page. It calls `getAllShoppingLists()` on startup and shows Loading, the error message, or the JSON.
Not implemented:
- none
Not covered:
- The dev server was not run against the backend. The proxy and the proof page have not been checked end to end (the implementer said so too). Only `tsc -b` and `oxlint` were run, and they were clean.
- No frontend tests (out of scope per `refined`).
- The run workflow (two terminals) is not written down anywhere yet. That is for the doc-writer at the end of the story.
Edge cases:
- `request()` calls `response.json()` on every 2xx. A 2xx with an empty body would throw. All four current endpoints return a JSON body, so this is fine today.
- `getAllShoppingLists` sends only `page`. The controller has no other param, so nothing is missing. A negative page gives a 400 and surfaces as an `ApiError(400)`.
- A network failure (backend down) rejects with a `TypeError`, not `ApiError`. `App.tsx` shows its message, so the proof still displays something.
- `useEffect` has no abort or cancel. `StrictMode` runs it twice in dev, which is harmless for a GET and a throwaway page.
- The `build` script (`tsc -b && vite build`) and the `lint` script are the template defaults, kept as allowed. The production build is out of scope and was not changed.
- `price: number` can lose precision for large `BigDecimal` values. This is not an issue for shopping prices.

## 6. Gate 2: your decision (round 1)
Status: approved

Round 1. The human reviewed the reviewer report and said task 06 is correct as it is. No fixes or additions: the optional edge-case hardening (empty 2xx body, network failure as ApiError, abort on the startup call) is left out. The end-to-end run against the backend was not done.
