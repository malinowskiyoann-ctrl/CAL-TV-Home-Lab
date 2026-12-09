# CAL · TV Home Lab

**A lightweight, customizable Android TV home screen for modest hardware.**

[English](README.md) · [Français](README.fr.md)

![CAL TV Home Lab home screen](docs/screenshots/accueil.jpg)

![Version](https://img.shields.io/badge/version-0.7.7-7C3AED) ![Platform](https://img.shields.io/badge/platform-Android%20TV-3DDC84) [![License: MIT](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

## Overview

TV Home Lab is an experimental, family-oriented Android TV launcher built with Kotlin and Jetpack Compose for TV. It prioritizes remote-control navigation, visual personalization and rendering efficiency. The original Google launcher remains installed; changes are designed to be reversible.

**Status:** source snapshot 0.7.7 · tested on one Xiaomi MiTV-MSSP3 running Android TV 11. Wider compatibility is not yet established.

## Features

- Favorite applications and an all-apps view.
- Weather, weekly anime listings, Watch Next, HDMI inputs, recent apps and quick settings.
- CAL and neon wallpapers, plus a configurable local image carousel.
- CAL clock screensaver.
- Optional Home-button redirection through an accessibility service.

| Neon theme | CAL theme | Screensaver |
|---|---|---|
| ![](docs/screenshots/fond_neon.jpg) | ![](docs/screenshots/fond_cal.jpg) | ![](docs/screenshots/economiseur.jpg) |

## Performance-first design

The reference television has a Mali-470 GPU and approximately 1.8 GB of RAM. The design avoids expensive real-time blur, minimizes full-screen layers and uses pre-rendered wallpaper effects.

Historical measurements from the same device:

| Metric | Google launcher | TV Home Lab |
|---|---:|---:|
| Janky frames (0.6.0) | 19.6% | 8.2% |
| Foreground PSS (0.6.0) | — | 125 MB |
| Cold first display (0.5.7, compiled) | — | 0.7–0.9 s |
**Redonner de l'intérêt à une Android TV que plus personne ne met à jour.**
TV Home Lab est un écran d'accueil léger, familial et personnalisable pour une télé qui marche encore très bien.

![Accueil TV Home Lab, thème de Noël](docs/screenshots/accueil_noel.jpg)

**[→ Installer pas à pas (tutoriel simple)](docs/TUTORIEL.md)** · **[▶ Présentation de la V0.8 en vidéo (3 min)](https://youtu.be/a4bDpws0nVo)**

## Pourquoi ce projet

La télé du salon est une Xiaomi MiTV sous Android TV 11 :
- 1,8 Go de RAM ;
- un GPU Mali-470 limité à OpenGL ES 2.0 ;
- un dernier correctif de sécurité qui date de **décembre 2023**.

Elle n'a reçu ni nouvelle version d'Android, ni le nouvel accueil Google TV. L'accueil d'origine met en avant des contenus recommandés et rame sur ce matériel.

Beaucoup de téléviseurs et de box sont dans ce cas : l'écran est en parfait état, mais le logiciel n'évolue plus. Plutôt que de remplacer la télé, ce projet change seulement son écran d'accueil.

## Une démarche low-tech

| Principe | En pratique |
|---|---|
| **Garder le matériel** | Conçu et mesuré sur une TV modeste de 2021, sans exiger de nouvel appareil |
| **Sobre** | Ni flou, ni shader, ni fond vidéo : une seule couche plein écran par image et des dégradés précalculés. 8,2 % d'images saccadées, contre 19,6 % pour l'accueil d'origine ([mesures](shared/reports/PERF_V0.1.md)) |
| **Sans compte ni cloud** | Aucun compte, aucune IA, aucun pistage. Deux services publics sans clé : Open-Meteo (météo) et AniList (programme des animés) |
| **Respectueux de la TV** | Sans root : rien n'est flashé, désinstallé ni désactivé. Le launcher Google reste installé |
| **Réversible** | Retour à l'accueil d'origine en une commande. Chaque changement est noté avec sa commande inverse ([journal](shared/reports/ROLLBACK_PLAN.md)) |
| **Fait pour durer** | L'allègement automatique ferme les applis oubliées en arrière-plan quand la mémoire baisse ; rien n'est supprimé |
| **À la télécommande** | Tout se règle depuis le canapé, sans téléphone ni ordinateur |

## Ce qu'il fait

- **Applis favorites** en bandeaux, puis toutes les applis.
- **Thèmes de saison** : CAL toute l'année, Noël et Halloween. En mode Auto, le thème suit la date.
- **Apparence Lab**, un seul menu pour tout l'habillage :
  - thème ;
  - fond d'écran (thème CAL, fonds néon intégrés ou photos de la TV, en carrousel de 20 min à 24 h) ;
  - sélection des photos ;
  - voile de lisibilité ;
  - couleur d'accent, fixe ou prise sur le fond ;
  - décor de l'économiseur ;
  - performances.
- **Recherche** : on tape un titre, puis on choisit où chercher, partout avec Google TV ou directement dans une appli. Le launcher n'envoie rien lui-même : c'est l'appli choisie qui cherche.
- **Cartes « En ce moment »** :
  - météo ;
  - animés de la semaine sur Crunchyroll ;
  - reprise des séries ;
  - entrées HDMI ;
  - applis récentes ;
  - réglages rapides (image, son, réseau).

  Dans les animés et la reprise, chaque élément se choisit et se lance séparément.
- **Économiseur d'écran** : l'heure sur le fond du moment, avec guirlande et neige à Noël, manoir hanté à Halloween.
- **Touche Accueil** : un service d'accessibilité redirige l'accueil Google vers TV Home Lab.

| Apparence Lab | Recherche | Économiseur de Noël |
|---|---|---|
| ![](docs/screenshots/apparence_lab.jpg) | ![](docs/screenshots/recherche.jpg) | ![](docs/screenshots/economiseur_noel.jpg) |

The jank reduction is approximately 58% relative to the baseline in that particular comparison. These are historical observations, not independently replicated results or benchmarks of 0.7.7. Memory in 0.6.0 exceeded the project's 120 MB budget.

> **Première fois ?** Suivez le **[tutoriel pas à pas](docs/TUTORIEL.md)** : de l'activation du mode développeur sur la TV jusqu'au retour arrière, sans connaissances techniques.

**Prérequis :** JDK 17+, SDK Android (compileSdk 36), ADB, et le débogage ADB activé sur la TV.

Les scripts lisent l'adresse ADB de la TV dans le paramètre `-Tv` ou dans la variable d'environnement `TVHOMELAB_TV` :

Requirements: JDK 17, Android SDK with platform 36, and the included Gradle wrapper. Minimum SDK is 28; this does not establish compatibility with every Android TV device.

```bash
cd android
bash ./gradlew clean assembleRelease
```

Compiler, installer, précompiler et vérifier :

```powershell
.\tools\deployment\deploy.ps1
```

Faire de TV Home Lab l'accueil. Sans `-Apply`, la commande montre seulement ce qu'elle ferait :

```powershell
.\tools\deployment\enable-homelab.ps1
.\tools\deployment\enable-homelab.ps1 -Apply
```

Revenir à l'accueil Google :

```powershell
.\tools\rollback\restore-google.ps1 -Apply
```

## Organisation

| Dossier | Contenu |
|---|---|
| `android/` | Appli Kotlin et Jetpack Compose for TV (`fr.geekyoann.tv`) |
| `tools/` | Déploiement, retour arrière, mesures de performance, audit en lecture seule, génération des fonds |
| `shared/reports/` | Inventaire de la TV, touches de la télécommande, performances, journal de retour arrière |
| `coordination/` | Plan, décisions, idées |

[`ETAT_ACTUEL.md`](ETAT_ACTUEL.md) résume l'état du projet.

## Repository map

- Testé sur une seule TV, une Xiaomi MiTV-MSSP3 sous Android TV 11. Les touches dédiées et le panneau Entrées dépendent du fabricant. **Sur une autre TV, lisez d'abord.**
- Recherche directe :
  - Google TV et YouTube l'acceptent ;
  - Netflix et Molotov s'ouvrent sans recherche, avec un message ;
  - Crunchyroll s'ouvre mais ignore la requête.
- La ville de la météo se règle dans `android/gradle.properties` (`tvhomelab.weather.city`, `.lat`, `.lon`). Paris par défaut.
- Sur Android 11, « Forcer l'arrêt » de l'appli coupe le service de la touche Accueil. L'accueil affiche alors un avertissement.

[Current project state](ETAT_ACTUEL.md) (French) · [Contributing](CONTRIBUTING.md) · [Security](SECURITY.md) · [Roadmap](ROADMAP.md)

## Credits and license

Concept, design and testing: Yoann. Code, measurements and deployment executed with Claude Opus 5.5 in Claude Code. Public documentation maintained with ChatGPT assistance.
- Idée, design et tests : Yoann.
- Code, mesures et déploiement : **Claude** (Claude Code).
- Point de départ : [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher) (MIT, voir `android/LICENSE-product-noob`).
- Polices Inter et Orbitron (SIL OFL 1.1), icônes Tabler (MIT), météo Open-Meteo (CC BY 4.0), animés AniList : détails dans [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

Les noms et logos des applis de streaming visibles sur les captures appartiennent à leurs propriétaires. Les pochettes de programmes sont floutées. Ce projet n'est affilié ni à Google ni à Xiaomi.

Based on [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher) (MIT). Weather data by [Open-Meteo](https://open-meteo.com/); anime data via AniList. See [third-party notices](THIRD_PARTY_NOTICES.md) for component licenses and credits.

[MIT license](LICENSE). Third-party components retain their own licenses. Product names and logos belong to their owners. No affiliation with Google or Xiaomi.
