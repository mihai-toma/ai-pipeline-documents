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
- Over-explaining: an explanation of something a developer already knows, for example what a REST endpoint is.

## Redundant summaries

- Repeated: the same fact is stated in more than one section within the scope. Name the places and say which one to keep.
- Overlapping: two notes cover the same point and the second adds nothing new. Say which to cut.

## Diagram clutter (Mermaid diagrams)

- Unnecessary node: if it is removed, the flow the doc describes stays the same.
- Overly granular: several steps that the doc's text treats as one step.
- Decorative: styling, colors, icons or labels that carry no meaning.
