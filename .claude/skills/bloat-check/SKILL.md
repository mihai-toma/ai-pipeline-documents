---
name: bloat-check
description: Tests for bloat in docs and Mermaid diagrams: filler, redundant summaries, diagram clutter. Use when checking docs for bloat.
---

# Bloat check

## Scope

- A single task: only the sections the `doc-writer` changed in that task. They are listed in the `doc-writer` section of the task's `steps.md` file.
- A story with several tasks (the task folder is inside `development/stories/<story-name>/`): everything the story's tasks changed in the docs. Also read the `doc-writer` sections in the `steps.md` files of the story's other tasks.
- The scope is never all of `docs/`.

## Filler

- Introduction: a paragraph before the content that only says what the section will cover.
- Conclusion: a closing paragraph that only repeats the section or says generic things like "this makes the system more robust".
- Over-explaining, on any page:
  - a verbose definition of a subject, or something simple spread over many lines. Say how to shorten it.
  - an explanation of something the page's reader already knows, for example what a REST endpoint is on a technical page. The readers of `docs/functional/`, except `ui-details.md`, are not developers: a short explanation of a term or an idea is not bloat there.

## Redundant summaries

- Repeated: the same fact is stated in more than one section within the scope. Name the places and say which one to keep. Exception: `docs/technical/api.md` may repeat a limit or a rule from `docs/functional/business-rules.md` as a field rule or an error, because the reference must be complete.
- Overlapping: two notes cover the same point and the second adds nothing new. Say which to cut.

## Diagram clutter (Mermaid diagrams)

- Unnecessary node: if it is removed, the flow the doc describes stays the same.
- Overly granular: several steps that the doc's text treats as one step.
- Decorative: styling, colors, icons or labels that carry no meaning.
