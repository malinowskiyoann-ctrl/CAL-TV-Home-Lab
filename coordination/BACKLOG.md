# BACKLOG — TV Home Lab (état des lieux du 2026-12-02, V0.6.1)

## A. Améliorer (qualité, ce qui existe déjà)

| # | Sujet | Constat [OBS] | Proposition | Effort |
|---|---|---|---|---|
| A1 | Marque de l'en-tête | « TV HOME LAB · CAL » se mélange aux logos des fonds (ex. Gurren Lagann) | La poser sur une plaque HUD comme les autres titres | XS |
| A2 | Premier appui sur Accueil après une mise à jour | Il tombe sur l'accueil Google (le service se reconnecte) | Relancer TV Home Lab automatiquement après une mise à jour (`MY_PACKAGE_REPLACED`) | S |
| A3 | Mémoire | PSS 125 Mo (budget 120) | Libérer les vignettes de la sélection, vérifier le cache de fonds | S |
| A4 | Widgets | Une carte = un seul focus : impossible de choisir un animé, un programme « à reprendre » ou une appli récente précise | Rendre chaque vignette focalisable (OK = ouvrir ce programme / cette appli) | M |
| A5 | « Continuer le visionnage » | Reste sur « Chargement… » plusieurs secondes à froid | Mettre en cache la dernière liste | S |
| A6 | Applis au démarrage | 0,8–1,9 s à froid | Mettre en cache la liste des applis et leurs bannières | M |

## B. Organiser (le projet)

| # | Sujet | Constat | Proposition | Effort |
|---|---|---|---|---|
| B1 | **Versionnage** | **Pas de dépôt Git** : aucun historique, pas de retour arrière du code | `git init` local (dépôt privé si publication un jour), premier commit propre (.gitignore déjà prêt) | XS |
| B2 | Code mort | ~350 lignes inutilisées : profils (ProfileRow/Card/Emblem), mode enfant, CalHeader, TileHero, Clock, DayPart, drapeaux GLOW_RINGS/SHOW_PROFILES/OLED_CARE… | Supprimer | S |
| B3 | HomeScreen.kt | 916 lignes, tout mélangé | Découper : en-tête, rangées, widgets, état/données | M |
| B4 | Déploiement | Fait à la main ; `tools/deployment/` et `tools/rollback/` vides | `deploy.ps1` (build → install → compilation → vérif Accueil) et `restore-google.ps1` (retour complet testé) | S |
| B5 | Fichiers | 18 APK (49 Mo) dans `builds/`, dossiers vides (`agents/*`, `shared/interfaces`…) | Ne garder que les 3 derniers APK, supprimer les dossiers vides | XS |
| B6 | Docs | SYSTEM_DEPENDENCIES, COMPATIBILITY_MATRIX, ARCHITECTURE_DECISION, DESIGN_SYSTEM décrivent encore la V0.1–V0.2 (profils…) | Mise à jour, et un `ETAT_ACTUEL.md` d'une page | S |
| B7 | Sécurité | Débogage ADB réseau toujours ouvert (port 5555) | Le couper en fin de session de travail (R3) ; décider du mode de mise à jour à distance | XS |

## C. Ajouter (nouvelles fonctions)

| # | Idée | Faisabilité sur cette TV | Effort |
|---|---|---|---|
| C1 | **Recherche / micro** : pilule « Rechercher » dans l'en-tête qui ouvre l'Assistant Google | ✅ (katniss présent) | XS |
| C2 | Rangée **« Reprendre »** pleine largeur (affiches focalisables, barre de progression) à la place de la petite carte | ✅ Watch Next lisible | M |
| C3 | **Météo sur 3 jours** et météo sur l'économiseur | ✅ Open-Meteo | S |
| C4 | **Minuteur de veille** (30/60/90 min) depuis l'accueil | 🟡 pas d'écran natif ; possible via l'appli (mise en veille programmée) à tester | M |
| C5 | **Favoris réorganisables** plus simplement : mode « Organiser » avec flèches | ✅ (existe en appui long) | S |
| C6 | **Pilotage depuis le téléphone / PC** (androidtvremote2, sans ADB) | ✅ service 6466/6467 présent | L |
| C7 | Fiches animés : OK sur une affiche → recherche de la série dans Crunchyroll | 🟡 lien profond Crunchyroll non documenté, à tester | M |
| C8 | Thème qui suit le fond : couleur d'accent extraite du fond en cours (cyan/violet/ambre) | ✅ calcul une fois par fond | S |

## En attente de la prochaine mise à jour (2026-12-02)
- Compilé et commité, **pas encore installé sur la TV** (toujours V0.7.7) :
  - Tâche Gradle `copyUiFont` : la police Inter survit à `gradlew clean assembleRelease`.
  - Attribution « OPEN-METEO.COM » (licence CC BY 4.0) en bas à droite du widget météo.
- Dépôt public GitHub : correctif Gradle publié ; attribution Open-Meteo poussée sur la branche `fix/open-meteo-attribution` (pull request à ouvrir et relire par ChatGPT).
- Synchronisation dev → public : uniquement via `tools/release/export-public.ps1` (voir `tools/release/README.md`), branche `sync/…` + pull request, jamais `main`.
