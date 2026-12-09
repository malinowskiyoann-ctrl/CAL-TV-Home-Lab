<#
.SYNOPSIS
  (Re)donne la touche Accueil et l'économiseur à TV Home Lab (inverse de restore-google.ps1).
  Sans -Apply : aperçu seulement.
#>
param(
    [string]$Tv = $env:TVHOMELAB_TV,  # adresse ADB de la TV (sinon : tools/tv.local)
    [switch]$Apply
)
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (-not $Tv) {
    # Repli privé : tools/tv.local (non versionné) contient l'adresse ADB de la TV, ex. <IP_TV>:5555
    $tvFile = Join-Path $PSScriptRoot "..\tv.local"
    if (Test-Path $tvFile) { $Tv = (Get-Content $tvFile -TotalCount 1).Trim() }
}
if (-not $Tv) { throw "Adresse de la TV manquante : -Tv <ip>:5555, variable TVHOMELAB_TV ou fichier tools/tv.local" }
$steps = @(
    @("Rôle d'accueil donné à TV Home Lab", "cmd package set-home-activity fr.geekyoann.tv/.MainActivity"),
    @("Service « TV Home Lab · bouton Accueil » activé", "settings put secure enabled_accessibility_services fr.geekyoann.tv/fr.geekyoann.tv.HomeGuardService"),
    @("Accessibilité activée", "settings put secure accessibility_enabled 1"),
    @("Économiseur TV Home Lab · CAL", "settings put secure screensaver_components fr.geekyoann.tv/.CalDream")
)
& $adb connect $Tv | Out-Null
foreach ($s in $steps) {
    if ($Apply) { Write-Host "-> $($s[0])"; & $adb -s $Tv shell $s[1] }
    else { Write-Host "[aperçu] $($s[0]) : adb shell $($s[1])" }
}
if (-not $Apply) { Write-Host "Aperçu seulement. Relancer avec -Apply pour exécuter." }
