param([switch]$Test, [switch]$Run, [switch]$Package)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $buildRoot = Join-Path $PSScriptRoot ('build/session-' + [guid]::NewGuid().ToString('N'))
    $classes = Join-Path $buildRoot 'classes'
    New-Item -ItemType Directory -Path $classes -Force | Out-Null
    $sources = @(Get-ChildItem -LiteralPath src -Recurse -Filter '*.java' | ForEach-Object FullName)
    & javac -encoding UTF-8 -cp 'lib/*' -d $classes @sources
    if ($LASTEXITCODE -ne 0) { throw 'Java compilation failed' }
    if ($Test) {
        $tests = @(Get-ChildItem -LiteralPath tests -Recurse -Filter '*.java' | ForEach-Object FullName)
        $testClasses = Join-Path $buildRoot 'tests'
        New-Item -ItemType Directory -Path $testClasses | Out-Null
        & javac -encoding UTF-8 -cp "$classes;lib/*" -d $testClasses @tests
        if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed' }
        & java '-Djava.awt.headless=true' "-Ddaden.previewDir=$buildRoot/previews" -cp "$testClasses;$classes;res;lib/*" GameStates.SessionIntegrationTest
        if ($LASTEXITCODE -ne 0) { throw 'Integration tests failed' }
    }
    if ($Package) {
        $dist = Join-Path $buildRoot 'DaDenAdventure'
        New-Item -ItemType Directory -Path $dist | Out-Null
        # Only runtime assets; PSD/source artwork is not required by the game.
        $resources = Join-Path $buildRoot 'resources'
        Get-ChildItem -LiteralPath res -Recurse -File | Where-Object Extension -in '.png','.jpg','.jpeg','.gif','.wav','.ttf','.otf','.tmx','.tsx','.csv','.txt' | ForEach-Object {
            $relative = $_.FullName.Substring((Join-Path $PSScriptRoot 'res').Length + 1)
            $destination = Join-Path $resources $relative
            New-Item -ItemType Directory -Path (Split-Path $destination) -Force | Out-Null
            Copy-Item -LiteralPath $_.FullName -Destination $destination
        }
        & jar --create --file (Join-Path $dist 'DaDenAdventure.jar') --main-class main.initiator -C $classes . -C $resources .
        if ($LASTEXITCODE -ne 0) { throw 'JAR packaging failed' }
        Copy-Item -LiteralPath lib,Music -Destination $dist -Recurse
        @('@echo off', 'cd /d "%~dp0"', 'java -cp "DaDenAdventure.jar;lib/*" main.initiator', 'if errorlevel 1 pause') | Set-Content -LiteralPath (Join-Path $dist 'play.cmd') -Encoding ASCII
        'Requires JDK/Java 25. Run play.cmd. Esc/S: pause; Enter: select/retry; J: attack. Training Rat is a temporary completion target.' | Set-Content -LiteralPath (Join-Path $dist 'RUN.txt') -Encoding ASCII
        if ($Test) {
            Push-Location -LiteralPath $dist
            try {
                & java '-Djava.awt.headless=true' "-Ddaden.previewDir=$buildRoot/previews" -cp "$testClasses;DaDenAdventure.jar;lib/*" GameStates.SessionIntegrationTest
                if ($LASTEXITCODE -ne 0) { throw 'Packaged integration tests failed' }
            } finally { Pop-Location }
        }
        Write-Output "Package: $dist"
    }
    Write-Output "Build: $buildRoot"
    if ($Run) {
        & java -cp "$classes;res;lib/*" main.initiator
        if ($LASTEXITCODE -ne 0) { throw 'Game exited with an error' }
    }
} finally { Pop-Location }

