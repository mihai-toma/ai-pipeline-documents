---
name: claim-check
description: Procedure for verifying docs against the refined spec and the code. Use when checking docs for unsupported, contradicted or missing claims.
---

# Claim check

## Scope

- A single task: only the sections the `doc-writer` changed in that task. They are listed in the `doc-writer` section of the task's `steps.md` file.
- A story with several tasks (the task folder is inside `development/stories/<story-name>/`): everything the story's tasks changed in the docs. Also read the `doc-writer` sections in the `steps.md` files of the story's other tasks.

Procedure steps 3 and 4 also look at the other pages in `docs/`, only for what they name. Start from the index in `docs/README.md`. Older entries in `docs/changelog.md` are history: leave them out.

For a bug with no `refined.md`, the bug file stands in for `refined.md` wherever this skill mentions it.

## What a claim is

A statement in the docs that can be checked against `refined.md` or the code, such as:

- a function, file, field or endpoint that exists
- a behaviour, for example "the list is limited to 20 favorites"
- a step in a business flow, for example "the order is created, then the stock is updated"
- a count or a total: the number of endpoints, the tests per class, the seed totals

Statements about intent or opinion are not claims. Skip them.

## Procedure

1. List the claims in the scope.
2. For each claim, look for support in `refined.md` and the code. If nothing supports it, it is `unsupported`. If `refined.md` or the code says otherwise, it is `contradicted`.
3. For each requirement in `refined.md`, check that the docs cover it, in scope or on another page. If no page does, it is `missing`.
4. Search the other pages for statements the change made untrue, for example "lists cannot be deleted" after a task that adds deleting lists. Each one is `contradicted`. For a story, the change is what all its tasks changed: read their `refined.md` files and the `implementer` sections of their `steps.md` files.
5. In each finding's Detail, name the file where `refined.md` or the code says otherwise, or say where you looked and found nothing.

Supported claims stay out of the report.
