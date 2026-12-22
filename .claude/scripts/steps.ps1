# Helper for the task's `steps.md` file. Commands: start, add, check, approve, current.
# Called as: powershell -File .claude/scripts/steps.ps1 <command> ...
# Exit code 0 on success, 1 on any failure. Failure messages go to stderr.
$ErrorActionPreference = 'Stop'

$root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$activeFile = Join-Path $PSScriptRoot '..\active-task'
$utf8 = New-Object Text.UTF8Encoding($false)
$self = 'powershell -File .claude/scripts/steps.ps1'

function Fail($msg) { [Console]::Error.WriteLine($msg); exit 1 }

# role -> step number from the workflow list, and the header text
$roles = @{
    'clarity-checker' = @(2, 'Agent A clarity check')
    'gate-1'          = @(3, 'Gate 1: your answers')
    'implementer'     = @(4, 'Agent B implement')
    'reviewer'        = @(5, 'Agent C review')
    'gate-2'          = @(6, 'Gate 2: your decision')
    'doc-writer'      = @(7, 'doc-writer drafts docs')
    'bloat-checker'   = @(8, 'bloat-checker')
    'claim-checker'   = @(8, 'claim-checker')
    'gate-3'          = @(9, 'Gate 3: your review')
}
$gates = 'gate-1', 'gate-2', 'gate-3'

function Get-Header($role, $round) { "## $($roles[$role][0]). $($roles[$role][1]) (round $round)" }

# A story folder is development/stories/<story>: it holds the task folders of the story.
function Test-Story($rel) { $rel -match '^development/stories/[^/]+$' }

# True when the latest round of the gate in this task's steps.md file is approved.
function Test-GateApproved($taskDir, $gate) {
    $path = Join-Path $taskDir 'steps.md'
    if (-not (Test-Path $path)) { return $false }
    $lines = [IO.File]::ReadAllLines($path, $utf8)
    $best = Find-Latest $lines $gate
    ($null -ne $best) -and ($lines[$best.Index + 1] -eq 'Status: approved')
}

# The current task of a story: the lowest-numbered task folder that is not finished.
# A task is finished when its gate-2 is approved; the last task, when its gate-3 is approved
# (the docs for the whole story are written there).
function Get-StoryTask($storyDir, $rel) {
    $tasks = @(Get-ChildItem $storyDir -Directory | Sort-Object Name)
    if ($tasks.Count -eq 0) { Fail "The story folder has no task folders: $rel" }
    for ($i = 0; $i -lt $tasks.Count; $i++) {
        $gate = if ($i -eq $tasks.Count - 1) { 'gate-3' } else { 'gate-2' }
        if (-not (Test-GateApproved $tasks[$i].FullName $gate)) { return $tasks[$i].FullName }
    }
    Fail "Story complete: every task of $rel is approved."
}

function Get-TaskDir {
    if (-not (Test-Path $activeFile)) { Fail "No active task. Run: $self start <task-folder>" }
    $rel = (Get-Content -Raw $activeFile).Trim()
    if (-not $rel) { Fail "No active task. Run: $self start <task-folder>" }
    $dir = Join-Path $root $rel
    if (-not (Test-Path $dir -PathType Container)) { Fail "Active task folder not found: $rel" }
    if (Test-Story $rel) { return (Get-StoryTask $dir $rel) }
    $dir
}

# Index and round of the latest round of a role's section, or $null.
function Find-Latest($lines, $role) {
    $n = $roles[$role][0]
    $t = [regex]::Escape($roles[$role][1])
    $best = $null
    for ($i = 0; $i -lt $lines.Count; $i++) {
        if ($lines[$i] -match "^## $n\. $t \(round (\d+)\)$") {
            $r = [int]$Matches[1]
            if ($null -eq $best -or $r -gt $best.Round) { $best = @{ Index = $i; Round = $r } }
        }
    }
    $best
}

