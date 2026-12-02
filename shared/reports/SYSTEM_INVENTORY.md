# SYSTEM_INVENTORY — TV Xiaomi du salon

Audit du 2026-12-01, **lecture seule**. Données brutes : `audit/baseline/2026-12-01/`. Profil machine : `DEVICE_PROFILE.json`.

Légende : **[OBS]** observé sur la TV · **[DOC]** documentation · **[HYP]** hypothèse · **[TODO]** test restant

## 1. Identification

| Élément | Valeur | Statut |
|---|---|---|
| Adresse | <IP_TV> (hostname `MITV`) | [OBS] |
| Modèle | Xiaomi **MiTV-MSSP3**, device `machuca` | [OBS] |
| Nom commercial | À confirmer (Paramètres > À propos ou étiquette arrière) | [TODO] |
| Système | **Android TV 11 (SDK 30)**, build `RTT2.211214.001.1065`, compilé le 15/01/2024 | [OBS] |
| Correctif de sécurité | 2023-12-05 | [OBS] |
| Interface d'accueil | **Launcher Android TV de Google** (`com.google.android.tvlauncher`), pas Google TV, pas PatchWall | [OBS] |
| Mode mémoire réduite | `ro.config.low_ram=true` | [OBS] |

## 2. Matériel

| Domaine | Valeur | Statut |
|---|---|---|
| SoC | MStar/MediaTek **M7322** | [OBS] |
| CPU | 4 × ARM Cortex-A55 | [OBS] |
| GPU | **ARM Mali-470 MP, OpenGL ES 2.0 uniquement**, pas de Vulkan | [OBS] |
| RAM | **1,8 Go** au total, ~800 Mo disponibles pendant l'audit | [OBS] |
| Tas Java par appli | 192 Mo (limite de croissance) | [OBS] |
| Stockage `/data` | 4,1 Go, 1,4 Go libres | [OBS] |
| Interface graphique | 1920×1080 à 320 dpi, soit **960×540 dp** | [OBS] |
| Dalle native | **1920×1080 à 60 Hz** (mode unique), pas d'ALLM | [OBS] |
| HDR | **HDR10 + HLG**, 500 nits déclarés, pas de Dolby Vision | [OBS] |

**Conséquence majeure :** c'est une TV d'entrée de gamme. Le Mali-470 en GLES 2.0 avec 1,8 Go de RAM en mode low_ram interdit les shaders, les flous en temps réel, les arrière-plans vidéo et les grosses images non compressées. Le design devra rester sobre (voir `DESIGN_SYSTEM.md`).

## 3. Réseau et services exposés

| Port | Service | Statut |
|---|---|---|
| 5555 | ADB TCP (débogage réseau). Ce PC est autorisé. | [OBS] |
| 6466 / 6467 | Android TV Remote v2 (`com.google.android.tv.remote.service`) | [OBS] |
| 8008 / 8009 / 8443 | Google Cast 3.72 | [OBS] |

Un téléphone Xiaomi (`2109119DG`) est aussi branché en USB sur ce PC. **Toutes les commandes ADB doivent préciser `-s <IP_TV>:5555`.** Le téléphone n'a pas été audité.

## 4. Applications

- 131 paquets au total : 124 système et 7 tiers. Aucun paquet désactivé. [OBS]
- **Les six applications prioritaires sont installées** : [OBS]

| # | Appli | Paquet | Activité de lancement | Préinstallée |
|---|---|---|---|---|
| 1 | Netflix | `com.netflix.ninja` | `.MainActivity` | oui |
| 2 | Disney+ | `com.disney.disneyplus` | `com.bamtechmedia.dominguez.main.MainActivity` | non |
| 3 | Prime Video | `com.amazon.amazonvideo.livingroom` | `com.amazon.ignition.IgnitionActivity` | oui |
| 4 | Apple TV | `com.apple.atve.androidtv.appletv` | `.MainActivity` | non |
| 5 | Crunchyroll | `com.crunchyroll.crunchyroid` | `.splash.ui.SplashActivity` | non |
| 6 | YouTube | `com.google.android.youtube.tv` | `...ShellActivity` | oui |

- Autres applications installées par l'utilisateur : VLC, Send Files to TV, Molotov, M6+ (`fr.m6.m6replay`). [OBS]
- Composants Xiaomi : PatchWall (`com.mitv.tvhome.atv`), Xiaomi TV+ (`com.mitv.tvhome.mitvplus`), TV Manager, Media Player, Gallery, musique, économiseur d'écran (`com.mitv.dream`), mises à jour (`com.xiaomi.mitv.updateservice`), télémétrie (`com.miui.tv.analytics`, `com.xiaomi.statistic`). [OBS]
- Pile TV MediaTek : `com.mediatek.wwtv.tvcenter` (LiveTV / sources), `com.mediatek.tvinput`, `com.mediatek.hotkey.dispatcher`, `com.mstar.netflixobserver`, `mitv.service`. [OBS]

