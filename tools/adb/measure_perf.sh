#!/usr/bin/env bash
# Mesure de fluidité et de mémoire d'une appli TV (Gate G2). N'envoie des touches QUE si l'appli mesurée est au premier plan.
# Usage : bash tools/adb/measure_perf.sh <serial> <paquet> [activité à lancer]
set -u
export MSYS_NO_PATHCONV=1
SERIAL="${1:?serial}"; PKG="${2:?paquet}"; ACT="${3:-}"
ADB="${ADB:-$(command -v adb 2>/dev/null || echo "$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe")}"
a() { "$ADB" -s "$SERIAL" shell "$@"; }
if [ -n "$ACT" ]; then
  # ATTENTION : sur Android 11, « force-stop » désactive les services d'accessibilité de l'appli (dont le garde du
  # bouton Accueil). On mémorise le réglage et on le remet après les mesures.
  A11Y=$(a settings get secure enabled_accessibility_services | tr -d ''); A11Y_ON=$(a settings get secure accessibility_enabled | tr -d '')
  for i in 1 2 3; do a "am force-stop $PKG; sleep 2; am start -W -n $ACT" | grep TotalTime; done
  if [ "$A11Y" != "null" ] && [ -n "$A11Y" ]; then a settings put secure enabled_accessibility_services "$A11Y"; a settings put secure accessibility_enabled "$A11Y_ON"; echo "(service d'accessibilité rétabli)"; fi
  sleep 3
fi
top=$(a dumpsys activity activities | grep -m1 mResumedActivity)
case "$top" in *"$PKG"*) ;; *) echo "ABANDON : $PKG n'est pas au premier plan ($top)"; exit 1 ;; esac
# Préchauffage non mesuré (envoi des textures au GPU, JIT) : sans lui, la 1re mesure varie de 8 à 25 %
NAV='for k in 22 22 22 22 22 22 21 21 21 20 22 22 22 22 20 22 22 22 19 19 21 21 21 21 21; do input keyevent $k; sleep 0.4; done'
a "$NAV; input keyevent 4 2>/dev/null; sleep 1" >/dev/null
a "am start -n ${ACT:-$PKG/.MainActivity} >/dev/null 2>&1; sleep 2"
for pass in 1 2; do
echo "--- passage mesuré $pass"
a "dumpsys gfxinfo $PKG reset >/dev/null; for k in 22 22 22 22 22 22 21 21 21 20 22 22 22 22 20 22 22 22 19 19 21 21 21 21 21; do input keyevent \$k; sleep 0.4; done; sleep 1"
a dumpsys gfxinfo "$PKG" | grep -E "Total frames|Janky|50th percentile|90th percentile|99th percentile|Slow UI|Slow issue|Missed Vsync"
done
a dumpsys meminfo "$PKG" | grep -E "Native Heap  |Dalvik Heap  |GL mtrack|TOTAL PSS"
