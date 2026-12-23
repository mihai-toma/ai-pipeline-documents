# Shopping List Sandbox

A sandbox that builds a shopping-list app (Spring Boot API in `backend/`, React app in `frontend/`) one task at a time through an agent pipeline. This file describes how to start the app and how the pipeline works. The pipeline lives in `.claude/` and is run from Claude Code on Windows (PowerShell).

## Requirements

- Java 21
- Node.js 22.22 or newer, with npm

Maven does not need to be installed: the Maven wrapper in `backend/` downloads it.

## Build the app

Both blocks start from the project root.

Backend (removes old output, compiles, runs the tests and writes the jar to `backend/target/`):

```powershell
cd backend
.\mvnw.cmd clean install
```

Frontend (installs the packages, type-checks and writes the files to `frontend/dist/`):

```powershell
cd frontend
npm install
npm run build
```

## Start the app

Build first, then use two PowerShell terminals, both starting from the project root.

Backend, on `http://localhost:8080`:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Frontend:

```powershell
cd frontend
npm run dev
```

Open the address Vite prints, normally `http://localhost:5173`. The frontend forwards its API calls to the backend on port 8080, so the backend must be running too.

The database is in memory: anything you add is lost when the backend restarts, and the data from `data.sql` is loaded again.

## The idea

Each piece of work is a **task**: a folder with a short story. Subagents do the steps (clarify, implement, review, document, check the docs). A human approves at three **gates**. No agent can approve a gate, and the next step cannot start until the gate before it is approved. Every step writes its result into one append-only log, the task's `steps.md` file.

```mermaid
flowchart TD
    S[task.md story] --> A[clarity-checker<br/>lists presumptions]
    A --> G1{{Gate 1<br/>answer the questions,<br/>refined spec}}
    G1 -->|another check| A
    G1 -->|approved| B[implementer]
    B --> C[reviewer]
    C --> G2{{Gate 2<br/>review report}}
    G2 -->|change requested| B
    G2 -->|approved| D[doc-writer]
    D --> E[bloat-checker + claim-checker]
    E --> G3{{Gate 3<br/>review docs}}
    G3 -->|change requested| D
    G3 -->|approved| Z[Task complete]
```

## Steps and who does them

| # | Step | Who | What it does |
|---|---|---|---|
| 1 | Story | human | Writes `task.md` in the task folder. |
| 2 | Clarity check | `clarity-checker` | Reads the story, the relevant code and `docs/`. Lists every presumption as a question. |
| 3 | **Gate 1** | human + orchestrator | The orchestrator takes the human through the questions (with the `superpowers:brainstorming` skill) and writes the answers into `refined.md`, the spec. |
| 4 | Implement | `implementer` | Implements `refined.md`. Writes and runs tests only if the human asked for them at gate 1 or gate 2. |
| 5 | Review | `reviewer` | A separate, read-only agent. Reports what is implemented, not implemented, not covered, and edge cases. |
| 6 | **Gate 2** | human | Says what to fix or add, or accepts. A fix sends the work back to step 4 as the next round. |
| 7 | Docs | `doc-writer` | Updates `docs/` (diagrams in Mermaid) and adds an entry on top of `docs/changelog.md`. It edits only under `docs/`. |
| 8 | Doc checks | `bloat-checker`, `claim-checker` | Report only. The bloat check finds filler, redundant summaries and diagram clutter. The claim check finds doc claims that `refined.md` and the code do not support (`unsupported`, `contradicted`, `missing`). |
| 9 | **Gate 3** | human | Reviews the docs and both reports. A problem sends the work back to the `doc-writer` as the next round. After the fixes, the human is asked whether to run the two checkers again or approve. |

The **orchestrator** is the `pipeline` skill (`.claude/skills/pipeline/SKILL.md`). It is the main Claude session: it launches the agents, shows their reports at each gate, and is the only one who talks to the human. Gates repeat with no limit. The human decides when a gate is done.

## The files of a task

```
development/
  tasks/<task>/               a single task
  stories/<story>/<task>/     a task that belongs to a story
  bugfix/<bug>/               a bug
    task.md                   the story (a bug has one .md or .txt bug file instead)
    refined.md                the spec: the story plus the human's answers, rewritten whole each round
    steps.md                  the log of the whole task
```

Task, story and bug folders are named `<number>-<TYPE>-<description>`, for example `01-BE-shopping-list-model`:

- `<number>`: two digits. Tasks, stories, bugs and the tasks inside each story are each numbered from `01`.
- `<TYPE>`: all caps. `BE`, `FE`, `FS` (both), `DEVOPS` or any other that fits; the list is not fixed.
- `<description>`: lowercase words joined by hyphens.

`steps.md` is written only through `.claude/scripts/steps.ps1`. Each section has a header with the step number, the role and the round, then a status:

