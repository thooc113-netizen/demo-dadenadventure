$ErrorActionPreference = "Stop"

Write-Host "=== DaDenAdventure Release Builder ===" -ForegroundColor Cyan

if (-not (Get-Command javac -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay 'javac'. Hay cai JDK 17 tro len va them vao PATH."
}
if (-not (Get-Command jpackage -ErrorAction SilentlyContinue)) {
    throw "Khong tim thay 'jpackage'. Hay cai JDK 17 tro len (Oracle JDK / Temurin / Zulu)."
}

# Dong DaDenAdventure.exe neu dang chay ngam de xoa duoc thu muc release
Get-Process -Name "DaDenAdventure" -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Milliseconds 300

Remove-Item -Recurse -Force out_classes, out_res, out, release_input, release\DaDenAdventure -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path out_classes, out_res, release_input, release | Out-Null

# 1. Bien dich Java vao out_classes\ (giu nguyen 100% ten package items/, pet/, ...)
$srcFiles = Get-ChildItem -Recurse -Path "src" -Filter "*.java" |
    Where-Object { $_.Name -ne "PotionDoor.java" } |
    ForEach-Object { '"' + ($_.FullName -replace '\\', '/') + '"' }
$utf8NoBom = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllLines((Join-Path (Get-Location) "out_classes\_sources.txt"), $srcFiles, $utf8NoBom)

$libJars = @()
if (Test-Path "lib") {
    $libJars = Get-ChildItem -Path "lib" -Filter "*.jar"
}
$cp = if ($libJars.Count -gt 0) { "lib\*" } else { "." }

Write-Host "[1/4] Dang bien dich $($srcFiles.Count) file Java..." -ForegroundColor Yellow
& javac -encoding UTF8 -cp $cp -d out_classes "@out_classes\_sources.txt"
if ($LASTEXITCODE -ne 0) { throw "Bien dich Java that bai!" }
Remove-Item "out_classes\_sources.txt" -Force

# 2. Copy tai nguyen vao thu muc rieng out_res\ (khong bao gio dung do voi .class)
Write-Host "[2/4] Dang copy res/, Map/ va tai nguyen tu bin/..." -ForegroundColor Yellow
if (Test-Path "res") {
    Copy-Item -Path "res\*" -Destination "out_res" -Recurse -Force
}
if (Test-Path "Map") {
    New-Item -ItemType Directory -Force -Path "out_res\Map" | Out-Null
    Get-ChildItem -Path "Map" | Where-Object { $_.Extension -ne ".zip" } | ForEach-Object {
        Copy-Item -Path $_.FullName -Destination "out_res\Map" -Recurse -Force
    }
}
if (Test-Path "bin") {
    $binRoot = (Resolve-Path "bin").Path
    Get-ChildItem -Path "bin" -Recurse -File | Where-Object {
        $_.Extension -ne ".class" -and $_.Extension -ne ".zip"
    } | ForEach-Object {
        $rel = $_.FullName.Substring($binRoot.Length).TrimStart('\', '/')
        $dest = Join-Path "out_res" $rel
        if (-not (Test-Path $dest)) {
            $destDir = Split-Path $dest -Parent
            if (-not (Test-Path $destDir)) {
                New-Item -ItemType Directory -Force -Path $destDir | Out-Null
            }
            Copy-Item -Path $_.FullName -Destination $dest -Force
        }
    }
}

# Chuan hoa chu hoa/thuong ten thu muc tai nguyen trong out_res\
function Rename-ExactCase($parentDir, $targetName) {
    if (-not (Test-Path $parentDir)) { return }
    $match = Get-ChildItem -Path $parentDir -Directory | Where-Object { $_.Name -ieq $targetName } | Select-Object -First 1
    if ($match -and ($match.Name -cne $targetName)) {
        $tmp = Join-Path $parentDir ("__tmp_" + [guid]::NewGuid().ToString("N"))
        Move-Item -Path $match.FullName -Destination $tmp
        Move-Item -Path $tmp -Destination (Join-Path $parentDir $targetName)
    }
}

$exactResFolders = @(
    "Enemies", "Inventory", "ItemAndResources", "Items", "Keystone_Icons",
    "Map", "Menu", "Music", "NPC", "Pet", "RPG Tooltip", "SkillBook",
    "StatusEffect", "SwordImage", "UI", "VFX", "aerial dash", "atk", "back dodge",
    "dodge atk", "font", "hurt", "intro", "jewery_image", "jump", "jump attack",
    "platformer character pack_v1", "player", "run", "sfx", "slide", "status",
    "statusbar"
)
foreach ($f in $exactResFolders) { Rename-ExactCase "out_res" $f }
foreach ($sub in @("Equipment", "Materials", "Scrolls", "Books", "Consumables", "Potions")) {
    Rename-ExactCase "out_res\Items" $sub
}

# 3. Dong goi JAR: nap out_classes truoc, sau do nap out_res + alias ui/ va pet/
$cpLine = ($libJars | ForEach-Object { $_.Name }) -join " "
$manifestLines = @(
    "Manifest-Version: 1.0",
    "Main-Class: main.initiator"
)
if ($cpLine.Trim().Length -gt 0) {
    $manifestLines += "Class-Path: $cpLine"
}
$manifestLines += ""
[System.IO.File]::WriteAllLines((Join-Path (Get-Location) "out_classes\MANIFEST.MF"), $manifestLines, $utf8NoBom)

Write-Host "[3/4] Dang dong goi DaDenAdventure.jar..." -ForegroundColor Yellow
$jarPath = Join-Path (Get-Location) "release_input\DaDenAdventure.jar"
& jar cfm $jarPath "out_classes\MANIFEST.MF" -C out_classes .
if ($LASTEXITCODE -ne 0) { throw "Dong goi classes vao JAR that bai!" }

& jar uf $jarPath -C out_res .
if ($LASTEXITCODE -ne 0) { throw "Dong goi resources vao JAR that bai!" }

if (Test-Path "out_res\UI") {
    Rename-ExactCase "out_res" "ui"
    & jar uf $jarPath -C out_res ui
}
if (Test-Path "out_res\Pet") {
    Rename-ExactCase "out_res" "pet"
    & jar uf $jarPath -C out_res pet
}

foreach ($j in $libJars) {
    Copy-Item -Path $j.FullName -Destination "release_input\" -Force
}

# 4. Dong goi EXE bang jpackage
Write-Host "[4/4] Dang tao DaDenAdventure.exe bang jpackage..." -ForegroundColor Yellow
$jpArgs = @(
    "--type", "app-image",
    "--name", "DaDenAdventure",
    "--app-version", "1.0",
    "--input", "release_input",
    "--main-jar", "DaDenAdventure.jar",
    "--main-class", "main.initiator",
    "--dest", "release"
)
if (Test-Path "icon.ico") {
    $jpArgs += @("--icon", "icon.ico")
}
if (Test-Path "splash.png") {
    $jpArgs += @("--java-options", "-splash:app/splash.png")
}

& jpackage @jpArgs
if ($LASTEXITCODE -ne 0) { throw "jpackage that bai!" }

if (Test-Path "splash.png") {
    Copy-Item -Path "splash.png" -Destination "release\DaDenAdventure\app\splash.png" -Force
}

Write-Host ""
Write-Host "HOAN TAT! Chay game tai: release\DaDenAdventure\DaDenAdventure.exe" -ForegroundColor Green
