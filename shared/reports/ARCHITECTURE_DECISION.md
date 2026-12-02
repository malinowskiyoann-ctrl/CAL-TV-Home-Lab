# ARCHITECTURE_DECISION — ADR-001 : socle du launcher

> **Historique (phase 0 à V0.2).** L'état actuel du projet est dans [`ETAT_ACTUEL.md`](../../ETAT_ACTUEL.md) et `coordination/DECISIONS.md`.


Statut : **PROPOSÉ**, à valider par Yoann. La recherche sur les dépôts est dans `research/REPOSITORY_RESEARCH.md`. Si elle contredit cet ADR, il sera révisé.

## Contexte (faits observés)

- Android 11 / SDK 30. HOME actuel : launcher Google classique. PatchWall n'est pas HOME.
- **Matériel faible** : Mali-470 GLES 2.0, 1,8 Go, `low_ram=true`, tas de 192 Mo.
- Un seul utilisateur Android. Pas de device_admin.
- Les six applis prioritaires sont installées et lançables par intent leanback.

## Options

| Option | Pour | Contre |
|---|---|---|
| **A. Natif Kotlin + Compose for TV, from scratch** | Contrôle total du design CAL, code maîtrisé et léger, pas de dépendances tierces (Firebase…) | Plus de travail initial. Compose est plus lourd que les Views sur un GPU GLES 2.0 (à mesurer) |
| B. Adapter un launcher existant (ex. FLauncher, Flutter) | Démarrage rapide | Flutter embarque son moteur (Skia/Impeller) : +20–40 Mo d'APK et de RAM [HYP], gênant sur low_ram. Il faudrait réécrire l'UI de toute façon pour le style CAL |
| C. Natif + reprise de modules open source ciblés (ex. logique d'inventaire et de lancement, test HOME Xiaomi) | Combine contrôle et expérience acquise | Il faut vérifier les licences (GPL et Apache sont incompatibles dans certains sens) |

## Décision proposée

**Option A/C : application native Kotlin + Jetpack Compose for TV**, minSdk 30 / compileSdk et targetSdk 36, avec reprise *d'idées* ou de petits modules sous licence compatible après revue. L'APK sera indépendant, de paquet provisoire `fr.geekyoann.tv`.

### Condition de performance (Gate G2)

Avant d'investir dans le design, le prototype V0.1 doit tenir le budget suivant **sur cette TV** :
PSS ≤ 120 Mo, démarrage à froid ≤ 1,5 s, pas de saccade sur un déplacement de focus.
**Si Compose échoue**, on bascule le rendu de l'accueil sur des Views classiques (RecyclerView) en gardant la même architecture de données. Le design system est conçu pour fonctionner avec les deux.

### Architecture interne

```
app/
 ├─ data/   AppRepository (PackageManager + <queries>), ProfileRepository (DataStore),
 │          TvInputsRepository (TIF lecture seule), UsageRepository (option)
 ├─ domain/ ProfileConfig (favoris, thème, mode enfant), AppEntry
 ├─ ui/     theme/ (GyColors, GyType, GyShapes), components/, screens/ (Home, Profiles, Apps, Settings)
 └─ home/   HomeActivity (MAIN + LEANBACK_LAUNCHER ; CATEGORY_HOME ajouté seulement en V0.5)
```

- Aucune permission dangereuse en V0.1. Pas d'Internet en V0.1 (local-first).
- Pas de service persistant (le watchdog est déjà fragile, R-12).
- Interfaces `CalBridge` vides prévues pour la V2 (aucune implémentation).

## Outillage disponible sur le PC

JDK 21 ✅, SDK Android (platforms 36/37, build-tools 36) ✅, ADB 37 ✅, Python 3.14 ✅, Git ✅, Node ✅. **Gradle et Kotlin** seront fournis par le wrapper Gradle du projet (aucune installation globale nécessaire). Les plateformes android-36/37 déjà installées suffisent pour compileSdk 36 et targetSdk 36 : rien de plus à installer.
