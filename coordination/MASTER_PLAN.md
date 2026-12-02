# MASTER_PLAN — TV Home Lab

Cible : Xiaomi **MiTV-MSSP3** (<IP_TV>), Android TV 11, launcher Google. Livrables de la phase 0 : `shared/reports/`, `research/`, `design/design-system/`.

## État au 2026-12-01

| Domaine | État |
|---|---|
| Organisation du projet | ✅ Arborescence, CLAUDE.md, coordination |
| Découverte réseau | ✅ TV identifiée, ADB autorisé |
| Audit non destructif | ✅ Complet après redémarrage, télécommande cartographiée (`REMOTE_KEYMAP.md`) : **Gate G1 atteinte** |
| Recherche dépôts / docs | ✅ `research/REPOSITORY_RESEARCH.md` (recommandation C : natif Kotlin/Compose, mécanismes repris sans code GPL) |
| Design system | ✅ v0 (`design/design-system/DESIGN_SYSTEM.md`) |
| Décision d'architecture | ✅ ADR-001 validé : fork allégé de product-noob (Kotlin + Compose for TV), sous condition de perf G2 |
| Développement | ✅ **V0.5.1 : TV Home Lab est l'accueil de la TV** (touche Accueil, démarrage). Gate G5 validée (2 allers-retours, dont 1 après redémarrage). Prochaine étape : V1.0 (usage familial quelques jours, checklist des 13 points, désactivation d'ADB réseau) |

## Feuille de route

| Version | Contenu | Gate de sortie |
|---|---|---|
| **V0.0** Diagnostic | Audit complet (après redémarrage), test des touches de la télécommande, mesure des lancements d'applis | G1 |
| **V0.1** Prototype | APK indépendant : grille des 6 applis + autres applis installées, navigation D-pad, lancement. Mesures de perf | **G2 (perf)** |
| **V0.2** Identité | Thème CAL, profils visuels, fonds, focus lumineux | G3 |
| **V0.3** Profils | 4 profils internes, favoris, mode enfant Léo/Evan, persistance DataStore | G3 |
| **V0.4** Intégration | Entrées HDMI (via LiveTV), Paramètres, Watch Next s'il est lisible, économiseur d'écran (option) | G4 |
| **V0.5** HOME | Attribution réversible du HOME, test aller-retour | **G5** |
| **V1.0** Famille | Tests de redémarrage/veille, accessibilité, ADB désactivé | G6 |
| V2.0 | Extensions CAL facultatives | — |

## Prochaines actions (dans l'ordre)

1. ~~Redémarrage et audit complet~~ ✅ · ~~Télécommande~~ ✅ (HOME standard)
2. **[Yoann]** Valider ADR-001 (socle technique) et les décisions ouvertes de `DECISIONS.md`.
3. **[ANDROID-CORE]** Initialiser le projet Gradle dans `android/` et construire le prototype V0.1 : grille des applis, D-pad, tuile « Entrées » (VIEW_INPUTS), tuile « Paramètres ».
4. **[QA]** Installer le prototype (accord requis), mesurer la G2, puis le désinstaller ou le garder.

## Agents et responsabilités

Les espaces de travail sont dans `agents/<rôle>/`. Les résultats partagés vont dans `shared/`. Seul le COORDINATOR autorise une commande qui modifie l'état de la TV, et uniquement après accord de Yoann pour tout ce qui touche au système (voir `GATES.md`).
