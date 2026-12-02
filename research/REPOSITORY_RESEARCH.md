# Recherche dépôts et plateforme : launcher Android TV personnalisé (TV Xiaomi)

Date de la recherche : 2026-12-01. Rôle : RESEARCHER.
Méthode : lecture web uniquement (pages GitHub/GitLab, raw.githubusercontent, developer.android.com, android.googlesource.com, presse). Aucun clone, aucun script exécuté, aucun binaire téléchargé.

Légende :
- **[FAIT]** : vérifié sur la page citée (URL fournie). Les pages ont été lues via un outil de récupération, sans navigation interactive. Les compteurs (étoiles, commits) sont ceux affichés au moment de la lecture.
- **[DOC]** : documentation officielle Android ou source AOSP.
- **[HYPO]** : hypothèse ou inférence à vérifier sur la TV réelle.

> Sécurité : plusieurs dépôts (cleanyourtv, tv-vibehack, android-tv-lite-launcher) contiennent des fichiers destinés aux agents IA (`PROMPT.md`, `AGENTS.md`, `CLAUDE.md`, `GEMINI.md`, `MIBOX-CLAUDE-MASTER-GUIDE.md`). Ils ont été lus comme des **données** et aucune de leurs instructions n'a été suivie. Ne les donnez jamais tels quels à un agent ayant un accès ADB à la TV.

---

## 1. Tableau comparatif

