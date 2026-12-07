# Relevé de performances — V0.8.x (2026-12-06)

TV Xiaomi MiTV-MSSP3, Android 11, 1,87 Go de RAM, `low_ram=true`. Mesures par ADB en lecture seule (`dumpsys meminfo`, `/proc/meminfo`), sauf mention.
Comparaison avec le relevé de la V0.8.2 fait le même jour. La fluidité (images saccadées) n'a pas été remesurée dans ce tour : elle reste à faire avec `tools/adb/measure_perf.sh`.

## Mémoire de TV Home Lab

| Mesure | V0.8.2 (après une journée, économiseur) | V0.8.6 (accueil, après tests) |
|---|---|---|
| PSS totale | 186 Mo [OBS] | **130 Mo** [OBS] |
| Tas natif | 131 Mo [OBS] | **48 Mo** [OBS] |
| Activités vivantes | 10 [OBS] | **1** [OBS] |

- Les deux états ne sont pas identiques (une journée d'économiseur contre quelques minutes après l'installation). La comparaison montre une tendance, pas un gain exact [HYP].
- Cause trouvée pour la V0.8.2 : chaque séance d'économiseur restait en mémoire. Android 11 la garde par des références internes du système.
- Correctif de la 0.8.4 : l'image et les vues sont libérées à la fin de chaque séance.
- Sur l'émulateur, 5 séances d'économiseur ajoutaient :

  | | Mémoire native ajoutée [OBS] |
  |---|---|
  | Avant le correctif | +82 Mo |
  | Après le correctif | environ +11 Mo (≈ 2 Mo par séance) |

## Allègement automatique (V0.8.4)

- Sur l'émulateur, trois passages ont libéré 164, 159 et 104 Mo [OBS]. YouTube était fermé à chaque fois.
- Sur la TV, au retour sur l'accueil après Disney+ et Crunchyroll, la mémoire disponible est passée de 366 à 590 Mo [OBS].
  - Le journal de la TV tourne trop vite pour confirmer que c'est l'allègement qui a agi [HYP].
- Le relevé de la V0.8.2 avait montré que YouTube gardait 300 Mo en arrière-plan.

## Ce qui reste stable [OBS]

- Service Accueil (HomeGuard) toujours actif après chaque installation (0.8.4, 0.8.5, 0.8.6).
- Rôle Accueil toujours détenu par TV Home Lab.
- Aucun plantage pendant les tests.
- Chargement de la liste d'applis : 147 à 284 ms. Fond de saison : 460 ms.

## Tests fonctionnels sur la TV

| Fonction | Résultat |
|---|---|
| Recherche « Partout » (Google TV) | ✅ ouvre directement la fiche du programme cherché [OBS] |
| Recherche YouTube | ✅ résultats affichés [OBS] |
| Recherche Disney+ | ↗ s'ouvre sur le choix du profil ; la recherche après ce choix n'a pas été vérifiée [HYP] |
| Recherche Crunchyroll | ↗ s'ouvre (corrigé en 0.8.6), mais affiche son accueil sans faire la recherche [OBS] |
| Recherche M6+ | ↗ s'ouvre (corrigé en 0.8.6), recherche non vérifiée [HYP] |
| Recherche Netflix, Molotov | appli ouverte avec un message : aucune entrée de recherche déclarée [OBS] |
| Carte Animés, choix épisode par épisode | ✅ focus élément par élément ; lancement corrigé en 0.8.6 [OBS] |
| Carte Continuer, choix élément par élément | ✅ un épisode choisi lance directement sa lecture dans Disney+ [OBS] |
| Case de l'heure | ✅ refaite en 0.8.5 [OBS] |

## Pertes et points à surveiller

- La navigation dans la rangée des cartes est lente sur ce processeur. Des appuis rapides sur ▶ sont parfois perdus [OBS].
- Carte Animés : elle montrait plus de 20 épisodes. Il fallait une vingtaine d'appuis pour la traverser. Limitée à 8 en 0.8.6.
- Une fois, la carte « Récemment » est restée sans contour de focus visible [OBS, non reproduit]. Un appui a alors ouvert Disney+.

## Gains possibles

1. Remesurer la fluidité, puis la comparer à `PERF_V0.1.md`.
2. Mesurer la mémoire après 5 séances d'économiseur sur la TV, pour comparer avec les 186 Mo.
3. Faire défiler la rangée des cartes carte par carte, au lieu d'élément par élément quand on arrive au bord d'une carte.
4. Écrire le résultat de l'allègement dans les préférences (pas seulement dans le journal), pour le vérifier sur la TV.
