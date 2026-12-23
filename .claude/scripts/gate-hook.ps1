# PreToolUse hook for the pipeline gates. Reads the hook input (JSON) on stdin.
# Exit 0 lets the call go ahead, exit 2 blocks it (the stderr message goes to Claude).
# Any other failure of this script is a visible, non-blocking error.
$ErrorActionPreference = 'Stop'

$activeFile = Join-Path $PSScriptRoot '..\active-task'
$steps = Join-Path $PSScriptRoot 'steps.ps1'
$self = 'powershell -File .claude/scripts/steps.ps1'
$utf8 = New-Object Text.UTF8Encoding($false)

# pipeline subagent -> the gate that must be approved before it starts ($null: none)
$needs = @{
    'clarity-checker' = $null
    'implementer'     = 'gate-1'
    'reviewer'        = $null
    'doc-writer'      = 'gate-2'
    'bloat-checker'   = $null
    'claim-checker'   = $null
}

function Block($msg) { [Console]::Error.WriteLine($msg); exit 2 }
function Say($msg) { @{ systemMessage = $msg } | ConvertTo-Json -Compress; exit 0 }

$reader = New-Object IO.StreamReader([Console]::OpenStandardInput(), $utf8)
$in = $reader.ReadToEnd() | ConvertFrom-Json

if ($in.tool_name -eq 'Agent') {
    $type = $in.tool_input.subagent_type
    if (-not $needs.ContainsKey($type)) { exit 0 }   # not a pipeline subagent

    $active = if (Test-Path $activeFile) { (Get-Content -Raw $activeFile).Trim() } else { '' }
    if (-not $active) { Block "BLOCKED: no active task. Run: $self start <task-folder>" }

    $gate = $needs[$type]
    if (-not $gate) { Say "${type}: no gate needed" }

    $ErrorActionPreference = 'Continue'   # a failing check writes to stderr; that must not crash the hook
    & powershell -NoProfile -File $steps check $gate *> $null
    if ($LASTEXITCODE -ne 0) { Block "BLOCKED: $gate is not approved. Run: $self approve $gate" }
    Say "$gate approved, starting $type"
}

if ($in.tool_name -in 'Bash', 'PowerShell' -and $in.tool_input.command -match 'steps\.ps1["'']?\s+["'']?(approve|start)\b') {
    Block "BLOCKED: only the human runs approve and start."
}
exit 0
