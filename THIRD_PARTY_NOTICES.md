# Composants tiers

TV Home Lab est sous licence MIT (voir [LICENSE](LICENSE)). Il inclut ou utilise les composants suivants, chacun sous sa propre licence.

## Inclus dans ce dépôt

| Composant | Où | Licence | Avis |
|---|---|---|---|
| Base de code [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher) | `android/` (forké puis allégé) | MIT, © 2026 Prince Jain | [`android/LICENSE-product-noob`](android/LICENSE-product-noob) |
| Police [Inter](https://github.com/rsms/inter) | `android/app/fonts/inter.ttf` | SIL Open Font License 1.1, © 2016 The Inter Project Authors | [`android/third_party/Inter-OFL.txt`](android/third_party/Inter-OFL.txt) |
| Police [Orbitron](https://github.com/theleagueof/orbitron) | `android/app/src/main/res/font/`, `android/app/src/main/assets/fonts/` | SIL Open Font License 1.1, © 2018 The Orbitron Project Authors, nom réservé « Orbitron » | [`android/third_party/Orbitron-OFL.txt`](android/third_party/Orbitron-OFL.txt) |
| Icônes [Tabler Icons](https://tabler.io/icons) | `android/app/src/main/res/drawable/tb_*.xml` (converties en vecteurs Android) | MIT, © 2020-2026 Paweł Kuna | [`android/third_party/Tabler-LICENSE.txt`](android/third_party/Tabler-LICENSE.txt) |
| Gradle Wrapper | `android/gradle/wrapper/`, `android/gradlew*` | Apache License 2.0 | [gradle.org](https://gradle.org) |

Les polices sont redistribuées sans modification de leur nom ; la licence OFL interdit de vendre les polices seules, pas de les embarquer dans une application.

## Bibliothèques récupérées à la compilation

| Bibliothèque | Licence |
|---|---|
| AndroidX Core KTX, Activity Compose | Apache License 2.0 |
| Jetpack Compose (Foundation, UI) | Apache License 2.0 |
| Compose for TV (`androidx.tv:tv-material`) | Apache License 2.0 |
| Kotlin et Android Gradle Plugin | Apache License 2.0 |

## Services utilisés par l'appli

| Service | Usage | Conditions |
|---|---|---|
| [Open-Meteo](https://open-meteo.com) | Météo du jour, sans clé | Données sous CC BY 4.0, usage non commercial gratuit : « Weather data by Open-Meteo.com » |
| [AniList](https://anilist.co) (API GraphQL publique) | Animés de la semaine, filtrés sur Crunchyroll | [Conditions de l'API AniList](https://docs.anilist.co/guide/terms-of-use) |

## Marques

Netflix, Disney+, Prime Video, Apple TV, Crunchyroll, YouTube, M6+, Android TV, Google et Xiaomi sont des marques de leurs propriétaires respectifs. Les logos des applis visibles sur les captures sont fournis par les applis installées sur la TV ; ils ne sont pas inclus dans ce dépôt. Ce projet n'est affilié à aucune de ces sociétés.
