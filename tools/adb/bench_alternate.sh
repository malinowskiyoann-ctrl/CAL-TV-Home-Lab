#!/usr/bin/env bash
# Banc alterné launcher Google / TV Home Lab (même état de TV). Usage : bash tools/adb/bench_alternate.sh <serial> [tours]
set -u
export MSYS_NO_PATHCONV=1
S="${1:?serial}"; N="${2:-2}"
ADB="${ADB:-$(command -v adb 2>/dev/null || echo "$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe")}"
a() { "$ADB" -s "$S" shell "$@"; }
NAV='for k in 22 22 22 22 22 22 21 21 21 22 22 22 22 21 21 21 22 22 21 21 21 21 21 21 21; do input keyevent $k; sleep 0.4; done'
bench() { # bench <label> <pkg> <commande de mise au premier plan>
  a "$3; sleep 3; $NAV" >/dev/null   # préchauffage
  a "$3; sleep 2; dumpsys gfxinfo $2 reset >/dev/null; $NAV; sleep 1" >/dev/null
  r=$(a dumpsys gfxinfo "$2" | grep -E "Janky|50th percentile|90th percentile" | tr -s ' ' | tr '\n' ' ')
  m=$(a dumpsys meminfo "$2" | grep "TOTAL PSS" | tr -s ' ' | cut -d' ' -f4)
  echo "$1 | $r | PSS ${m} Ko"
}
for t in $(seq 1 "$N"); do
  bench "Google  #$t" com.google.android.tvlauncher "input keyevent 3"
  bench "GeekYo  #$t" fr.geekyoann.tv "am start -n fr.geekyoann.tv/.MainActivity"
done
a "input keyevent 3"
