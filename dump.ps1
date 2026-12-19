param (
    [string]$TargetDir = ".",
    [string]$OutFile = ""
)

$ScriptName = $MyInvocation.MyCommand.Name
$IgnoreDirs = @('.git', '.gradle', 'build', 'run', 'node_modules', '.idea', '.vscode', 'bin', 'obj', 'dist')
$BinaryExts = @('.png', '.jpg', '.jpeg', '.gif', '.ico', '.webp', '.jar', '.zip', '.7z', '.rar', '.exe', '.dll', '.class', '.pdf', '.mp3', '.mp4', '.woff', '.woff2', '.ttf', '.eot')

$RootPath = (Resolve-Path $TargetDir).Path
$Output = [System.Collections.Generic.List[string]]::new()

function Build-Tree {
    param ([string]$CurrentPath, [string]$Prefix = "")

    $Items = Get-ChildItem -LiteralPath $CurrentPath -Force | Where-Object {
        if ($_.PSIsContainer) {
            return $IgnoreDirs -notcontains $_.Name
        }
        return $_.Name -ne $ScriptName -and $_.Name -ne $OutFile
    } | Sort-Object @{Expression={$_.PSIsContainer}; Descending=$true}, Name

    for ($i = 0; $i -lt $Items.Count; $i++) {
        $Item = $Items[$i]
        $IsLast = ($i -eq ($Items.Count - 1))
        $Connector = if ($IsLast) { "+-- " } else { "|-- " }
        $NextPrefix = $Prefix + $(if ($IsLast) { "    " } else { "|   " })

        $Output.Add("$Prefix$Connector$($Item.Name)")

        if ($Item.PSIsContainer) {
            Build-Tree -CurrentPath $Item.FullName -Prefix $NextPrefix
        }
    }
}

# 1. Generate File Tree
$Output.Add("=== FILE TREE ===")
$Output.Add((Split-Path $RootPath -Leaf))
Build-Tree -CurrentPath $RootPath
$Output.Add("")

# 2. Dump File Contents
$Output.Add("=== FILE CONTENTS ===")

$AllFiles = Get-ChildItem -LiteralPath $RootPath -Recurse -File -Force | Where-Object {
    $RelPath = $_.FullName.Substring($RootPath.Length).TrimStart('\', '/')
    $Parts = $RelPath -split '[\\/]'
    $InIgnored = $false
    foreach ($Part in $Parts) {
        if ($IgnoreDirs -contains $Part) { $InIgnored = $true; break }
    }
    -not $InIgnored -and $_.Name -ne $ScriptName -and $_.Name -ne $OutFile
} | Sort-Object FullName

foreach ($File in $AllFiles) {
    $RelPath = $File.FullName.Substring($RootPath.Length).TrimStart('\', '/') -replace '\\', '/'
    $Output.Add("")
    $Output.Add("================================================================================")
    $Output.Add("FILE: $RelPath")
    $Output.Add("================================================================================")

    if ($BinaryExts -contains $File.Extension.ToLower()) {
        $Output.Add("[Binary file skipped]")
    } else {
        try {
            $Content = Get-Content -LiteralPath $File.FullName -Raw -ErrorAction Stop
            if ([string]::IsNullOrEmpty($Content)) {
                $Output.Add("[Empty file]")
            } else {
                $Output.Add($Content.TrimEnd("`r", "`n"))
            }
        } catch {
            $Output.Add("[Could not read file: $($_.Exception.Message)]")
        }
    }
}

$FinalText = $Output -join "`r`n"

if ($OutFile -ne "") {
    Set-Content -LiteralPath $OutFile -Value $FinalText -Encoding UTF8
    Write-Host "Saved tree and file contents to $OutFile" -ForegroundColor Green
} else {
    Write-Output $FinalText
}
