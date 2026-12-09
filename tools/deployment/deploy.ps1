<#
.SYNOPSIS
  Compile et déploie TV Home Lab sur la TV, puis vérifie que tout est en place.

.DESCRIPTION
  1. Compile la version release (sauf -NoBuild)
  2. Archive l'APK dans builds/tvhomelab-<version>-release.apk (+ empreinte SHA-256)
  3. Installe la mise à jour sur la TV (mêmes données, mêmes autorisations)
  4. Précompile l'appli (ce qu'Android fait seul à l'usage) pour un démarrage rapide
  5. Vérifie : version installée, service du bouton Accueil actif, économiseur, et que la touche Accueil
     ouvre bien TV Home Lab (seulement si aucune vidéo n'est au premier plan)

.EXAMPLE
  .\tools\deployment\deploy.ps1
  .\tools\deployment\deploy.ps1 -NoBuild
#>
param(
    [string]$Tv = $env:TVHOMELAB_TV,  # adresse ADB de la TV (sinon : tools/tv.local)
    [switch]$NoBuild
)
$ErrorActionPreference = "Stop"
$root = Resolve-Path "$PSScriptRoot\..\.."
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (-not $Tv) {
    # Repli privé : tools/tv.local (non versionné) contient l'adresse ADB de la TV, ex. <IP_TV>:5555
    $tvFile = Join-Path $PSScriptRoot "..\tv.local"
    if (Test-Path $tvFile) { $Tv = (Get-Content $tvFile -TotalCount 1).Trim() }
}
if (-not $Tv) { throw "Adresse de la TV manquante : -Tv <ip>:5555, variable TVHOMELAB_TV ou fichier tools/tv.local" }
$pkg = "fr.geekyoann.tv"
function Adb { & $adb -s $Tv @args 2>&1 | Where-Object { $_ -notmatch "Broken pipe" } }
function Top { (Adb shell dumpsys activity activities | Select-String -Pattern "mResumedActivity" | Select-Object -First 1).ToString().Trim() }

Write-Host "== Connexion à la TV $Tv"
& $adb connect $Tv | Out-Null
if (-not ((& $adb devices) -match [regex]::Escape($Tv) + "\s+device")) { throw "TV injoignable ou non autorisée ($Tv)" }

if (-not $NoBuild) {
    Write-Host "== Compilation (release)"
    Push-Location "$root\android"
    try { & .\gradlew.bat assembleRelease --no-daemon --console=plain -q; if ($LASTEXITCODE) { throw "Échec de compilation" } }
    finally { Pop-Location }
}

$version = (Select-String -Path "$root\android\app\build.gradle.kts" -Pattern 'versionName = "([^"]+)"').Matches[0].Groups[1].Value
$apk = "$root\builds\tvhomelab-$version-release.apk"
Copy-Item "$root\android\app\build\outputs\apk\release\app-release.apk" $apk -Force
(Get-FileHash $apk -Algorithm SHA256).Hash.ToLower() + " *" + (Split-Path $apk -Leaf) | Set-Content "$apk.sha256"
Write-Host "== APK $version archivé : $apk"

Write-Host "== Installation sur la TV"
Adb install -r $apk
Write-Host "== Précompilation"
Adb shell cmd package compile -m speed-profile -f $pkg | Out-Null

Write-Host "== Vérifications"
Start-Sleep -Seconds 6
$installed = (Adb shell dumpsys package $pkg | Select-String "versionName=" | Select-Object -First 1).ToString().Trim()
$guard = Adb shell settings get secure enabled_accessibility_services
$dream = Adb shell settings get secure screensaver_components
Write-Host "   Version installée : $installed"
Write-Host "   Service Accueil   : $guard"
Write-Host "   Économiseur       : $dream"
$top = Top
if ($top -match "netflix|disney|amazon|apple|crunchyroll|youtube|m6replay|tvcenter|tvinput") {
    Write-Host "   (Une vidéo ou une entrée est à l'écran : test de la touche Accueil sauté)"
} else {
    Adb shell input keyevent 3 | Out-Null
    Start-Sleep -Seconds 4
    $top = Top
    if ($top -match $pkg) { Write-Host "   Touche Accueil    : OK (TV Home Lab)" -ForegroundColor Green }
    else { Write-Host "   Touche Accueil    : ATTENTION, écran actuel = $top" -ForegroundColor Yellow }
}
