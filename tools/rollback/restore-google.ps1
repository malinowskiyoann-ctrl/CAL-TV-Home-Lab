<#
.SYNOPSIS
  Rend la TV à son état d'origine côté accueil et économiseur (launcher Google, Ambient).

.DESCRIPTION
  Sans -Apply : affiche seulement ce qui serait fait (aucune modification).
  Avec -Apply : exécute les commandes inverses testées (voir shared/reports/ROLLBACK_PLAN.md, niveau R1) :
    - désactive le service d'accessibilité « TV Home Lab · bouton Accueil » (valeurs d'origine : aucune)
    - rend le rôle d'accueil au launcher Google
    - remet l'économiseur Ambient (Google Backdrop)
  Avec -Uninstall en plus : désinstalle aussi TV Home Lab (niveau R0 ; préférences et autorisations perdues).

.EXAMPLE
  .\tools\rollback\restore-google.ps1            # aperçu
  .\tools\rollback\restore-google.ps1 -Apply     # retour à Google, TV Home Lab reste installé
#>
param(
    [string]$Tv = $env:TVHOMELAB_TV,  # adresse ADB de la TV (sinon : tools/tv.local)
    [switch]$Apply,
    [switch]$Uninstall
)
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
if (-not $Tv) {
    # Repli privé : tools/tv.local (non versionné) contient l'adresse ADB de la TV, ex. <IP_TV>:5555
    $tvFile = Join-Path $PSScriptRoot "..\tv.local"
    if (Test-Path $tvFile) { $Tv = (Get-Content $tvFile -TotalCount 1).Trim() }
}
if (-not $Tv) { throw "Adresse de la TV manquante : -Tv <ip>:5555, variable TVHOMELAB_TV ou fichier tools/tv.local" }
$steps = @(
    @("Service d'accessibilité désactivé", "settings delete secure enabled_accessibility_services"),
    @("Accessibilité coupée (valeur d'origine 0)", "settings put secure accessibility_enabled 0"),
    @("Rôle d'accueil rendu au launcher Google", "cmd package set-home-activity com.google.android.tvlauncher/.MainActivity"),
    @("Économiseur Ambient (Google Backdrop)", "settings put secure screensaver_components com.google.android.backdrop/.Backdrop")
)
& $adb connect $Tv | Out-Null
foreach ($s in $steps) {
    if ($Apply) { Write-Host "-> $($s[0])"; & $adb -s $Tv shell $s[1] }
    else { Write-Host "[aperçu] $($s[0]) : adb shell $($s[1])" }
}
if ($Uninstall) {
    if ($Apply) { Write-Host "-> Désinstallation de TV Home Lab"; & $adb -s $Tv uninstall fr.geekyoann.tv }
    else { Write-Host "[aperçu] Désinstallation : adb uninstall fr.geekyoann.tv" }
}
if ($Apply) {
    & $adb -s $Tv shell input keyevent 3
    Start-Sleep -Seconds 3
    $top = (& $adb -s $Tv shell dumpsys activity activities | Select-String "mResumedActivity" | Select-Object -First 1)
    Write-Host "Écran après Accueil : $top"
} else {
    Write-Host "Aperçu seulement. Relancer avec -Apply pour exécuter."
}
