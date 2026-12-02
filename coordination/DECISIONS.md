# DECISIONS

## Actées

| ID | Date | Décision | Source |
|---|---|---|---|
| D-001 | 2026-12-01 | Racine du projet = `tvsalon/ (dossier local)` (correspond à `GeekYoann-TV/`) | Coordinator |
| D-002 | 2026-12-01 | Toute commande ADB cible `-s <IP_TV>:5555` (un téléphone est aussi branché en USB) | Audit |
| D-003 | 2026-12-01 | Profils familiaux internes au launcher (Android limité à 1 utilisateur) | Audit [OBS] |
| D-004 | 2026-12-01 | Pas de Plex. Applis prioritaires : Netflix, Disney+, Prime Video, Apple TV, Crunchyroll, YouTube (toutes installées) | Yoann + Audit |
| D-005 | 2026-12-01 | Pas de flou, shader ni fond vidéo (GLES 2.0, low_ram) | Audit |
| D-006 | 2026-12-01 | Les logos des services sont affichés via les bannières officielles des applis, jamais redessinés | Risque R-07 |

| D-007 | 2026-12-01 | **Profils retirés** (V0.3, demande de Yoann) et remplacés par des widgets ; accueil unique « famille » | Yoann |
| D-008 | 2026-12-01 | Zones fixes (fond, en-tête, heure, titre) / zones mobiles (rangées) : seules les rangées défilent | Yoann |
| D-009 | 2026-12-01 | Icônes : Tabler Icons (MIT), converties par `tools/design/svg_to_vector.py` | Yoann |

| D-010 | 2026-12-02 | Touche Accueil : le launcher Google (priorité 2) gagne toujours ; ADB ne peut pas désactiver son écran ; désactiver le paquet entier est exclu (panneau Entrées, micro). **Méthode retenue par Yoann : service d'accessibilité minimal `HomeGuardService`** (filtré sur le paquet tvlauncher, ne lit aucun contenu). Flash de l'accueil Google mesuré : 77–288 ms | Yoann |

| D-011 | 2026-12-02 | **Projet renommé « TV Home Lab »** (demande de Yoann) : nom de l'appli, en-tête « TV HOME LAB · CAL », économiseur, service d'accessibilité, bannière, documentation. **Conservés volontairement** : paquet `fr.geekyoann.tv` (le changer = nouvelle appli, autorisations et bouton Accueil à refaire), dossier `tvsalon/ (dossier local)`, noms des anciens APK, préférences internes. Nouveaux APK : `builds/tvhomelab-<version>-release.apk`. Dossier de fonds sur la TV : `Pictures/TVHomeLab` (l'ancien `Pictures/GeekYoann` reste lu) | Yoann |

| D-012 | 2026-12-02 | Carrousel : rythme **20 min** ajouté (rythmes en minutes 20/60/120/300/1440, migration de l'ancien réglage en heures) + écran **« Sélection… »** (vignettes, OK = retenir/retirer, Tout/Aucune ; si aucune n'est retenue, toutes tournent) | Yoann |
| D-013 | 2026-12-02 | Titres en **Orbitron** (SIL OFL 1.1) sur **plaques HUD** (petits fonds sombres biseautés + liseré d'accent) pour rester lisibles sur les fonds animés ; même style pour l'heure de l'économiseur | Yoann |

## En attente de Yoann

| ID | Question | Recommandation |
|---|---|---|
| Q-001 | ✅ VALIDÉ le 2026-12-01 — ADR-001 (Kotlin + Compose for TV, sous condition de perf G2), **en partant d'un fork allégé de product-noob/android-tv-launcher (MIT)**. Voir `research/repositories/AUDIT_product-noob_android-tv-launcher.md` | Oui |
| Q-002 | ✅ Tranché le 2026-12-01 : Yoann a demandé des widgets. Réseau autorisé pour la météo (Open-Meteo, ville configurable, sans clé) et les animés (AniList public, filtrés Crunchyroll). Aucune donnée personnelle envoyée | — |
| Q-003 | Avatars de personnages sous licence : usage privé uniquement, avec un dépôt Git jamais public ? | Oui, plus des avatars originaux de repli |
| Q-004 | ~~Redémarrage de la TV~~ fait le 2026-12-01 | — |
