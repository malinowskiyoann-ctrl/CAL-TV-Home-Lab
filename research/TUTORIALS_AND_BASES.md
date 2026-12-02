# Tutoriels et bases réutilisables : « ne pas reconstruire Rome »

Recherche du 2026-12-01. Les pages ont été lues à distance : rien n'a été cloné ni exécuté. Les fichiers d'instructions pour IA (PROMPT.md, CLAUDE.md…) n'ont pas été suivis. Les chiffres de popularité (étoiles, commits) viennent de résumés de pages et **ne sont pas vérifiés**. Complète `REPOSITORY_RESEARCH.md`.

Rappel de notre cible, observée sur la TV : MiTV-MSSP3 / machuca, Android TV 11, launcher Google `com.google.android.tvlauncher`, touche Accueil = `KEYCODE_HOME` standard, 1,8 Go de RAM, GLES 2.0.

## 1. Bases de launcher candidates

| Projet | Licence | Stack | Xiaomi | Réseau | Intérêt |
|---|---|---|---|---|---|
| **[product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher)** | MIT | **Kotlin + Compose for TV** | Écrit pour une TV **Xiaomi Android TV 11** (OLED 65"), liste debloat `xiaomi-tv.txt` | non précisé | ⭐ **Base n°1** : même stack que notre ADR-001, même OS, même marque, licence permissive. 30 commits, donc petit et relisible |
| [pengchujin/aerial-tv](https://github.com/pengchujin/aerial-tv) | MIT (+ police OFL) | Kotlin DSL, stack UI non précisée | Des dizaines de modèles Xiaomi, mais **pas MSSP3**. Le plus proche : MiTV-ASTR0 (Android 11), « OK avec réserves » | Bing, vidéos Apple, Open-Meteo, mise à jour in-app, **sans option documentée pour les couper** | Riche (style tvOS, économiseur d'écran), mais il utilise un service d'accessibilité pour garder HOME et dépend du réseau. Contraire au local-first. Bonne source d'idées |
| [mihirgupta0900/tv-home](https://github.com/mihirgupta0900/tv-home) | MIT | Android « simple » (Views) | Xiaomi « supporté », testé sur TCL seulement | aucun | Launcher minimal sans réseau + scripts disable/restore. Référence de simplicité |
| [Gathin23/cleanyourtv](https://github.com/Gathin23/cleanyourtv) (= ex tv-vibehack) | MIT | Java, launcher de 575 Ko | Nombreuses listes Xiaomi, PatchWall géré. **Pas de liste machuca trouvée** (page tronquée) | aucun dans le launcher | Référence pour la sauvegarde d'état et la restauration (`~/.cleanyourtv/`, restore.sh, check.py après une MAJ firmware) |
| [AfzalivE/BestTvLauncher](https://github.com/AfzalivE/BestTvLauncher) | **aucune licence** | Compose | — | — | Idées pour lire les recommandations, mais **code non réutilisable** faute de licence |
| [man15h/tellyscope](https://github.com/man15h/tellyscope) | GPL-3.0 | Appli **téléphone** Kotlin/Compose (ADB Wi-Fi via Kadb) | générique | listes GitHub, mises à jour | Hors sujet pour le launcher. Intéressant plus tard comme « console d'admin » depuis le téléphone (V2) |
| [Plume_Launcher](https://github.com/aradhyas8/Plume_Launcher) (déjà étudié) | GPL-3.0 | Kotlin | Xiaomi HyperOS | beaucoup | Spécification uniquement, pas de copie de code |

## 2. Tutoriels « Android TV + agent IA via Wi-Fi »

| Source | TV | Enseignement utile pour nous |
|---|---|---|
| [Bhupendra Yadav, juin 2026](https://bhupixb.github.io/blog/11-minimal-mitv-launcher/) | Mi TV 4I, Android 9 | `cmd package set-home-activity <pkg>/.MainActivity` puis `input keyevent HOME` a suffi **sans accessibilité**. Retour arrière en pointant de nouveau vers tvlauncher. C'est cohérent avec notre observation (HOME standard) |
| [Prince Jain, oct. 2026](https://princejain.me/blogs/debloat-android-tv-custom-launcher-claude-code/) | **Xiaomi OLED, Android TV 11** (le plus proche de nous) | ⚠️ **Désactiver le launcher Google casse « Ok Google »/le micro** sur Android 11. ⚠️ Écran noir si on désactive le launcher d'origine avant que le nouveau fonctionne. Les MAJ firmware réactivent les paquets. Notre règle « launcher Google jamais désactivé » évite ces deux problèmes |
| [Mustafa, nov. 2026](https://mustafa.net/2026/11/01/replace-google-tv-launcher-without-root/) | Mi TV AFMU1 (**Google TV**) | Télécommande en `KEYCODE_ALL_APPS`, d'où le service d'accessibilité. **Infirmé sur notre TV** (Android TV et non Google TV). À noter : `settings put secure enabled_accessibility_services` écrase les autres services |
| [Robert Gourley, oct. 2026](https://www.robertcreative.com/blog/debloat-smart-tv-claude-code) | Guide général | Ne jamais désactiver Play Services ou WebView. Vérifier HOME avec `resolve-activity`. Si ADB ne répond plus, réactiver depuis Paramètres > Applis |
| [it-connect.fr : CleanYourTV](https://www.it-connect.fr/cleanyourtv-nettoyer-box-android-tv/) | — | Présentation en français de cleanyourtv |
| Synthèse des guides | — | Désactiver un réseau Wi-Fi le supprime et coupe ADB. Sur Google TV, `setupwraith` peut détourner HOME (sans objet chez nous : Android TV) |

## 3. Serveurs MCP « ADB pour Android TV » (piloter la TV directement depuis Claude)

| Serveur | Licence | Outils | Garde-fous | Choix d'appareil (`-s`) | Verdict |
|---|---|---|---|---|---|
| [mosesmrima/adb-tv-mcp](https://github.com/mosesmrima/adb-tv-mcp) | MIT | Complet : shell, install, uninstall, reboot, captures, touches | **Aucun** | non documenté | ❌ Dangereux avec le téléphone branché en USB |
| [isseikz/mcp-adb](https://github.com/isseikz/mcp-adb) | MIT | Captures + touches seulement | Périmètre réduit | oui (`deviceId`) | 🟡 Utilise `sips` (macOS), donc probablement cassé sous Windows |
| [srmorete/adb-mcp](https://github.com/srmorete/adb-mcp) | MIT | shell, pm, am, logcat, inspect_ui | aucun | non documenté | ❌ Archivé en avril 2026 |
| MiddlePoint-Solutions/mcp-on-android-tv | ? | Serveur qui tourne **sur** la TV | ? | — | ❌ Ajoute un service permanent sur une TV low_ram |

**Conclusion MCP :** aucun n'apporte plus que nos scripts ADB ciblés (`-s <IP_TV>:5555`), et la plupart retirent des garde-fous. **On n'en installe pas.** Si on veut un jour piloter la TV en direct, il vaudra mieux un petit outil maison en lecture seule (capture, touches) que ces serveurs.

## 4. Recommandation

1. **Partir de `product-noob/android-tv-launcher` (MIT, Kotlin/Compose for TV, Xiaomi Android 11)** au lieu d'écrire de zéro. Il faudra d'abord :
   - auditer tout le code (permissions, réseau, services, accessibilité) avant tout build ;
   - vérifier qu'il tient notre budget sur GLES 2.0 / 1,8 Go (Gate G2) ;
   - ensuite seulement, appliquer le thème CAL, les profils et les tuiles Entrées/Paramètres.
2. Reprendre de **cleanyourtv** la *méthode* de journal d'état et de restauration (MIT), sans exécuter ses scripts.
3. Puiser des *idées* d'UX (dock, centre de contrôle, économiseur d'écran) dans **aerial-tv**, sans sa dépendance réseau.
4. **Pas de debloat** dans le périmètre : le launcher Google reste actif (panneau Entrées, micro).
5. **Pas de serveur MCP ADB.**

### À vérifier ensuite (lecture seule)

- Contenu exact de product-noob : `AndroidManifest.xml` (permissions, HOME, services), dépendances Gradle, appels réseau, minSdk, taille.
- Comment il garde HOME sur la Xiaomi de l'auteur (set-home-activity ou accessibilité).