## 5. Fonctions système

| Fonction | Constat | Statut |
|---|---|---|
| Utilisateurs Android | **1 seul utilisateur maximum** (`pm get-max-users` = 1). Les profils Android sont impossibles, il faudra des profils internes au launcher. | [OBS] |
| Fonctions déclarées | leanback_only, live_tv, hdmi.cec, app_widgets, backup, webview, `mitv.hardware.hdmi.v20` | [OBS] |
| Pas de `device_admin` ni `managed_users` | Aucun contrôle parental de type MDM / Family Link pour les applis | [OBS] |
| TvProvider | `com.android.providers.tv` présent (chaînes, Watch Next) | [OBS] |
| Recommandations | `com.google.android.tvrecommendations` | [OBS] |
| Économiseur d'écran | `com.mitv.dream`, `com.google.android.backdrop` (Ambient) | [OBS] |
| Télécommande | Périphériques d'entrée : `Xiaomi RC`, `MStar Smart TV IR Receiver`, `MStar Smart TV Keypad`, `virtual-search` | [OBS] |
| Keylayouts vendor | Lecture refusée par les permissions | [OBS] |

## 6. Codecs (fichiers `media_codecs*.xml`)

Décodage matériel : AVC, HEVC et VP9 (en versions sécurisées pour le DRM), MPEG2, VC1, VP8. **AV1 en logiciel seulement.** Audio : AC3, EAC3, DTS. Lecture sécurisée et tunnelisée annoncées. [OBS]

## 6 bis. Complément après redémarrage (2026-12-01 21:55)

Données brutes : `audit/baseline/2026-12-01-postreboot/`.

| Domaine | Constat | Statut |
|---|---|---|
| Entrées TV (TIF) | 3 entrées HDMI MediaTek (`HDMIInputService/HW2..HW4`), 1 composite, 2 tuners. Molotov, Xiaomi TV+ et Google Play Films exposent aussi des entrées | [OBS] |
| HDMI-CEC | 4 ports HDMI_IN déclarés (ARC sur le port 2), mais **CEC désactivé** dans les réglages (`mHdmiControlEnabled: false`) | [OBS] |
| Écart TIF/CEC | 3 entrées HDMI dans TIF contre 4 ports pour CEC | [TODO] |
| Télécommande | Voir `REMOTE_KEYMAP.md` : **HOME standard**. Netflix, Prime, Entrées et Paramètres passent par Xiaomi PartnerCustomizer | [OBS] |
| Panneau Entrées | Fourni par le launcher Google (`InputsPanelActivity`) | [OBS] |
| Accessibilité | 2 services installés, aucun activé. Raccourci TalkBack | [OBS] |
| MediaSession | Aucune session active (TV au repos) | [OBS] |
| Mémoire au repos | Launcher Google 111 Mo, GMS 141 Mo, system_server 123 Mo (PSS) | [OBS] |
| Ouverture des applis (affichage, appli déjà en mémoire) | Netflix 824 ms, Prime 1,05 s, Paramètres 712 ms, panneau Entrées 146–166 ms | [OBS] |

## 7. Anomalie relevée : `dumpsys` bloqué *(résolue par le redémarrage)*

`dumpsys` répond « *Service dumps disabled due to hung system process* » pour display, input, tv_input, hdmi_control, media_session, accessibility, meminfo et activity. Le watchdog de `system_server` a détecté un blocage pendant les 13 h de fonctionnement, et Android désactive alors les dumps jusqu'au prochain redémarrage. La charge moyenne de ~112 correspond à 110 processus en état `D`. Sur les SoC MStar, ce sont typiquement des threads noyau, pas une vraie charge CPU [HYP].

**[TODO] Prochaine étape :** redémarrer la TV (veille complète ou débranchement), puis relancer `tools/adb/audit_readonly.sh` pour compléter l'affichage/HDR, les entrées HDMI, l'entrée/remote, MediaSession et l'accessibilité.

## 8. Tests restant à effectuer

1. Après redémarrage : `dumpsys display`, `tv_input`, `hdmi_control`, `input`, `media_session`, `accessibility`, `meminfo`.
2. Télécommande : `getevent -lt` pendant que l'utilisateur appuie sur chaque touche (Netflix, Prime, PatchWall, Accueil, Entrées, Paramètres, micro).
3. Bouton HOME : vérifier quel composant reçoit l'appui (le Google TV launcher, ou PatchWall via HotKeyDispatcher).
4. Mesure de performance de référence : temps de lancement à froid des 6 applis (`am start -W`).
5. Nom commercial et taille de dalle.
