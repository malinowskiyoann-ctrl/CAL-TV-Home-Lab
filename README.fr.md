# TV Home Lab · CAL

[English](README.md) · **Français**

Un écran d'accueil Android TV sur mesure pour la famille, installé sur une Xiaomi MiTV (Android TV 11). Il remplace l'accueil Google sur la touche Accueil de la télécommande, et on peut revenir à l'original en une commande.

![Accueil TV Home Lab](docs/screenshots/accueil.jpg)

## Ce qu'il fait

- **Applis favorites** en bandeaux (logos fournis par les applis), puis toutes les applis.
- **Widgets** : météo (Open-Meteo), animés de la semaine sur Crunchyroll (AniList), reprise des séries (Watch Next d'Android TV), entrées HDMI, applis récentes, réglages rapides (image, son, réseau).
- **Fonds d'écran** : thème CAL fixe, fonds néon intégrés, ou carrousel d'images de la TV (`Pictures/`) qui change toutes les 20 min à 24 h, avec un écran de sélection.
- **Économiseur d'écran** « CAL » : l'heure en Orbitron sur le fond du moment.
- **Touche Accueil** : un service d'accessibilité redirige l'accueil Google vers TV Home Lab (le launcher Google reste installé et actif).

| Fond néon | Fond CAL | Économiseur |
|---|---|---|
| ![](docs/screenshots/fond_neon.jpg) | ![](docs/screenshots/fond_cal.jpg) | ![](docs/screenshots/economiseur.jpg) |

## Pensé pour une TV modeste

La cible a un GPU Mali-470 (OpenGL ES 2.0 seulement) et 1,8 Go de RAM. D'où quelques règles (détail dans [`shared/reports/PERF_V0.1.md`](shared/reports/PERF_V0.1.md)) : pas de flou ni de shader, une seule couche plein écran par image, dégradés « cuits » dans le fond, pas de grands panneaux remplis au repos.

Mesures historiques sur une seule TV : fluidité V0.6.0 (`tools/adb/bench_alternate.sh`, même état de TV), démarrage V0.5.7 après compilation. Ces résultats ne constituent pas une mesure de la V0.7.7.

| | Accueil Google | TV Home Lab |
|---|---|---|
| Images saccadées | 19,6 % | 8,2 % |
| Affichage à froid | | ≈ 0,8 s |
| Mémoire (PSS), V0.6.0 | | 125 Mo |

La version du code publié est **0.7.7**. Les performances de cette version restent à mesurer avec le même protocole.

## Construire et installer

Prérequis : JDK 17+, SDK Android (compileSdk 36), ADB, et le débogage ADB activé sur la TV.

Les scripts lisent l'adresse ADB de la TV dans `-Tv` ou dans la variable d'environnement `TVHOMELAB_TV` :

```powershell
$env:TVHOMELAB_TV = "<IP_TV>:5555"   # adresse de ta TV sur le réseau local
```

```powershell
# Compiler, installer, précompiler et vérifier (adapter l'adresse de la TV)
.\tools\deployment\deploy.ps1
```

Pour en faire l'accueil (aperçu sans `-Apply`, rien n'est modifié) :

```powershell
.\tools\deployment\enable-homelab.ps1 -Apply
```

Pour revenir à l'accueil Google :

```powershell
.\tools\rollback\restore-google.ps1 -Apply
```

Chaque modification de la TV et sa commande inverse sont notées dans [`shared/reports/ROLLBACK_PLAN.md`](shared/reports/ROLLBACK_PLAN.md). Aucun root, aucun paquet système désactivé.

## Organisation

| Dossier | Contenu |
|---|---|
| `android/` | Appli Kotlin + Jetpack Compose for TV (`fr.geekyoann.tv`) |
| `tools/` | Déploiement, retour arrière, mesures de performance, audit en lecture seule, génération des fonds |
| `shared/reports/` | Inventaire de la TV, carte des touches de la télécommande, performances, journal de retour arrière |
| `coordination/` | Plan, décisions, backlog |
| `research/` | Recherches (launchers existants, évolution de Google TV) |

[`ETAT_ACTUEL.md`](ETAT_ACTUEL.md) résume l'état du projet.

## Limites

- Testé sur une seule TV : Xiaomi MiTV-MSSP3 (Android TV 11). Les touches dédiées et le panneau Entrées dépendent du constructeur.
- La ville de la météo se règle dans `android/gradle.properties` (`tvhomelab.weather.city`, `.lat`, `.lon`), Paris par défaut.
- Sur Android 11, « Forcer l'arrêt » de l'appli coupe le service de la touche Accueil : l'accueil affiche alors un avertissement.

## Crédits

- Idée, design et tests : Yoann.
- Code, mesures et déploiement exécutés par **Claude Opus 5.5** dans Claude Code.
- Point de départ : [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher) (MIT, voir `android/LICENSE-product-noob`).
- Polices Inter et Orbitron (SIL OFL 1.1), icônes Tabler (MIT), météo Open-Meteo (CC BY 4.0), animés AniList : détails dans [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Les noms et logos des applis de streaming visibles sur les captures appartiennent à leurs propriétaires. Ce projet n'est affilié ni à Google ni à Xiaomi.

## Licence

[MIT](LICENSE)
