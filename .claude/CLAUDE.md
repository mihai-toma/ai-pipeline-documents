# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Rules for this project

- Do not assume. If you need to assume something, ask the user first.

## Project

Spring Boot 4.2.0 / Java 21 / Maven app (`org.sandbox.modules.shoppinglistsandbox`, starter `spring-boot-starter-webmvc`). It is a sandbox that builds a shopping-list API task by task through the agent pipeline in `.claude/` (below). Sources are under `backend/src`. Layers live in sub-packages of the base package: `entity`, `model` (request/response records), `repository`, `service`, `controller`. Storage is in-memory H2 with Spring Data JPA (seeded by `data.sql`), with Lombok and Bean Validation. The backend has integration tests for the shopping-list endpoints (MockMvc against the seeded H2 database) and a context-load test. The item and category endpoints and the frontend have no tests.

## App commands

The Maven project is in `backend/` (`frontend/` is the React app). Run these from `backend/`, using the Maven wrapper (Windows: `mvnw.cmd`, Git Bash: `./mvnw`):

- Run: `./mvnw spring-boot:run`
- Build + all tests: `./mvnw verify`
- Single test: `./mvnw test -Dtest=ShoppingListSandboxApplicationTests` (or `Class#method`)

The frontend has a linter: run `npm run lint` from `frontend/`. The backend has none.

## Task pipeline (`.claude/`)

Work is done as tasks run through the `pipeline` skill: subagents do the steps, and a human approves three gates. Agents: `clarity-checker` → `implementer` → `reviewer` → `doc-writer` → `bloat-checker` + `claim-checker`. Read `.claude/skills/pipeline/SKILL.md` before running or resuming a task.

- **Task folders:** `development/tasks/<name>/` (story in a `task.md` file), `development/bugfix/<name>/` (one `.md`/`.txt` bug file instead of `task.md`), `development/stories/<story>/<task>/` for multi-task stories. Every task, story and bug folder is named `<number>-<TYPE>-<description>`: a two-digit number, a type in all caps (`BE`, `FE`, `FS` for both, `DEVOPS` or any other that fits) and a lowercase hyphenated description, for example `01-BE-shopping-list-model`. Numbering starts at `01` separately for tasks, stories, bugs and the tasks inside each story. `refined.md` (the spec) and `steps.md` (the log) live in the same folder. `development/tasks/` holds tasks 01-05 (shopping-list API, all done); `development/stories/` holds `01-FS-react-shopping-list` (7 tasks, the React frontend), `02-FS-list-layout` (3 tasks) and `03-FS-custom-items-and-categories` (2 tasks). Docs are in `docs/`: `README.md` (the index), `functional/` (what the app does), `technical/` (how it works) and `changelog.md`.
- **Stories:** `steps start development/stories/<story>` is run once. The tasks go one at a time in number order, each with its own gates 1 and 2 and its own `steps.md` file. `steps` picks the current task: the lowest-numbered one that is not finished (gate-2 approved; for the last task, gate-3 approved). Docs, the two checkers and gate 3 run once, on the last task, for the whole story. See the `pipeline` skill, Stories.
- **Gate 1:** the `clarity-checker` lists presumptions, then the orchestrator takes the human through them with the `superpowers:brainstorming` skill and writes the result into `refined.md` only (no separate spec file, no commit, no plan).
- **`steps.md` file:** an append-only log written only through `.claude/scripts/steps.ps1`. Commands: `start <folder>` (sets `.claude/active-task`; a task folder or a story folder), `current` (prints the current task folder), `add <role> --round N --status done|blocked|change requested` (text on stdin), `check <gate>`, `approve <gate>`. Invoke as `powershell -File .claude/scripts/steps.ps1 <command>`. Section headers and step numbers are defined by the `$roles` table in that script; the `pipeline` skill's workflow numbering must stay in sync with it.
- **Human-only commands:** `steps start` and `steps approve` are run by the human. `gate-hook.ps1` (a `PreToolUse` hook on `Agent|Bash|PowerShell`, wired in `.claude/settings.json`) blocks Claude from running them. It also blocks `implementer` until `gate-1` is approved and `doc-writer` until `gate-2` is approved. Don't work around a block; tell the human.
- **Roles:** the implementer writes code, and writes and runs tests only if the human asks for them (the pipeline asks at gate 1). The doc-writer edits only under `docs/`, with diagrams in Mermaid. The checkers are report-only. Agents record results with the `steps-format` skill.

## Testing the pipeline scripts

Smoke tests build a throwaway project in the temp folder:

```
powershell -File .claude/scripts/steps.tests.ps1
powershell -File .claude/scripts/gate-hook.tests.ps1
```

Run both after changing `steps.ps1` or `gate-hook.ps1`.
