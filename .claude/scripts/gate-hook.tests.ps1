# Smoke test for gate-hook.ps1. Run: powershell -File .claude/scripts/gate-hook.tests.ps1
# Builds a throwaway project in the temp folder, so it touches nothing real.
$ErrorActionPreference = 'Stop'
$tmp = Join-Path ([IO.Path]::GetTempPath()) ("hook-test-" + [guid]::NewGuid())
New-Item -ItemType Directory -Force (Join-Path $tmp '.claude\scripts'), (Join-Path $tmp 'development\tasks\demo') | Out-Null
Copy-Item (Join-Path $PSScriptRoot 'steps.ps1'), (Join-Path $PSScriptRoot 'gate-hook.ps1') (Join-Path $tmp '.claude\scripts')
Push-Location $tmp
$fails = 0

# Run the hook with a tool call as JSON on stdin; returns the exit code, output in $script:out.
function Hook($tool, $input_) {
    $ErrorActionPreference = 'Continue'
    $json = @{ tool_name = $tool; tool_input = $input_ } | ConvertTo-Json -Compress
    $script:out = ($json | & powershell -NoProfile -File .claude/scripts/gate-hook.ps1 2>&1) -join "`n"
    $LASTEXITCODE
}
function Steps($text, [string[]]$a) {
    $ErrorActionPreference = 'Continue'
    if ($null -ne $text) { $text | & powershell -NoProfile -File .claude/scripts/steps.ps1 @a | Out-Null } else { & powershell -NoProfile -File .claude/scripts/steps.ps1 @a | Out-Null }
}
function Expect($name, $code, $want, $like) {
    if ($code -ne $want -or ($like -and $script:out -notlike "*$like*")) {
        Write-Host "FAIL: $name (exit $code, wanted $want, wanted output like '$like'): $script:out"; $script:fails++
    }
}
function Agent($t) { Hook 'Agent' @{ subagent_type = $t; prompt = 'x' } }
function Bash($c) { Hook 'Bash' @{ command = $c } }

Expect 'other subagent: silent'      (Agent 'Explore') 0
if ($script:out) { Write-Host "FAIL: other subagent printed: $script:out"; $fails++ }
Expect 'no active task'              (Agent 'clarity-checker') 2 'BLOCKED: no active task'
Steps $null 'start', 'development/tasks/demo'
Expect 'no gate needed'              (Agent 'clarity-checker') 0 'clarity-checker: no gate needed'
Expect 'implementer, gate-1 missing' (Agent 'implementer') 2 'BLOCKED: gate-1 is not approved. Run: powershell -File .claude/scripts/steps.ps1 approve gate-1'
Steps 'answers' 'add', 'gate-1', '--round', '1', '--status', 'done'
Expect 'implementer, gate-1 done'    (Agent 'implementer') 2 'BLOCKED: gate-1'
Steps $null 'approve', 'gate-1'
Expect 'implementer, gate-1 ok'      (Agent 'implementer') 0 'gate-1 approved, starting implementer'
Expect 'reviewer needs nothing'      (Agent 'reviewer') 0 'reviewer: no gate needed'
Expect 'doc-writer, gate-2 missing'  (Agent 'doc-writer') 2 'BLOCKED: gate-2 is not approved'
Steps 'decision' 'add', 'gate-2', '--round', '1', '--status', 'done'
Steps $null 'approve', 'gate-2'
Expect 'doc-writer, gate-2 ok'       (Agent 'doc-writer') 0 'gate-2 approved, starting doc-writer'
Expect 'bash: unrelated'             (Bash 'ls -la') 0
Expect 'bash: steps add'             (Bash 'powershell -File .claude/scripts/steps.ps1 add reviewer --round 1 --status done') 0
Expect 'bash: steps check'           (Bash 'powershell -File .claude/scripts/steps.ps1 check gate-1') 0
Expect 'bash: steps approve blocked' (Bash 'powershell -File .claude/scripts/steps.ps1 approve gate-1') 2 'only the human'
Expect 'bash: steps start blocked'   (Bash 'powershell -File .claude/scripts/steps.ps1 start development/tasks/x') 2 'only the human'
Expect 'powershell: steps check'           (Hook 'PowerShell' @{ command = 'powershell -File .claude/scripts/steps.ps1 check gate-1' }) 0
Expect 'powershell: steps approve blocked' (Hook 'PowerShell' @{ command = '.\.claude\scripts\steps.ps1 approve gate-1' }) 2 'only the human'
Expect 'powershell: quoted path blocked'   (Hook 'PowerShell' @{ command = '& ".claude\scripts\steps.ps1" start development/tasks/x' }) 2 'only the human'
Expect 'other tool: silent'          (Hook 'Read' @{ file_path = 'x' }) 0

# Story: the gates are those of the current task.
New-Item -ItemType Directory -Force 'development\stories\s\01-a', 'development\stories\s\02-b' | Out-Null
Steps $null 'start', 'development/stories/s'
Expect 'story: implementer, gate-1 missing' (Agent 'implementer') 2 'BLOCKED: gate-1 is not approved'
Steps 'answers' 'add', 'gate-1', '--round', '1', '--status', 'done'
Steps $null 'approve', 'gate-1'
Expect 'story: implementer, task 1 ok'      (Agent 'implementer') 0 'gate-1 approved, starting implementer'
Steps 'decision' 'add', 'gate-2', '--round', '1', '--status', 'done'
Steps $null 'approve', 'gate-2'
Expect 'story: next task, gate-1 missing'   (Agent 'implementer') 2 'BLOCKED: gate-1 is not approved'

Pop-Location
Remove-Item -Recurse -Force $tmp
if ($fails) { Write-Host "$fails check(s) failed"; exit 1 }
Write-Host 'OK: all gate-hook.ps1 checks passed'
