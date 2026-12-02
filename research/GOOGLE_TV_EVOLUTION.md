# Évolution des menus Google TV / Android TV : ce qui est documenté (recherche du 2026-12-01)

| Constat | Source | Statut |
|---|---|---|
| Google TV (pas l'Android TV classique) a testé puis généralisé fin 2025 un accueil remanié. L'onglet « Pour vous » devient « Accueil », l'onglet **« Bibliothèque » est retiré** de la barre du haut et passe dans le menu du profil. Il reste une barre en pilule : Accueil, Live, Applis | [9to5Google](https://9to5google.com/2025/09/19/google-tv-homescreen-redesign-test-gallery/), [AFTVnews](https://www.aftvnews.com/google-tv-redesign-reorganizes-the-home-navigation-menu/), [Android Police](https://www.androidpolice.com/google-tv-homescreen-redesign-is-official/) | DOC (presse) |
| Un mode « Applis uniquement » existe sur Google TV (il retire les recommandations) | [Digital Trends](https://www.digitaltrends.com/home-theater/google-tv-apps-only/) | DOC |
| **Aucune annonce trouvée** d'une suppression de menus sur l'Android TV classique (le launcher `com.google.android.tvlauncher` de ta TV) | recherche web du 2026-12-01 | Non confirmé |
| Ta TV (Android TV 11, launcher Google classique) a les onglets **Rechercher · Accueil · Boutique · Applis**, plus Entrées, Paramètres et compte à droite | captures `design/references/android-tv-stock/` | OBS |

**Conséquence pour TV Home Lab :** on reprend la logique de Google (une barre de navigation courte en pilules) avec **Accueil · Applis · Entrées · Paramètres**. Notre accueil ne dépend pas de l'évolution du launcher Google : il reste installé à côté, et la touche Source garde son panneau Entrées.
