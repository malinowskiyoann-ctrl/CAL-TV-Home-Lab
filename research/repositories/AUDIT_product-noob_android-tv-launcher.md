# Audit de code : product-noob/android-tv-launcher

- Date : 2026-12-01
- Méthode : clone `--no-checkout` dans un dossier isolé (scratchpad, hors projet), hooks Git désactivés, lecture fichier par fichier. **Aucun build, aucun script, rien d'exécuté. Rien d'installé sur la TV.**
- Version auditée : 30 commits, dernier commit le 2026-11-12. 56 fichiers, 3,4 Mo.
- Le `CLAUDE.md` du dépôt a été lu comme une donnée (documentation de l'auteur), pas comme une instruction.

## 1. Identité

| Élément | Constat |
|---|---|
| Licence | **MIT**, © 2026 Prince Jain : réutilisation et modification libres, en gardant la mention de copyright |
| Langage | Kotlin, environ 2 270 lignes, dont `HomeScreen.kt` (1 011 lignes, monolithique) |
| UI | Jetpack Compose + `androidx.tv:tv-material` 1.0.0 (BOM Compose 2024.12.01) |
| Dépendances | core-ktx, activity-compose, compose foundation/ui, tv-material, palette. **Rien d'autre** : pas de Firebase, d'analytics, de bibliothèque réseau (HttpURLConnection seulement) ni de mise à jour automatique |
| Build | AGP 8.10, Gradle 8.11.1, Kotlin 2.0.21, JDK 17, minSdk 28, compileSdk/targetSdk 35. Release avec R8, signée avec la clé debug |
| Ressources | Police Inter (OFL), 4 fonds d'écran JPEG 1920×1080 générés par IA (180 à 260 Ko) |
| `gradle-wrapper.jar` | Empreinte **différente** de celle publiée pour 8.11.1, mais elle correspond **exactement au wrapper officiel de Gradle 6.9.4** (vérifié sur services.gradle.org). Ce n'est pas malveillant, juste incohérent. **À régénérer** de toute façon |
| Divers | Un `.pyc` versionné par erreur (`tools/__pycache__`). À ignorer |

## 2. Manifest : permissions et composants

| Élément | Rôle chez l'auteur | Utile pour nous ? |
|---|---|---|
| Activité `MainActivity` : MAIN + **HOME** + DEFAULT | Écran d'accueil | ✅ Mais pour la V0.1, il faut **retirer `CATEGORY_HOME`** et mettre `LEANBACK_LAUNCHER` (appli indépendante). HOME ne reviendra qu'en V0.5 |
| `<queries>` LEANBACK_LAUNCHER | Lister les applis | ✅ Indispensable sur SDK 30 |
| `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE` | TMDB (tendances), météo | ❌ À retirer en V0.1 (local-first) |
| `ACCESS_COARSE_LOCATION` | Nom du Wi-Fi + météo | ❌ Code mort (météo jamais appelée, import Wi-Fi inutilisé) |
| `KILL_BACKGROUND_PROCESSES` | `launchFresh()` tue l'appli cible avant de l'ouvrir (Live TV, Stremio) | ❌ Inutile pour nos 6 applis |
| `PACKAGE_USAGE_STATS` (appops par ADB) | Rangée « Récents » | 🟡 Optionnel (V0.3/V0.4). Accordé par `appops`, réversible |
| `READ_LOGS`, `WRITE_SECURE_SETTINGS`, `SYSTEM_ALERT_WINDOW`, `WAKE_LOCK` | `TvPowerService` | ❌ **À retirer** (voir § 3) |
| `RECORD_AUDIO`, `FOREGROUND_SERVICE(_MICROPHONE)` | `HotwordService` (désactivé par une constante) | ❌ À retirer |
| Service d'accessibilité `TvPowerService` | Suivre l'Apple TV en CEC (mise en veille, réveil, dalle OLED) | ❌ À retirer |

## 3. Comportements à risque (code lu)

1. **`TvPowerService`** (259 lignes) est un service d'accessibilité qui :
   - lit en continu `logcat -s HDMI` (`READ_LOGS`) ;
   - interroge toutes les 2 s une propriété système Xiaomi (`sys.screen.turn_on`) par réflexion ;
   - écrit `screensaver_activate_on_sleep` (`WRITE_SECURE_SETTINGS`) ;
   - met la TV en veille via `GLOBAL_ACTION_LOCK_SCREEN` ;
   - prend des wake locks et bascule automatiquement sur l'entrée HDMI au réveil.

   Tout cela est taillé pour **l'Apple TV + OLED de l'auteur**. Chez nous, ça ajouterait un service permanent sur une TV low_ram avec un watchdog déjà fragile, et le CEC est désactivé. **À supprimer.**
2. **`MainActivity.onResume`** : pendant les 3 premières minutes après le démarrage, le premier affichage de l'accueil **bascule automatiquement sur une entrée HDMI** (`switchToHdmiDevice`). Sur ta TV, ça ouvrirait une entrée HDMI au lieu de l'accueil. **À supprimer.**
3. **`launchFresh()`** tue le processus de l'appli avant de la lancer (`killBackgroundProcesses`). **À remplacer** par un lancement normal.
4. **`deploy.sh`** enchaîne en une seule fois : install, 5 permissions et appops, activation du service d'accessibilité (`settings put secure enabled_accessibility_services`, en prenant soin de garder les existants), `cmd package compile`, puis **`set-home-activity` immédiat**. C'est contraire à notre plan par étapes et à nos gates. **Ne pas l'utiliser** : on écrira nos propres scripts avec `-s <IP_TV>:5555` et une commande inverse pour chaque étape.
5. **Réseau** : sans clé TMDB **à la compilation**, aucune requête n'est faite (fonctions court-circuitées). La météo est du code mort. Le reste est hors ligne.
6. **`debloat/`** : `pm uninstall -k --user 0` sur 31 paquets Xiaomi, dont PatchWall, les mises à jour et la télémétrie. **Hors périmètre**, ne rien exécuter. Deux informations utiles :
   - « ne jamais retirer `com.xiaomi.android.tvsetup.partnercustomizer` », sinon `com.mediatek.tv.service` crashe en boucle. C'est cohérent avec notre observation : **c'est lui qui gère les touches Netflix, Prime, Entrées et Paramètres** ;
   - vérifier les boucles de crash avec `dumpsys dropbox | grep -c system_app_crash`.

## 4. Ce qui est bon et réutilisable

| Fichier | Intérêt |
|---|---|
| `Apps.kt` | Inventaire LEANBACK, bannières officielles chargées à l'exécution (pas de logos embarqués), couleur de halo extraite par Palette, favoris et ordre persistants. **Très proche de notre besoin** |
| `Inputs.kt` | Tuiles HDMI connectées via TIF + `buildChannelUriForPassthroughInput` (le nom de l'appareil vient du CEC). Lecture seule, à tester sur notre TV |
| `Glass.kt` | Effet « verre » **sans flou temps réel** : flou CPU unique sur une image réduite à 160 px, puis dessinée derrière les panneaux. **Exactement la technique compatible GLES 2.0** que demande notre design system |
| `Wallpaper.kt` | Fonds par moment de la journée, décodés seulement quand l'accueil est visible et libérés ensuite. Dérive animée désactivée. Bonne gestion de la mémoire |
| `HomeScreen.kt` | `minimalScroll()` (corrige le défilement agressif de Compose for TV), `requestFocusWhenAttached()` (focus au démarrage à froid), menu appui long (déplacer, ajouter, retirer des favoris), timers en pause quand l'accueil est masqué |
| Pratiques notées par l'auteur | Toujours livrer en **release R8** (le debug Compose est trop lent sur TV) ; surveiller `dumpsys meminfo` (une ancienne version fuyait 20 Mo/min) ; ne jamais envoyer de `input keyevent` si une vidéo est à l'écran |

## 5. Compatibilité avec ta TV (MiTV-MSSP3)

| Critère | Évaluation |
|---|---|
| Android 11 / SDK 30 contre minSdk 28 | ✅ |
| Même marque et même OS que la TV de l'auteur (Xiaomi Android TV 11, MediaTek) | ✅ Mais lui a un OLED haut de gamme, **sans doute plus de RAM et un meilleur GPU** [HYP] |
| GLES 2.0 / Mali-470 | 🟡 Pas de RenderEffect ni de shader dans le code (bon signe). Points de vigilance : grands `drawImage` plein écran + dégradés superposés, et l'animation de halo au focus. **À mesurer (Gate G2)** |
| Mémoire (1,8 Go, low_ram, tas 192 Mo) | 🟡 Fond d'écran décodé en ARGB_8888 (~8 Mo) + copies floues + bannières 400×225. Probablement sous les 120 Mo, à mesurer |
| `OLED_CARE` (décalage de pixels, assombrissement au repos et la nuit) | À désactiver si ta dalle est LCD (500 nits HDR suggère du LCD [HYP]) |
| compileSdk 35 | La plateforme 35 n'est pas installée (36/37 le sont). Passer compileSdk à 36 suffit |
| Textes | En anglais et codés en dur. Il faut des `strings.xml` FR |
| Profils, mode enfant, thème CAL | Absents : c'est notre travail |

## 6. Verdict

**Feu vert pour s'en servir comme base (fork MIT)**, à condition d'**alléger d'abord** :

1. Supprimer : `TvPower.kt`, `Hotword.kt`, `Trending.kt`, `Weather.kt`, `Http.kt`, `deploy.sh`, `debloat/`, `tools/wallpapers.py`, les fonds IA, le `.pyc`.
2. Manifest V0.1 : retirer `CATEGORY_HOME`, ajouter `LEANBACK_LAUNCHER`, retirer toutes les permissions sauf `<queries>`. Nouveau paquet `fr.geekyoann.tv`.
3. `MainActivity` : retirer la bascule HDMI au démarrage et `launchFresh`.
4. Régénérer le wrapper Gradle, passer à compileSdk 36 et à tv-material 1.1.0.
5. Garder `LICENSE` + mention « basé sur product-noob/android-tv-launcher (MIT) ».
6. Ensuite : thème CAL, tuile Entrées (`VIEW_INPUTS`), profils, FR.

C'est environ **1 300 lignes réutilisées sur 2 270**. On gagne surtout la mécanique TV déjà déboguée (focus, défilement, bannières, mémoire, verre sans GPU). Le visuel sera de toute façon refait aux couleurs CAL.

**Risque résiduel principal :** les performances sur le Mali-470. C'est la Gate G2, à mesurer dès le premier build allégé.
