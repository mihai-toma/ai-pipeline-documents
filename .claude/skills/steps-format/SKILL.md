---
name: steps-format
description: How to write a pipeline step's result into the task's steps.md file with `steps add`. Use when you finish a pipeline step and need to record its result.
---

# Writing your result into the steps.md file

The task folder is the one the orchestrator names in the prompt (the folder in `.claude/active-task` if it names none). Its `steps.md` file is the log of the whole task. `steps add` finds the right `steps.md` file itself, also in a story.

1. Write your result with `powershell -File .claude/scripts/steps.ps1 add <role> --round N --status done`, with the result on stdin.
   - `<role>` is your agent file name, for example `reviewer`.
   - `N` is the round number the orchestrator gave you in its prompt.
2. Write the result verbatim, as you would present it, not summarized.
3. If you could not finish, use `--status blocked` and say why in the text.
4. Only the human runs the `approve` and `start` commands of `steps.ps1`. Leave both to the human.
