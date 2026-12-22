# Smoke test for steps.ps1. Run: powershell -File .claude/scripts/steps.tests.ps1
# Builds a throwaway project in the temp folder, so it touches nothing real.
$ErrorActionPreference = 'Stop'
$tmp = Join-Path ([IO.Path]::GetTempPath()) ("steps-test-" + [guid]::NewGuid())
New-Item -ItemType Directory -Force (Join-Path $tmp '.claude\scripts'), (Join-Path $tmp 'development\tasks\demo') | Out-Null
Copy-Item (Join-Path $PSScriptRoot 'steps.ps1') (Join-Path $tmp '.claude\scripts')
Push-Location $tmp
$fails = 0

function Steps($text, [string[]]$cmdArgs) {
    $ErrorActionPreference = 'Continue'  # stderr of the script under test must not throw
    $script:out = if ($null -ne $text) { $text | & powershell -NoProfile -File .claude/scripts/steps.ps1 @cmdArgs 2>&1 } else { & powershell -NoProfile -File .claude/scripts/steps.ps1 @cmdArgs 2>&1 }
    $LASTEXITCODE
}
function Expect($name, $code, $want) {
    if ($code -ne $want) { Write-Host "FAIL: $name (exit $code, wanted $want): $script:out"; $script:fails++ }
}
$steps = Join-Path $tmp 'development\tasks\demo\steps.md'

Expect 'start: missing folder'       (Steps $null 'start', 'development/tasks/nope') 1
Expect 'add: no active task'         (Steps 'x' 'add', 'clarity-checker', '--round', '1', '--status', 'done') 1
Expect 'start: ok'                   (Steps $null 'start', 'development/tasks/demo') 0
Expect 'add: clarity'                (Steps 'Q1' 'add', 'clarity-checker', '--round', '1', '--status', 'done') 0
Expect 'add: duplicate'              (Steps 'Q1' 'add', 'clarity-checker', '--round', '1', '--status', 'done') 1
Expect 'add: unknown role'           (Steps 'x' 'add', 'nobody', '--round', '1', '--status', 'done') 1
Expect 'add: approved is refused'    (Steps 'x' 'add', 'gate-1', '--round', '1', '--status', 'approved') 1
Expect 'add: no stdin text'          (Steps '' 'add', 'reviewer', '--round', '1', '--status', 'done') 1
Expect 'check: no gate section'      (Steps $null 'check', 'gate-1') 1
Expect 'add: gate-1'                 (Steps 'my answers' 'add', 'gate-1', '--round', '1', '--status', 'done') 0
Expect 'check: not approved'         (Steps $null 'check', 'gate-1') 1
Expect 'approve: gate-1'             (Steps $null 'approve', 'gate-1') 0
Expect 'check: approved'             (Steps $null 'check', 'gate-1') 0
Expect 'add: gate-2 change requested'(Steps 'fix it' 'add', 'gate-2', '--round', '1', '--status', 'change requested') 0
Expect 'approve: change requested'   (Steps $null 'approve', 'gate-2') 1
Expect 'add: gate-1 round 2'         (Steps 'more' 'add', 'gate-1', '--round', '2', '--status', 'done') 0
Expect 'check: latest round counts'  (Steps $null 'check', 'gate-1') 1

$text = Get-Content -Raw $steps
if ($text -notmatch '(?s)## 2\. Agent A clarity check \(round 1\)\r?\nStatus: done\r?\n\r?\nQ1') { Write-Host 'FAIL: clarity section format'; $fails++ }
if ($text -notmatch '## 3\. Gate 1: your answers \(round 1\)\r?\nStatus: approved') { Write-Host 'FAIL: gate-1 round 1 not approved in place'; $fails++ }
if ($text -notmatch '## 3\. Gate 1: your answers \(round 2\)\r?\nStatus: done') { Write-Host 'FAIL: gate-1 round 2 changed'; $fails++ }

# Stories: the tasks go one at a time in order; docs and gate-3 are on the last task.
New-Item -ItemType Directory -Force 'development\stories\s\01-a', 'development\stories\s\02-b' | Out-Null
function Current($want) {
    $code = Steps $null 'current'
    if ($code -ne 0 -or "$script:out".Trim() -ne $want) { Write-Host "FAIL: current (exit $code): wanted '$want', got '$script:out'"; $script:fails++ }
}
Expect 'story start'                 (Steps $null 'start', 'development/stories/s') 0
if ("$script:out" -notlike '*Current task: development/stories/s/01-a*') { Write-Host "FAIL: story start output: $script:out"; $fails++ }
Current 'development/stories/s/01-a'
Expect 'story: gate-2 on task 1'     (Steps 'ok' 'add', 'gate-2', '--round', '1', '--status', 'done') 0
Expect 'story: task 1 not finished'  (Steps $null 'check', 'gate-2') 1
Current 'development/stories/s/01-a'
Expect 'story: approve gate-2 task 1'(Steps $null 'approve', 'gate-2') 0
Current 'development/stories/s/02-b'
if (-not (Test-Path 'development\stories\s\01-a\steps.md')) { Write-Host 'FAIL: task 1 steps.md file missing'; $fails++ }
if (Test-Path 'development\stories\s\02-b\steps.md') { Write-Host 'FAIL: task 2 steps.md file written too early'; $fails++ }
Expect 'story: gate-2 on last task'  (Steps 'ok' 'add', 'gate-2', '--round', '1', '--status', 'done') 0
Expect 'story: approve last gate-2'  (Steps $null 'approve', 'gate-2') 0
Current 'development/stories/s/02-b'
Expect 'story: gate-3 on last task'  (Steps 'docs' 'add', 'gate-3', '--round', '1', '--status', 'done') 0
Expect 'story: approve gate-3'       (Steps $null 'approve', 'gate-3') 0
Expect 'story: complete'             (Steps $null 'current') 1
Expect 'task: current of a task'     (Steps $null 'start', 'development/tasks/demo') 0
Current 'development/tasks/demo'

Pop-Location
Remove-Item -Recurse -Force $tmp
if ($fails) { Write-Host "$fails check(s) failed"; exit 1 }
Write-Host 'OK: all steps.ps1 checks passed'
