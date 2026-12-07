#!/usr/bin/env bash
# Audit NON DESTRUCTIF de la TV via ADB. Uniquement des commandes de lecture.
# Usage : bash tools/adb/audit_readonly.sh <serial> <dossier_sortie>
# Le serial est obligatoire (un téléphone peut aussi être branché en USB).
set -u
SERIAL="${1:?serial ADB requis, ex <IP_TV>:5555}"
OUT="${2:-audit/baseline/$(date +%Y%m%d-%H%M%S)}"
ADB="${ADB:-$(command -v adb 2>/dev/null || echo "$LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe")}"
mkdir -p "$OUT"
run() { # run <fichier> <commande shell distante>
  local f="$1"; shift
  "$ADB" -s "$SERIAL" shell "$@" > "$OUT/$f" 2>&1 || echo "[exit $?]" >> "$OUT/$f"
}
run getprop.txt getprop
run packages_all.txt pm list packages -f -U --show-versioncode
run packages_system.txt pm list packages -s
run packages_3p.txt pm list packages -3
run packages_disabled.txt pm list packages -d
run features.txt pm list features
run users.txt pm list users
run home_resolve.txt cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME
run home_query.txt cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME
run leanback_launchers.txt cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.LEANBACK_LAUNCHER
run role_home.txt cmd role get-role-holders android.app.role.HOME
run meminfo.txt dumpsys meminfo
run proc_meminfo.txt cat /proc/meminfo
run cpuinfo.txt cat /proc/cpuinfo
run df.txt df -h
run wm_size.txt wm size
run wm_density.txt wm density
run display.txt dumpsys display
run tv_input.txt dumpsys tv_input
run hdmi_control.txt dumpsys hdmi_control
run media_codec.txt dumpsys media.codec
run media_codecs_xml.txt 'cat /vendor/etc/media_codecs*.xml /system/etc/media_codecs*.xml 2>/dev/null | head -c 400000'
run drm.txt dumpsys media.drm
run media_session.txt dumpsys media_session
run input.txt dumpsys input
run accessibility.txt dumpsys accessibility
run activity_top.txt dumpsys activity activities
run activity_recents_brief.txt 'dumpsys activity recents | head -n 80'
run services_list.txt service list
run running_services.txt dumpsys activity services
run gfxinfo_sf.txt 'dumpsys SurfaceFlinger | head -n 120'
run gles.txt 'dumpsys SurfaceFlinger | grep -i -E "GLES|vulkan" '
run vulkan.txt 'getprop | grep -i -E "vulkan|opengles|egl"'
run settings_global.txt settings list global
run settings_secure_filtered.txt 'settings list secure | grep -v -i -E "android_id|bluetooth_address|account|token|password"'
run settings_system.txt settings list system
run device_policy.txt dumpsys device_policy
run restrictions.txt 'dumpsys user'
run uptime.txt uptime
run top.txt 'top -b -n 1 | head -n 40'
echo "Audit terminé : $OUT"