function Get-GateSection($gate) {
    if ($gates -notcontains $gate) { Fail "Unknown gate '$gate'. Gates: $($gates -join ', ')" }
    $dir = Get-TaskDir
    $path = Join-Path $dir 'steps.md'
    if (-not (Test-Path $path)) { Fail "There is no steps.md file yet in the active task folder." }
    $lines = [IO.File]::ReadAllLines($path, $utf8)
    $best = Find-Latest $lines $gate
    if ($null -eq $best) { Fail "There is no $gate section in the steps.md file yet." }
    $status = $lines[$best.Index + 1] -replace '^Status: ', ''
    @{ Path = $path; Lines = $lines; Index = $best.Index + 1; Round = $best.Round; Status = $status }
}

if ($args.Count -eq 0) { Fail "Usage: $self start|add|check|approve|current ..." }
$cmd = $args[0]
$rest = @($args | Select-Object -Skip 1)

switch ($cmd) {
    'start' {
        if ($rest.Count -lt 1) { Fail "Usage: $self start <task-folder>" }
        $folder = ($rest[0] -replace '\\', '/').TrimEnd('/')
        if (-not (Test-Path (Join-Path $root $folder) -PathType Container)) { Fail "Task folder not found: $folder" }
        [IO.File]::WriteAllText($activeFile, "$folder`n", $utf8)
        if (Test-Story $folder) { "Active story: $folder. Current task: $((Get-StoryTask (Join-Path $root $folder) $folder).Substring($root.Length + 1) -replace '\\', '/')" } else { "Active task: $folder" }
    }
    'current' {
        (Get-TaskDir).Substring($root.Length + 1) -replace '\\', '/'
    }
    'add' {
        if ($rest.Count -lt 1) { Fail "Usage: $self add <role> --round N --status <status>  (text on stdin)" }
        $role = $rest[0]
        $round = $null; $status = $null
        for ($i = 1; $i -lt $rest.Count; $i += 2) {
            switch ($rest[$i]) {
                '--round'  { $round = $rest[$i + 1] }
                '--status' { $status = $rest[$i + 1] }
                default    { Fail "Unknown option: $($rest[$i])" }
            }
        }
        if (-not $roles.ContainsKey($role)) { Fail "Unknown role '$role'. Roles: $(($roles.Keys | Sort-Object) -join ', ')" }
        if ($round -notmatch '^[1-9]\d*$') { Fail "--round needs a whole number of 1 or more." }
        if ($status -eq 'approved') { Fail "add cannot write 'approved'. Only the human runs approve." }
        if (@('done', 'blocked', 'change requested') -notcontains $status) { Fail "--status must be one of: done, blocked, change requested." }
        if (-not [Console]::IsInputRedirected) { Fail "Put the text on stdin." }
        $reader = New-Object IO.StreamReader([Console]::OpenStandardInput(), $utf8)
        $text = $reader.ReadToEnd().TrimEnd()
        if (-not $text) { Fail "The text on stdin is empty." }

        $path = Join-Path (Get-TaskDir) 'steps.md'
        $header = Get-Header $role $round
        $lines = if (Test-Path $path) { [IO.File]::ReadAllLines($path, $utf8) } else { @() }
        if ($lines -ccontains $header) { Fail "Section already exists: $header" }
        $gap = if ($lines.Count -gt 0) { "`n" } else { '' }
        [IO.File]::AppendAllText($path, "$gap$header`nStatus: $status`n`n$text`n", $utf8)
        "Added: $header"
    }
    'check' {
        if ($rest.Count -lt 1) { Fail "Usage: $self check <gate>" }
        $g = Get-GateSection $rest[0]
        if ($g.Status -ne 'approved') { Fail "$($rest[0]) is not approved (latest round $($g.Round), status: $($g.Status))." }
        "$($rest[0]) is approved (round $($g.Round))."
    }
    'approve' {
        if ($rest.Count -lt 1) { Fail "Usage: $self approve <gate>" }
        $g = Get-GateSection $rest[0]
        if ($g.Status -eq 'change requested') { Fail "$($rest[0]) round $($g.Round) is 'change requested'. A fix round must create a new section first." }
        if ($g.Status -eq 'approved') { "$($rest[0]) round $($g.Round) is already approved."; break }
        $g.Lines[$g.Index] = 'Status: approved'
        [IO.File]::WriteAllLines($g.Path, $g.Lines, $utf8)
        "Approved $($rest[0]) round $($g.Round)."
    }
    default { Fail "Unknown command '$cmd'. Commands: start, add, check, approve, current." }
}
