# Future improvements for the pipeline

Ideas from the review on 2026-12-23. None of them is done yet. The order of the steps stays as it is.

## 1. Resume in the docs steps

Where: `skills/pipeline/SKILL.md`, the Resume table. Two new rows:

| Last section | What you do |
|---|---|
| one checker, `done`, and the other has not reported in this round | run the other one, then gate 3 |
| `doc-writer`, `done`, after a gate 3 `change requested` | go to gate 3, do not start the checkers |

## 2. No gate without its reports

Where: `scripts/steps.ps1`, the `add` command.

- `add gate-2` is refused if the `steps.md` file has no `reviewer` section with status `done`.
- `add gate-3` is refused if the `bloat-checker` or the `claim-checker` section is missing or not `done`.
- `gate-1` stays as it is, because a bug can skip the clarity check.

It checks only that a report exists, not that it is from the latest round, because a small fix does not always get a second review.

Why: the bloat report of task `03-BE-get-all-shopping-lists` never reached its `steps.md` file, and in story `02-FS-list-layout` a gate 2 was written before the review arrived.

Add tests for the refusals to `scripts/steps.tests.ps1`, adjust the existing tests that write a gate without a report, and run both smoke tests.

## 3. Test-driven development for the implementer

Where: `agents/implementer.md`.

When the human says yes to tests at gate 1, the implementer uses the `superpowers:test-driven-development` skill: write a failing test first, then the code that makes it pass. When the human says no, nothing changes.

To check first:

- The implementer has no `Skill` tool, so the skill has to be loaded another way, for example in the `skills:` list of the agent file. Check that this works for a skill that comes from a plugin.
- The frontend has no test runner, so this works only for the backend until one is added.

## 4. Browser tests for the frontend tasks

Where: `frontend/` (the tests), `agents/implementer.md` and `agents/reviewer.md`.

For `FE` and `FS` tasks, add tests that open the app in a real browser, click through the page and check that everything works. For example: create a list, add an item, mark a favorite, add and delete an item in the catalog.

- Tool: Playwright or Selenium. Suggestion: Playwright, because its tests can be in TypeScript like the frontend, it can start the backend and the frontend itself, and it can take screenshots.
- The implementer writes the tests for the screens the task changes, when the human says yes to tests at gate 1.
- The reviewer runs them and puts the result in its report, with the paths of the screenshots, so the human can see the page at gate 2.

Why: no review so far has checked the UI in a browser, and the catalog page of story `03-FS-custom-items-and-categories` took four rounds at gate 2, mostly over its layout. The tests check that the page works. The look is still for the human to judge, from the screenshots.

To decide first: it is a new dependency in `frontend/`, and it downloads a browser.