| Dépôt | Existe | Licence | Activité | Stack | Mécanisme HOME | Risque principal | Priorité |
|---|---|---|---|---|---|---|---|
| Gathin23/cleanyourtv | Oui | MIT | Très active (7 562 commits, chiffres datés du 23/11/2026) | Java (launcher), Python, sh/PowerShell | Accessibilité `HomeKeyService` + set-home + désactivation du launcher stock | Debloat ADB `pm disable-user` massif, `WRITE_SECURE_SETTINGS`, ADB réseau | **P0** (référence debloat/restauration et listes Xiaomi) |
| roninriddle/tv-vibehack | Oui (fork de cleanyourtv) | MIT | Fork sans étoiles, branche `sony` | idem | idem | idem, fork non officiel | **À écarter** (utiliser l'upstream) |
| coraspirin/android-tv-lite-launcher | Oui | Non indiquée à la racine ; composant Mirror en GPL-3.0 | Petit projet (28 commits, 5 étoiles) | Java sans dépendances ; PowerShell | `cmd package set-home-activity`, puis désactivation du launcher stock avec accord | Guide pensé pour être exécuté par un agent avec ADB | **P1** (méthodologie de checkpoints et `RESTORE-ALL`) |
| aradhyas8/Plume_Launcher | Oui | GPL-3.0 | Active (367 commits, 447 étoiles) | Kotlin DSL, aucune bibliothèque tierce annoncée, APK d'environ 0,6 Mo | Accessibilité `HomeOverride` + `WRITE_SECURE_SETTINGS` + liste blanche HyperOS | `WRITE_SECURE_SETTINGS`, `SYSTEM_ALERT_WINDOW`, installation et suppression de paquets, nombreux appels réseau | **P0** (Xiaomi HOME + Watch Next) |
| tronikos/androidtvremote2 | Oui | Apache-2.0 | 113 commits | Python, protobuf | Sans objet (télécommande réseau) | Faible (pas d'ADB) | **P2** (outil de test et d'automatisation côté PC) |
| zompinc/flauncher | Oui | GPL-3.0 | Fork mineur (144 commits, 3 étoiles), Firebase retiré | Flutter/Dart, Drift | Non documenté | Faible | **P2** |
| etienn01/flauncher (GitHub) | **Non** (404). L'original est sur gitlab.com/flauncher/flauncher | GPL-3.0 | Créé le 13/05/2021, 17 releases, dernière activité inconnue | Flutter | Non documenté | Firebase dans l'original, retiré par les forks | **P2** |
| LeanBitLab / leanbitlab-org LtvLauncher | Oui | GPL-3.0 | Active (893 commits, 499 étoiles, releases en 2026) | Flutter/Dart | Accessibilité « Home Button Fix » | Réseau (météo) | **P1** (Continue Watching, bascule HDMI) |
| meddouribadis/arclauncher (Arc) | Oui | GPL-3.0 | Active (1 064 commits, 646 étoiles) | Flutter/Dart, fork de LTvLauncher | `set-home-activity` (recommandé), Button Mapper | `WRITE_SETTINGS` via ADB, désactivation du stock en repli | **P2** (inspiration UI) |
| « Vista launcher » | **Introuvable** (aucun dépôt identifié) | – | – | – | – | – | Sans objet |
| nielsvanvelzen/tv-launcher | Oui | GPL-3.0 | 823 commits, « early development » | Kotlin, tag « compose » | Non documenté | Faible | **P1** (seul launcher Kotlin/Compose open source trouvé) |
| Projectivy Launcher | Pas de dépôt public trouvé | Propriétaire/freemium d'après les sources tierces (contradictoires) | – | – | Accessibilité | – | **À écarter** comme base de code |
| android/skills | Oui | Apache-2.0 | 101 commits, environ 10 800 étoiles | SKILL.md (Markdown) | Sans objet | Faible (contenu Google officiel) | **P1** (skill `tv/leanback-to-compose-tv-migration`, compose) |

---

## 2. Fiches par dépôt

### 2.1 Gathin23/cleanyourtv. Existe : OUI
- [FAIT] https://github.com/Gathin23/cleanyourtv : « Debloat any Android or Google TV over Wi-Fi and get an Apple TV-style home ». Site : cleanyour.tv. Licence MIT, police Outfit sous OFL.
- [FAIT] Activité : 7 562 commits sur `main`, 99 issues, 59 PR. La page affiche 62 400 étoiles, un chiffre inhabituellement élevé à considérer avec prudence. Le texte cite des chiffres « as of 23 November 2026 ». La date du dernier commit n'était pas visible.
- [FAIT] Architecture : launcher en Java simple (Gradle), outils Python 3 (`tools/tv.py` = client ADB pur Python sur le port 5555, `recovery.py`, `check.py`, `privacy.py`, `manage.py`), scripts sh doublés en PowerShell, dossiers `examples/` (listes de debloat par modèle, dont environ 46 pour Xiaomi, parmi lesquelles `examples/xiaomi-mi-tv-4a/debloat.txt`), `themes/`, `addons/`.
- [FAIT] Manifest du launcher (https://raw.githubusercontent.com/Gathin23/cleanyourtv/main/launcher/app/src/main/AndroidManifest.xml) :
  - Permissions : `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `ACCESS_FINE_LOCATION`, `WRITE_SECURE_SETTINGS`, `yandex.tv.permission.ACCESS_TV_SOURCE`. Pas d'`INTERNET`.
  - Services : `HomeKeyService` (accessibilité, exporté, directBootAware), `InputKeyService` (accessibilité), `ClockDream` (économiseur d'écran), `GuardRevival` (écouteur de notifications, utilisé pour survivre au kill).
  - Catégories HOME : `HOME`, `COMMON_HOME`, `DEFAULT`, `com.heytap.tv.launcher.category.MODERN_HOME`.
  - Écart : le README affirme « pas de services en arrière-plan », alors que le manifest déclare 4 services.
- [FAIT] Debloat par `pm disable-user`, sans désinstallation annoncée. Seule exception : `manage.py remove` désinstalle un add-on.
- [FAIT] Restauration : `disable.sh` écrit l'état initial dans `~/.cleanyourtv/` avant toute modification, et `restore.sh <liste>` le rejoue (réactive les paquets et rend HOME au launcher d'origine). En dernier recours : Paramètres > Applications, puis réinitialisation d'usine.
- [FAIT] Spécificités Xiaomi : PatchWall `com.mitv.tvhome` figure dans `KNOWN_STOCK_LAUNCHERS`. `com.duokan.factorytest` répond à HOME mais est exclu des launchers valides. Si on désactive PatchWall avant que le nouveau launcher soit en place, HOME peut tomber sur l'appli de test usine.
- Risques :
  - ADB réseau en clair sur le port 5555.
  - Désactiver `setupwraith` (assistant de configuration Google TV) peut provoquer une boucle de crash et effacer les Wi-Fi enregistrés.
  - Les mises à jour firmware réactivent des paquets.
  - `WRITE_SECURE_SETTINGS` et `ACCESS_FINE_LOCATION` sont des permissions larges.
  - Le dépôt contient des prompts destinés aux agents IA.
- Modules réutilisables : la logique de sauvegarde et restauration de l'état (concept), la liste `KNOWN_STOCK_LAUNCHERS`, les listes de debloat Xiaomi (en lecture seule, comme référence), le pattern d'accessibilité HomeKey. Licence MIT, donc réutilisable avec attribution.
- **Intérêt : P0** comme référence technique et pour les garde-fous. Ne pas exécuter les scripts sans revue ligne à ligne.

### 2.2 roninriddle/tv-vibehack. Existe : OUI
- [FAIT] https://github.com/roninriddle/tv-vibehack : fork public de `Gathin23/cleanyourtv`, 0 étoile, licence MIT, branche `sony` (2 733 commits).
- [FAIT] Commandes décrites :
  - `pm disable-user`, `pm enable --user 0`
  - `settings put secure screensaver_components`
  - `settings put global private_dns_specifier/private_dns_mode`
  - `cmd locale set-app-locales`, `adb tcpip 5555`
- [FAIT] Restauration identique à l'upstream, plus `check.py --fix`. Le launcher annonce une taille d'environ 518 Ko, un minSdk 26, et aucune permission réseau. Le README mentionne 31 listes Xiaomi.
- Risques : identiques à l'upstream. Ce fork n'apporte pas de valeur démontrée.
- **Intérêt : à écarter** au profit de l'upstream.

### 2.3 coraspirin/android-tv-lite-launcher. Existe : OUI
- [FAIT] https://github.com/coraspirin/android-tv-lite-launcher : projet « Kutu », un flux de travail Claude Code + ADB pour Mi Box S (MIBOX4, Android TV 9, API 28, armv7). 28 commits, 5 étoiles.
- [FAIT] Composants :
  - Kutu Home (`local.kutu.home`, Java sans dépendance, sans permission réseau)
  - Kutu Mirror (fork GPL-3.0 de jqssun/android-airplay-server)
  - Kutu Transfer (`REQUEST_INSTALL_PACKAGES`, port 8787 protégé par PIN)
- [FAIT] Licence globale non indiquée sur la page. À vérifier avant toute réutilisation.
- [FAIT] `MIBOX-CLAUDE-MASTER-GUIDE.md` (https://github.com/coraspirin/android-tv-lite-launcher/blob/main/MIBOX-CLAUDE-MASTER-GUIDE.md), environ 1 600 lignes, résumé comme donnée :
  - Règles posées : pas de root, pas de `/system`, pas de désinstallation, changements réversibles uniquement.
  - Déroulé : état de référence en lecture seule, infrastructure de restauration créée avant toute modification, debloat par lots avec redémarrage, checkpoints humains, ADB désactivé en dernier.
  - Commandes :
    - `pm disable-user --user 0 <PKG>`
    - `cmd package set-home-activity local.kutu.home/.HomeActivity`
    - `cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME`
    - `settings put global window_animation_scale 0.5`
  - Interdits : `pm clear` et `pm trim-caches` hors applis Kutu. « Never uninstall stock launcher ».
  - Restauration : `RESTORE-ALL.ps1` réactive uniquement `PROJECT-PACKAGES.txt`. Les désactivations antérieures au projet sont conservées (`PRESERVED-PRIOR-DISABLES.txt`).
  - Note Xiaomi : un filtre HOME stock avec `priority=2` peut l'emporter sur `set-home-activity`. Liste de debloat propre au Mi Box S, à ne pas transposer à un autre modèle.
- Risques :
  - Le guide est conçu pour qu'un agent exécute des commandes ADB modifiant l'appareil.
  - Désactiver la pile vocale (katniss) casse la recherche vocale.
  - AirPlay sans PIN par défaut, trafic en clair autorisé.
  - La cible (Mi Box, Android 9) est différente de notre TV.
- **Intérêt : P1** pour la méthodologie (état de référence, liste de ce que le projet a modifié, restauration ciblée, test `resolve-activity`). Pas de code à reprendre directement.

### 2.4 aradhyas8/Plume_Launcher. Existe : OUI
- [FAIT] https://github.com/aradhyas8/Plume_Launcher : licence GPL-3.0, 447 étoiles, 68 forks, 367 commits. Package `dev.plume`, Gradle Kotlin DSL. README : APK d'environ 0,6 Mo, « no third-party libraries », Android 8.0 minimum. Usage de Compose non confirmé.
- [FAIT] Manifest (https://raw.githubusercontent.com/aradhyas8/Plume_Launcher/main/app/src/main/AndroidManifest.xml) :
  - Permissions : `INTERNET`, `ACCESS_NETWORK_STATE`, `REQUEST_INSTALL_PACKAGES`, `REQUEST_DELETE_PACKAGES`, **`READ_TV_LISTINGS`**, `com.android.providers.tv.permission.READ_EPG_DATA`, `READ_MEDIA_IMAGES`, `READ_EXTERNAL_STORAGE` (max 32), **`WRITE_SECURE_SETTINGS`**, `SYSTEM_ALERT_WINDOW`.
  - Services : accessibilité `.HomeOverride`, écouteur de notifications `.MediaListener`.
  - Filtres d'intent : `MAIN` + `HOME`/`DEFAULT`/`COMMON_HOME`, `LEANBACK_LAUNCHER`, et `android.intent.action.ALL_APPS`. Ce dernier filtre est pertinent pour Xiaomi (voir § 3.1).
- [FAIT] Procédure Xiaomi/HyperOS du README (https://github.com/aradhyas8/Plume_Launcher/blob/main/README.md) :
  1. `adb shell pm grant dev.plume android.permission.WRITE_SECURE_SETTINGS`, pour activer le service d'accessibilité, grisé pour les applis installées hors store sur Android 13+.
  2. Paramètres > Réglages généraux > appui court sur le bouton marche = **Arrêt** au lieu de « Écran éteint ». Le mode « Écran éteint » tue Plume.
  3. `adb shell settings put system str_killbackgroud_pkg_white_list dev.plume` (faute d'orthographe d'origine conservée), puis `adb reboot`.
  - Le README indique que sur HyperOS 3, Xiaomi ouvre sa propre page d'accueil même lorsque Plume est défini comme appli HOME.
- [FAIT] Continue Watching : lit la ligne Watch Next et les chaînes d'autres applis via la permission « TV listings ».
- [FAIT] Réseau : GitHub (mises à jour), Bing, ESPN, Open-Meteo, ipwho.is, TMDB (clé envoyée en HTTP clair sur le réseau local), CDN NASA, Apple et Amazon. Pas d'analytics annoncé.
- [FAIT] `tools/plume-install.sh` : écrit l'état dans `/data/local/tmp/plume-install.state` et propose `--undo`. L'option `--disable-stock-launcher` est jugée sûre uniquement sur Fire TV ; ailleurs, elle peut casser la configuration, les entrées ou le démarrage.
- Risques :
  - Accessibilité combinée à `WRITE_SECURE_SETTINGS` et `SYSTEM_ALERT_WINDOW` : surface d'attaque importante.
  - L'auto-mise à jour depuis GitHub combinée à `REQUEST_INSTALL_PACKAGES` est un vecteur de chaîne d'approvisionnement.
  - Licence GPL-3.0 : copier du code impose la GPL à notre application.
- **Intérêt : P0**. C'est la référence la plus directe pour : gestion du HOME Xiaomi/HyperOS, survie au kill MIUI/HyperOS, lecture de Watch Next via `READ_TV_LISTINGS`. À étudier comme spécification ; réimplémenter plutôt que copier, sauf si l'on accepte la GPL.

### 2.5 tronikos/androidtvremote2. Existe : OUI
- [FAIT] https://github.com/tronikos/androidtvremote2 : bibliothèque Python du protocole Android TV Remote v2, celui de l'appli mobile Google TV. Apache-2.0, 113 commits, 139 étoiles.
- [FAIT] Fonctions : envoi de touches (liste dans TvKeys.txt), lancement d'applis par deep link, voix PCM 16 bits. Ne nécessite **ni ADB ni mode développeur**, seulement le service Android TV Remote préinstallé. Utilisée notamment par Home Assistant [HYPO, non vérifié sur la page].
- [HYPO] Ports 6466/6467 : non mentionnés sur la page.
- Risques : faibles (appairage par code affiché sur la TV).
- **Intérêt : P2**. Utile pour scripter des tests de navigation au D-pad depuis le PC, et pour vérifier quel keycode le bouton HOME Xiaomi produit côté système (comparaison avec `KEYCODE_HOME`). Ne fait pas partie du launcher.

### 2.6 FLauncher : zompinc/flauncher et original. zompinc existe : OUI ; etienn01/flauncher sur GitHub : NON
- [FAIT] https://github.com/zompinc/flauncher : « Android TV launcher with pointer/mouse support and Firebase removed ». GPL-3.0, 144 commits, Flutter/Dart, Drift (SQLite). Crashlytics, Analytics et Remote Config retirés ; navigation Unsplash désactivée. Fonctions : catégories, réordonnancement, grille ou rangées, fonds d'écran locaux. Watch Next non mentionné.
- [FAIT] https://github.com/etienn01/flauncher renvoie **HTTP 404**. L'original est sur https://gitlab.com/flauncher/flauncher (Flutter, GPL-3.0, créé le 13/05/2021, 138 commits, 17 releases ; date de dernière activité non visible). Plusieurs sources tierces attribuent FLauncher à « etienn01 », et le lien « Buy Me A Coffee » du fork zompinc pointe vers etienn01.
- [HYPO] L'original intégrait Firebase (Crashlytics/Analytics), puisque le fork dit l'avoir retiré.
- **Intérêt : P2**. Stack Flutter incompatible avec le choix Kotlin/Compose ; utile seulement pour les idées d'UX (catégories).

### 2.7 android/skills. Existe : OUI
- [FAIT] https://github.com/android/skills : dépôt Google officiel, Apache-2.0, environ 10 800 étoiles, 101 commits. Skills au format `SKILL.md` (« AI-optimized, modular instructions » fondées sur developer.android.com). Contient `tv/leanback-to-compose-tv-migration`, `jetpack-compose`, `performance`, `security`, `testing/testing-setup`, `devtools/android-cli`, `media/media3-cast-integration`, plus des manifestes de plugin Claude Code et Codex.
- Risques : faibles (source Google). Les skills restent des instructions à relire avant de les donner à un agent.
- **Intérêt : P1**. Bonnes pratiques Compose for TV, focus et performance ; aide pour les agents de développement du projet.

### 2.8 Autres launchers recherchés

**LTvLauncher. Existe : OUI**
- [FAIT] https://github.com/LeanBitLab/LtvLauncher (miroir `leanbitlab-org`) : fork de FLauncher, GPL-3.0, 893 commits, 499 étoiles, Flutter/Dart.
- [FAIT] Fonctions : Continue Watching trié par récence, **bascule d'entrées HDMI/AV**, « Home Button Fix » (service d'accessibilité pour Google TV et Fire TV), météo Open-Meteo et Breezy, sauvegarde et restauration de configuration.
- [FAIT] Annonce « no analytics », mais utilise le réseau pour la météo.
- **P1** : lire son code de bascule HDMI et de Continue Watching (côté Android natif) pour confirmer l'API utilisée.

**Arc Launcher. Existe : OUI**
- [FAIT] https://github.com/meddouribadis/arclauncher : fork de LTvLauncher, GPL-3.0, 646 étoiles, Flutter. Apparu dans la presse en avril 2026, style Apple TV.
- [FAIT] HOME : recommande `adb shell cmd package set-home-activity com.omeda.arc/.MainActivity` en gardant le launcher stock actif, ou Button Mapper.
- [FAIT] Avertissement du README : désactiver le stock casse le bouton YouTube sur Chromecast avec Google TV.
- **P2** (inspiration UI).

**« Vista launcher ». INTROUVABLE**
- Aucune recherche (web, GitHub, AlternativeTo) n'a fait remonter de launcher Android TV de ce nom. Aucune information n'a été inventée. Demander à l'utilisateur un lien ou le nom exact.

**nielsvanvelzen/tv-launcher. Existe : OUI**
- [FAIT] https://github.com/nielsvanvelzen/tv-launcher : « Experimental Android launcher with a focus on big screens », GPL-3.0, 823 commits, tag « compose », build Kotlin DSL, « early development stage ».
- [FAIT] Prévu au README : sélecteur d'entrées TV, chaînes et Watch Next.
- **P1**, car c'est le seul launcher open source Kotlin/Compose identifié. Auteur connu dans l'écosystème Jellyfin Android TV [HYPO].

**Projectivy Launcher. Pas de dépôt public trouvé**
- Les sources se contredisent : SourceForge dit « open source », AlternativeTo laisse la licence vide, un commentaire utilisateur dit « proprietary ». Aucun dépôt ni fichier LICENSE trouvé : **considéré comme non open source**.
- [FAIT, presse] Une mise à jour Google TV de 2026 aurait bloqué son override du HOME (Android Authority, page inaccessible en 403 ; reprise par gadgethacks).
- **À écarter** comme base de code.

---

## 3. Questions plateforme Android

### 3.1 Récupérer le HOME sur Android TV, cas Xiaomi/PatchWall
- [DOC] Un launcher déclare une activité `MAIN` + `CATEGORY_HOME` + `DEFAULT`, et en plus `LEANBACK_LAUNCHER` pour apparaître dans la liste d'applis TV.
- [DOC] Depuis l'API 29, `RoleManager.ROLE_HOME` existe : on vérifie avec `isRoleAvailable()` et on demande avec `createRequestRoleIntent()`, avec consentement de l'utilisateur (https://developer.android.com/reference/android/app/role/RoleManager).
- [HYPO] Sur beaucoup de builds TV, l'interface de choix du HOME par défaut n'est pas exposée et le rôle peut être indisponible. À tester avec `isRoleAvailable(ROLE_HOME)` sur notre TV.
- [FAIT, plusieurs dépôts] La voie de fait est ADB : `cmd package set-home-activity <composant>`, vérifiée par `cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.HOME`. Si le launcher stock a un filtre de priorité plus élevé, il peut l'emporter (cas Mi Box, guide coraspirin).
- [FAIT, presse et dépôts] Google TV et HyperOS peuvent ignorer le HOME par défaut et rouvrir leur propre launcher. Les contournements observés :
  1. Service d'accessibilité qui intercepte la touche (Plume `HomeOverride`, cleanyourtv `HomeKeyService`, LTvLauncher « Home Button Fix »).
  2. Désactivation du launcher stock par `pm disable-user`, une option **risquée** : boucle de démarrage, perte des entrées, HOME qui tombe sur `com.duokan.factorytest`.
  3. Remappage avec Button Mapper.
- [FAIT, blog mustafa.net, 01/11/2026, Xiaomi `MiTV-AFMU1` sous Google TV] Le bouton HOME de la télécommande Xiaomi émet **`KEYCODE_ALL_APPS`** et non `KEYCODE_HOME`. Un service d'accessibilité qui n'écoute que HOME ne se déclenche donc jamais. Plume déclare d'ailleurs un filtre `android.intent.action.ALL_APPS`.
  - URL : https://mustafa.net/2026/11/01/replace-google-tv-launcher-without-root/
  - [HYPO] À confirmer sur notre modèle avec `adb logcat | grep -i keycode` pendant un appui sur HOME.
- [FAIT, Plume] Sur HyperOS : il faut accorder `WRITE_SECURE_SETTINGS` pour activer l'accessibilité d'une appli installée hors store (Android 13+), ajouter l'appli à la liste blanche anti-kill `str_killbackgroud_pkg_white_list`, et régler l'appui court sur marche à « Arrêt ».
- [FAIT, presse] Le paramètre utilisateur « Définir PatchWall comme launcher par défaut » existe sur certains modèles. Paquets observés : `com.mitv.tvhome` et `com.mitv.tvhome.atv`.
- **Conclusion** : sur Xiaomi, il faut un service d'accessibilité qui écoute HOME **et** ALL_APPS, plus `set-home-activity`, plus la liste blanche anti-kill. **Ne jamais désactiver PatchWall ni le launcher Google** tant que notre launcher ne tient pas HOME de façon fiable après redémarrage.

### 3.2 TvProvider / Watch Next : lecture par une appli tierce
- [DOC] `TvContract.WatchNextPrograms` existe depuis l'API 26 (https://developer.android.com/reference/android/media/tv/TvContract.WatchNextPrograms). Les applis y **écrivent** leurs programmes (https://developer.android.com/training/tv/discovery/watch-next-add-programs).
- [DOC, AOSP] Manifest TvProvider (https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/AndroidManifest.xml) :

  | Permission | Niveau | Portée |
  |---|---|---|
  | `READ_EPG_DATA` | `normal` | « its own » data, « @deprecated No longer enforced » |
  | `WRITE_EPG_DATA` | `normal` | propres données |
  | `android.permission.READ_TV_LISTINGS` | **`dangerous`** (runtime) | « read (but not write) all the TV listings » |
  | `ACCESS_ALL_EPG_DATA` | `signature\|privileged` | toutes les données |
  | `ACCESS_WATCHED_PROGRAMS` | `signature\|privileged` | programmes regardés |

- [DOC, AOSP] `TvProvider.java` (https://android.googlesource.com/platform/packages/providers/TvProvider/+/refs/heads/main/src/com/android/providers/tv/TvProvider.java) : sans `ACCESS_ALL_EPG_DATA`, une sélection SQL personnalisée lève une `SecurityException`. La requête est filtrée par `package_name = <appelant>` ; si l'appelant détient `READ_TV_LISTINGS`, le filtre devient `package_name=? OR searchable=1`. Cette restriction s'applique aussi à `watch_next_program`. `WatchNextPrograms` possède bien `COLUMN_SEARCHABLE`.
- **Conclusion** : un launcher tiers peut lire les entrées Watch Next des autres applis marquées `searchable=1` **s'il obtient `READ_TV_LISTINGS` à l'exécution** (dialogue de permission). C'est ce que fait Plume. Il ne peut pas utiliser de `selection` personnalisée ; il faut filtrer côté client.
- [HYPO] Limites :
  - Sur Google TV, beaucoup d'applis migrent vers Engage SDK / Continue Watching de Google et n'alimentent plus Watch Next. Le contenu réel peut donc être pauvre.
  - Rien trouvé de spécifique à Android 12 dans la doc lue.
  - À mesurer sur la TV avec `adb shell content query --uri content://android.media.tv/watch_next_program` (lecture seule).

### 3.3 Compose for TV
- [DOC] https://developer.android.com/training/tv/playback/compose : « Compose for TV works on Android TVs with Android 5.0 (API level 21) or higher ». Utiliser `androidx.tv:tv-material` **à la place de** `androidx.compose.material3`, sans mélanger les deux (deux `MaterialTheme`). Leanback est à remplacer par Compose for TV.
- [DOC] https://developer.android.com/jetpack/androidx/releases/tv :
  - `tv-material` 1.1.0 stable (06/05/2026) et `tv-foundation` 1.0.0 stable (06/05/2026).
  - Les listes paresseuses TV (`TvLazyRow`/`TvLazyColumn`) sont dépréciées puis supprimées : utiliser `LazyRow`/`LazyColumn` de Compose Foundation.
  - L'effet Glow est désactivé sous l'API 28.
  - BOM d'exemple : `compose-bom:2026.11.01`.
- [HYPO] La politique AndroidX vise un minSdk par défaut de 23 pour les bibliothèques récentes. Recommandation : **minSdk 26** (Watch Next API 26, cible Android TV 9+), à confirmer quand la version Android de la TV sera connue.

### 3.4 TV Input Framework : entrées HDMI depuis une appli tierce
- [DOC] `TvInputManager.getTvInputList()` est public, sans permission documentée (https://developer.android.com/reference/android/media/tv/TvInputManager). Chaque `TvInputInfo` expose `isPassthroughInput()`.
- [DOC] `TvContract.buildChannelUriForPassthroughInput(inputId)` (API 21) construit l'URI de chaîne spéciale d'une entrée HDMI (https://developer.android.com/reference/android/media/tv/TvContract).
- [DOC] https://developer.android.com/training/tv/tif/tvinput : l'appli TV système « is developed specifically for the device and immutable by third-party apps ». Les API matérielles (`TV_INPUT_HARDWARE`, `acquireTvInputHardware`) sont des API système absentes de la référence publique, donc réservées aux applis signature/privilégiées [DOC par absence ; HYPO quant au niveau exact].
- [HYPO, appuyée par LTvLauncher « HDMI/AV input switching » et le projet tv-launcher] Une appli tierce change d'entrée en lançant `Intent(ACTION_VIEW, buildChannelUriForPassthroughInput(id))`, ce qui délègue à l'appli TV système Xiaomi. Afficher l'image HDMI dans notre propre UI via `TvView` n'est pas garanti. À tester sur la TV.

---

## 4. Recommandation

| Option | Description | Avantages | Inconvénients |
|---|---|---|---|
| **A. Natif from scratch** (Kotlin + Compose for TV) | Nouveau launcher, code 100 % maîtrisé | Licence libre de choix, stack voulue, aucun héritage Flutter/GPL, pas de trackers | Il faut réimplémenter le contournement HOME Xiaomi, Watch Next et les entrées |
| **B. Adapter un launcher existant** | Fork de Plume (Kotlin, GPL) ou LTvLauncher/Arc (Flutter, GPL) | Fonctions déjà prêtes (HOME Xiaomi, Continue Watching, HDMI) | GPL-3.0 imposée ; Flutter hors stack pour LTvLauncher/Arc ; Plume embarque beaucoup de réseau et de permissions sensibles à auditer et retirer ; maintenance d'un fork |
| **C. Réutiliser des modules ou patterns** | Base A, en reprenant les *mécanismes documentés* des dépôts : accessibilité HOME + ALL_APPS, liste blanche HyperOS, requête Watch Next avec `READ_TV_LISTINGS`, intent passthrough HDMI, procédure sauvegarde → modification → restauration de cleanyourtv et coraspirin | Meilleur ratio risque/effort ; le code MIT de cleanyourtv peut être repris avec attribution | Ne pas copier de code GPL (Plume, FLauncher, LTvLauncher, Arc) sans accepter la GPL ; s'en servir comme spécification |

**Recommandation : C (A + modules et patterns)**
- Launcher natif Kotlin, `tv-material` 1.1.0, Compose `LazyRow`/`LazyColumn`, minSdk 26.
- Architecture HOME en 3 couches :
  1. Filtres `HOME`/`LEANBACK_LAUNCHER`/`ALL_APPS`.
  2. `set-home-activity` par ADB, pas à pas et réversible.
  3. Service d'accessibilité optionnel (HOME + ALL_APPS), activé par `WRITE_SECURE_SETTINGS` accordé une seule fois.
- **Aucune désactivation de PatchWall ou du launcher Google en V1.**
- Debloat éventuel : hors périmètre du launcher, outil séparé inspiré de cleanyourtv (`pm disable-user` uniquement, état enregistré avant, script de restauration testé à blanc).
- Outils de test PC : `androidtvremote2` (P2) pour automatiser la navigation.

### Actions de vérification sur la TV (lecture seule, à valider par l'utilisateur)
1. Récupérer le modèle et la version : `getprop ro.product.model`, `ro.build.version.release`.
2. Lancer `adb logcat` et appuyer sur HOME pour savoir si la touche émet `KEYCODE_HOME` ou `KEYCODE_ALL_APPS`.
3. Exécuter `cmd package query-activities --brief -a android.intent.action.MAIN -c android.intent.category.HOME` pour lister les candidats HOME (PatchWall ? `com.google.android.tvlauncher` ? `com.duokan.factorytest` ?).
4. Lire `content query --uri content://android.media.tv/watch_next_program` (shell) pour estimer le contenu Watch Next réellement disponible.
5. Lister les entrées TIF disponibles (`dumpsys tv_input`).
