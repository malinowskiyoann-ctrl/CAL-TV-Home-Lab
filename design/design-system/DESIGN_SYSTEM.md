# DESIGN_SYSTEM — TV Home Lab × CAL

> **Historique (phase 0 à V0.2).** L'état actuel du projet est dans [`ETAT_ACTUEL.md`](../../ETAT_ACTUEL.md) et `coordination/DECISIONS.md`.


Références : `design/references/maquette-01…05.webp`. Ce sont des références artistiques, **pas** des spécifications. Les contraintes matérielles priment : GLES 2.0, 1,8 Go de RAM, low_ram, canevas de **960×540 dp**.

## 1. Lecture des maquettes

Elles convergent sur une structure commune (maquettes 3 à 5) :

1. **Bandeau titre** : logo CAL hexagonal, « TV HOME LAB · CAL », horloge, météo et Wi-Fi à droite.
2. **Rangée de profils** : quatre cartes en parallélogramme (bord biseauté), le profil actif cerné de violet lumineux.
3. **Rail latéral gauche** : Accueil, Applications, CAL, Médiathèque/Sources, Paramètres.
4. **Rangée d'applis** : six tuiles, celle qui a le focus est cerclée.
5. **Rangée « Reprendre »** : n'apparaît que si les données existent réellement (voir COMPATIBILITY_MATRIX).
6. Pied de page : état du système.

À **retirer** de la version TV : les planches de palette, d'icônes et de « UI kit » (ce sont des fiches de style), les tableaux techniques (« Routage intelligent », « Orchestration »), les éléments de « Vie de famille » non alimentés par de vraies données, et Plex.

## 2. Couleurs (source unique : `GyColors.kt`)

| Jeton | Hex | Usage |
|---|---|---|
| `bg` | `#090B10` | Fond |
| `surface` | `#171D28` | Panneaux / cartes (Graphite) |
| `surfaceHi` | `#212A3A` | Carte au repos surélevée |
| `nexus` | `#20DFF2` | Cyan : focus secondaire, état en ligne |
| `accent` | `#D83BE0` | Violet/magenta : **focus principal** |
| `amber` | `#FFAD42` | CAL C, avertissements |
| `emerald` | `#34E89E` | CAL G, succès |
| `alert` | `#E04560` | Erreurs |
| `text` | `#F5F7FA` | Texte principal |
| `textDim` | `#9AA4B5` | Texte secondaire (contraste ≥ 4.5:1 sur `surface`) |

Accents par profil : Yoann `nexus`+`accent`, Marion rose `#FF7EB6` + jade `#3FBF9F`, Léo ambre + bleu nuit `#3A6FF2`, Evan rouge `#E8323C` + bleu `#2B6CE6`.

## 3. Typographie

- Titres : **Orbitron** (OFL), uniquement pour les titres et les noms de profil, en majuscules et en grande taille.
- Interface : **Inter** (OFL).
- Tailles minimales à 3 m (en dp sur le canevas 960×540) : corps 16, libellés de tuiles 18, titres de section 22, noms de profil 24–28. **Profils enfants : ×1,25.**
- Polices embarquées dans l'APK (pas de chargement réseau).

## 4. Forme et matière

- **Panneau CAL** : rectangle à un coin biseauté (8 dp), contour 1 dp `#FFFFFF14`, fond `surface`. Dessiné avec un `GenericShape`. C'est très peu coûteux.
- **Carte profil** : parallélogramme incliné de 8° (`GenericShape`). Image recadrée dedans.
- **Focus** : contour de 2 dp en `accent`, **échelle 1,06** et halo **pré-rendu** (un PNG 9-patch flouté produit en amont, **pas** de flou à l'exécution). Animation de 120 ms maximum.
- **Motifs** : les « /// » obliques (signature CAL) servent de séparateurs, dessinés en vecteur.
- Interdits sur cette TV : `Modifier.blur`, `RenderEffect`, `RuntimeShader` (API 33), fonds vidéo, particules, parallaxe continue, transparences empilées en plein écran.

## 5. Composants (à créer dans `android/app/.../ui/components`)

| Composant | Description |
|---|---|
| `GyPanel` | Panneau biseauté standard |
| `ProfileCard` | Carte profil inclinée, avatar, nom, centres d'intérêt |
| `AppTile` | Bannière officielle de l'appli (chargée via PackageManager), focus CAL |
| `NavRail` | Rail gauche à 5 entrées, icônes et libellés |
| `StatusBar` | Horloge, Wi-Fi, (météo optionnelle) |
| `SectionHeader` | Titre de section + « /// » |
| `KidsTile` | Grande tuile simplifiée (profils Léo et Evan) |

## 6. Ressources visuelles

- Les **avatars** des maquettes représentent des personnages protégés (Shinji Ikari, Maomao, Spider-Man) et des marques (NERV). Ils sont acceptables pour un **usage strictement privé** sur la TV familiale, mais jamais dans un dépôt public ni dans un partage. Ils iront dans `design/avatars/` (qui ne doit pas être versionné publiquement). Il faudra aussi prévoir des avatars originaux de repli.
- **Logos des services** : on n'embarque jamais de logos redessinés. On affiche la bannière que chaque appli fournit au système.
- **Fonds d'écran** : WebP 1920×1080, ≤ 400 Ko chacun, un seul en mémoire à la fois, assombri par un dégradé statique pour garder la lisibilité.

## 7. Modes enfants (Léo, Evan)

Tuiles 1,5× plus grandes, au plus six choix par écran, icône + couleur + mot pour chaque entrée, aucun texte secondaire, focus très visible (contour de 4 dp), pas d'animation de fond.

## 8. Révision typographique (2026-12-02) : cohérence avec les fonds animés

Constat sur la TV : la plupart des fonds du carrousel (29 images de Yoann) sont **très chargés, contrastés, avec des liserés néon dorés et violets**. Le texte blanc posé directement dessus perd en lisibilité.

- **Titres** (marque, titre de page, titres de section, heure de l'économiseur) : **Orbitron** (SIL OFL 1.1, `android/third_party/Orbitron-OFL.txt`), en majuscules, graisse 600–700, espacement modéré. C'est la typographie « HUD » des maquettes CAL.
- **Texte courant** : Inter, inchangé.
- **Plaques HUD** : chaque titre est posé sur une petite plaque sombre (fond `#090B10` à 70–80 %), coin biseauté, avec un liseré d'accent à gauche. Ce sont de **petites surfaces**, pas des panneaux plein format, conformément à la règle perf n°5. La lisibilité ne dépend plus du fond.
- Les ombres de texte floutées sont évitées dans l'accueil (coût GPU). L'économiseur, en Views et statique, peut garder une ombre.