```
## 5. Agent C review (round 1)
Status: done

Implemented:
- ...
```

Statuses are `done`, `blocked` and `change requested`. Gate sections end up `approved` once the human approves them. A `blocked` section stops the pipeline until the human says what to do.

## Gates and enforcement

The human runs two commands themselves:

```
powershell -File .claude/scripts/steps.ps1 start development/tasks/<number>-<TYPE>-<description>
powershell -File .claude/scripts/steps.ps1 approve gate-1      # also gate-2, gate-3
```

The rest of the commands are used by the agents:

| Command | Use |
|---|---|
| `start <folder>` | Human only. Sets `.claude/active-task` to a task folder or a story folder. |
| `current` | Prints the current task folder (for a story, the lowest-numbered unfinished task). |
| `add <role> --round N --status done\|blocked\|change requested` | Appends a section to `steps.md` (text on stdin). It cannot write `approved`. |
| `check <gate>` | Succeeds only when the latest round of the gate is approved. |
| `approve <gate>` | Human only. Turns the latest round of the gate into `approved`. A `change requested` round cannot be approved: the work goes back and the next round creates a new gate section. |

`.claude/scripts/gate-hook.ps1` is a `PreToolUse` hook on `Agent|Bash|PowerShell` (wired in `.claude/settings.json`). It blocks:

- `implementer` until `gate-1` is approved
- `doc-writer` until `gate-2` is approved
- any agent run when there is no active task
- Claude running `steps ... approve` or `steps ... start`

A block is not worked around. Claude tells the human instead.

## Stories

A story is a folder with several numbered task folders (`01-...`, `02-...`). The human runs `steps start development/stories/<story>` once. Then:

- Tasks go one at a time, in number order. Each has its own gate 1, gate 2 and `steps.md` file.
- A task is finished when its gate 2 is approved. The last task is finished when its gate 3 is approved.
- Docs (steps 7 to 9) run once, on the last task, for the whole story. The `doc-writer` reads the other tasks' `refined.md` and `steps.md` files and writes one changelog entry for the story.
- When the last gate 3 is approved, `steps` reports "Story complete".

Current stories: `01-FS-react-shopping-list` (7 tasks), `02-FS-list-layout` (3 tasks) and `03-FS-custom-items-and-categories` (2 tasks). Tasks 01-05 (the shopping-list API) are single tasks under `development/tasks/`.

## Bugs

A folder under `development/bugfix/` is a bug. The workflow is the same, with two questions from the orchestrator:

- Before step 2: "Does this bug need refinement?" If no, steps 2 and 3 are skipped, `gate-1` is written as "no refinement", and the bug file stands in for `refined.md`.
- At gate 2, when the fix is correct: "Does this fix need docs?" If no, the bug is done when gate 2 is approved.

## Running a task

1. Put the story in `development/tasks/<number>-<TYPE>-<description>/task.md` (or create a story folder, or a bug folder).
2. In Claude Code, type `/pipeline development/tasks/<number>-<TYPE>-<description>`. The orchestrator shows the `steps start` command.
3. Run the `steps start` command yourself, then call `/pipeline` again.
4. Answer the questions at gate 1, then run `steps approve gate-1`. Repeat for gates 2 and 3.
5. To resume after a break, call `/pipeline`. The orchestrator reads the last section of `steps.md` and continues from there.

## What is where in `.claude/`

| Path | Contents |
|---|---|
| `CLAUDE.md` | Project guidance for Claude Code. |
| `agents/` | The six subagents: `clarity-checker`, `implementer`, `reviewer`, `doc-writer`, `bloat-checker`, `claim-checker`. |
| `skills/pipeline/` | The orchestrator workflow. |
| `skills/steps-format/` | How agents write their result into `steps.md`. |
| `skills/bloat-check/`, `skills/claim-check/` | The procedures the two checkers follow. |
| `scripts/steps.ps1` | The `steps` commands. |
| `scripts/gate-hook.ps1` | The gate hook. |
| `scripts/*.tests.ps1` | Smoke tests for the two scripts. |
| `settings.json` | Wires the hook. |
| `active-task` | The task or story that is active. Local state. |

After changing `steps.ps1` or `gate-hook.ps1`, run both smoke tests (they build a throwaway project in the temp folder):

```
powershell -File .claude/scripts/steps.tests.ps1
powershell -File .claude/scripts/gate-hook.tests.ps1
```

The step numbers and headers are defined in the `$roles` table in `steps.ps1`. The numbering in the `pipeline` skill must stay in sync with it.

## The app

The Maven project is in `backend/` and the React app is in `frontend/`. Docs are in `docs/`, with [`docs/README.md`](docs/README.md) as the index: `functional/` (what the app does), `technical/` (how it works) and `changelog.md`. To run or build the app, see [Build the app](#build-the-app) and [Start the app](#start-the-app).
