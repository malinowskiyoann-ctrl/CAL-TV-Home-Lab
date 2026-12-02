# COMPATIBILITY_MATRIX — fonctions souhaitées et faisabilité réelle

> **Historique (phase 0 à V0.2).** L'état actuel du projet est dans [`ETAT_ACTUEL.md`](../../ETAT_ACTUEL.md) et `coordination/DECISIONS.md`.


TV : MiTV-MSSP3, Android 11 (SDK 30), Mali-470 GLES 2.0, 1,8 Go de RAM, low_ram. Légende : ✅ faisable · 🟡 partiel / à tester · ❌ impossible sans root ni privilèges système · [OBS]/[DOC]/[HYP]

| Fonction (maquette) | Piste technique | Faisabilité | Justification |
|---|---|---|---|
| Lister les applis installées | `PackageManager.queryIntentActivities(LEANBACK_LAUNCHER)` | ✅ | SDK 30 : il faut déclarer `<queries>` pour LEANBACK_LAUNCHER [DOC] ; 23 activités observées [OBS] |
| Lancer les 6 applis prioritaires | `getLeanbackLaunchIntentForPackage()` | ✅ | Les 6 sont installées avec une activité leanback [OBS] |
| Icônes / bannières officielles | `ApplicationInfo.loadBanner()` | ✅ | Bannières fournies par les applis, rendu fidèle sans reproduire de logos |
| Navigation à la télécommande | Compose for TV (focus D-pad) | ✅ | [DOC] |
| Horloge / date | API Android | ✅ | |
| Météo (ville configurable) | API météo réseau | 🟡 | Demande un accès Internet à un service tiers ; contraire au local-first, à décider |
| État Wi-Fi | `ConnectivityManager` | ✅ | |
| Profils familiaux | Profils **internes** au launcher (DataStore/Room) | ✅ | Les utilisateurs Android sont impossibles : max_users = 1 [OBS] |
| Profils dans Netflix/Disney+ | — | ❌ | Les profils internes des applis ne sont pas pilotables. Le launcher ouvre l'appli, l'utilisateur choisit son profil dedans |
| Rangée « Reprendre » (Dark, Silo…) | TvProvider Watch Next + permission `READ_TV_LISTINGS` | ✅ **[OBS 2026-12-01]** Lecture effective (Alerte Cobra, Euronews), sans position de lecture publiée par ces applis. Netflix et les autres n'y figuraient pas au moment du test | D'après la source AOSP, `READ_TV_LISTINGS` (accordée à l'exécution) donne accès aux lignes Watch Next des autres applis marquées `searchable=1`. Une sélection SQL personnalisée est refusée, il faut filtrer dans l'appli. `READ_EPG_DATA` n'est plus appliquée [DOC, voir REPOSITORY_RESEARCH]. Le contenu réellement publié par Netflix et les autres est à mesurer [TODO]. **Pas de faux contenu :** la rangée est masquée si elle est vide |
| Deep link vers un programme | Intents documentés (YouTube `vnd.youtube:`, Netflix `nflx://` non officiel…) | 🟡 | YouTube : documenté. Les autres ne sont pas garantis. À tester appli par appli |
| Entrées HDMI | Intent `com.android.tv.action.VIEW_INPUTS` (panneau natif) ; TIF pour la liste | ✅/🟡 | Le panneau Entrées natif est observé (`InputsPanelActivity` du launcher Google) [OBS]. Son lancement depuis une appli tierce reste à tester. Tuiles HDMI directes : `buildChannelUriForPassthroughInput` + ACTION_VIEW [HYP] |
| HDMI-CEC | HdmiControlManager | ❌ direct / ✅ préservé | API système. On ne la touche pas, on la préserve |
| Volume / son / image | Ouvrir les Paramètres (`Settings.ACTION_SETTINGS`) | ✅ | Délégation aux réglages natifs |
| Contrôle parental réel | — | 🟡 | Pas de device_admin, pas de multi-utilisateur [OBS]. Le filtrage dans le launcher se contourne (Paramètres, touches dédiées, Assistant). Le vrai contrôle passe par les profils Kids **dans** chaque appli et par le code PIN natif de LiveTV. Le launcher ne pourra qu'aider (mode enfant visuel). **Ne pas présenter ça comme de la sécurité.** |
| Temps d'écran | `UsageStatsManager` | 🟡 | Demande `PACKAGE_USAGE_STATS` (accordable via `appops` par ADB, réversible). Mesure possible, blocage non fiable |
| Remplacement du HOME | Activité `CATEGORY_HOME` + `cmd package set-home-activity` | ✅ probable | La touche Accueil envoie `KEYCODE_HOME` et passe par l'intent HOME standard [OBS]. L'aller-retour reste à tester (Gate G5) |
| Touches dédiées Netflix / Prime / Entrées / Paramètres | Xiaomi PartnerCustomizer (GlobalKey) | ✅ préservées | Indépendantes du launcher [OBS] |
| Économiseur d'écran TV Home Lab | `DreamService` | ✅ | Option V0.4 |
| Animations / halos néon | Compose `animate*`, dégradés statiques | 🟡 | GLES 2.0 + low_ram : animations courtes de focus seulement. Pas de flou, shader ni fond vidéo |
| Shaders AGSL | `RuntimeShader` | ❌ | Demande l'API 33 ; la TV est en API 30 |
| Fonds d'écran HD | Images WebP 1920×1080 pré-réduites | ✅ | Une seule image chargée à la fois, ~1–2 Mo décodés en RGB_565 si besoin |
| Contrôle réseau depuis le PC | androidtvremote2 (port 6466/6467) | ✅ | Service présent [OBS] |
| Intégration CAL / agents | — | Hors périmètre V1 | Aucune dépendance LLM dans le launcher |

## Budget de performance proposé (à valider par mesure)

- Mémoire du launcher au repos : **≤ 120 Mo PSS** (limite de tas 192 Mo, système low_ram). Référence mesurée : le launcher Google consomme 111 Mo [OBS]
- Démarrage à froid : ≤ 1,5 s jusqu'au premier focus
- Navigation : aucune image saccadée sur un déplacement de focus (mesure `gfxinfo` après redémarrage)
- Lancement d'appli : délai ajouté par le launcher ≤ 100 ms par rapport à tvlauncher
