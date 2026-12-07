# ROLLBACK_PLAN — retour à l'état d'origine

État de référence : `audit/baseline/2026-12-01/`. **Aucune modification n'a été faite à ce jour.** Tant que le launcher TV Home Lab reste une simple appli (V0.1 à V0.4), le retour arrière se limite à la désinstaller.

## Invariants à ne jamais casser

- Ne jamais utiliser `pm disable`, `pm uninstall --user 0` ou `pm hide` sur `com.google.android.tvlauncher`, `com.android.tv.settings`, `com.mitv.tvhome.atv`, `com.mediatek.*` ou `mitv.service`.
- Ne jamais toucher aux données des applis de streaming (`pm clear` interdit).
- `FallbackHome` de `com.android.tv.settings` reste le filet de sécurité natif.
- Le launcher Google doit rester **installé et activé** même s'il n'est plus HOME : il fournit le panneau Entrées appelé par la touche Source (voir REMOTE_KEYMAP).
- Toujours cibler la TV avec `-s <IP_TV>:5555`.

## Niveaux de retour

| Niveau | Situation | Commande inverse | Vérification |
|---|---|---|---|
| R0 | Appli TV Home Lab installée (V0.1–V0.4) | `adb -s <IP_TV>:5555 uninstall fr.geekyoann.tv` *(nom de paquet provisoire)* | `pm list packages \| grep geekyoann` ne renvoie rien |
| R1 | TV Home Lab sur la touche Accueil (V0.5 : rôle HOME + service d'accessibilité HomeGuard) | `adb -s <IP_TV>:5555 shell settings delete secure enabled_accessibility_services` ; `… shell settings put secure accessibility_enabled 0` ; `… shell cmd package set-home-activity com.google.android.tvlauncher/.MainActivity` | Accueil depuis Netflix → `com.google.android.tvlauncher/.MainActivity` ; `dumpsys role` : holder = tvlauncher. **Testé 2 fois, dont 1 après redémarrage (2026-12-02)** |
| R1-bis | Pas d'ADB disponible | Paramètres > Préférences de l'appareil > Accessibilité > « TV Home Lab · bouton Accueil » : désactiver (ou désinstaller TV Home Lab depuis Paramètres > Applis) | Appuyer sur Accueil ouvre le launcher Google |
| R2 | Le launcher plante au démarrage (boucle) | `adb uninstall` du paquet : Android revient automatiquement à tvlauncher ou FallbackHome | Redémarrage complet |
| R3 | Débogage réseau à couper après l'installation | Paramètres > Préférences de l'appareil > Options pour les développeurs > Débogage USB/réseau : désactivé | `Test-NetConnection <IP_TV> -Port 5555` doit échouer |

> R1 [DOC/HYP] : `cmd package set-home-activity` existe depuis Android 7. Son comportement exact sur ce firmware est à **tester sur un aller-retour** avant la V0.5 (Gate G5).

## Procédure de test du rollback (avant toute mise en service familiale)

1. Installer l'APK, puis le désinstaller : vérifier qu'il ne reste aucune trace.
2. Définir le HOME sur TV Home Lab, appuyer sur HOME, revenir à tvlauncher avec R1 et appuyer de nouveau sur HOME.
3. Refaire le même aller-retour après un redémarrage de la TV.
4. Comparer `pm list packages -d` et `resolve-activity HOME` à la baseline.

## Journal des modifications

| Date | Action | Commande inverse | Vérifiée |
|---|---|---|---|
| 2026-12-01 | Autorisation ADB de ce PC (acceptée sur la TV par l'utilisateur) | Paramètres > Options développeurs > Révoquer les autorisations de débogage | — |
| 2026-12-01 | Capture d'écran temporaire `/sdcard/gy_cap.png` | supprimée aussitôt (`rm`) | oui |
| 2026-12-01 | Redémarrage de la TV (fait par Yoann) | — | dumpsys rétabli |
| 2026-12-01 | Installation de `fr.geekyoann.tv` 0.1.0 puis mise à jour 0.1.1 (accord de Yoann). Aucune permission, HOME inchangé (`com.google.android.tvlauncher`) | `adb -s <IP_TV>:5555 uninstall fr.geekyoann.tv` (R0) | HOME vérifié inchangé après installation |
| 2026-12-01 | Mises à jour `fr.geekyoann.tv` 0.2.0 puis 0.2.1 (fond CAL de Yoann), toujours sans permission ni HOME | R0 (désinstallation) | HOME vérifié = launcher Google |
| 2026-12-01 23:00 | `adb reboot` de la TV (accord de Yoann) pour le banc de mesure | — | Démarrée en ~15 s, HOME inchangé |
| 2026-12-01 23h10–23h40 | Mises à jour `fr.geekyoann.tv` 0.3.0 → 0.3.2 (ajout des permissions INTERNET et ACCESS_NETWORK_STATE pour les widgets). Aucun réglage système modifié, HOME inchangé | R0 | — |
| 2026-12-01 23h41 | `appops set fr.geekyoann.tv GET_USAGE_STATS allow` (accord de Yoann) : widget « Récemment utilisées ». État avant : `default` | `adb -s <IP_TV>:5555 shell appops set fr.geekyoann.tv GET_USAGE_STATS default` (ou désinstaller l'appli) | `appops get` = allow |
| 2026-12-01 23h44 | Mise à jour 0.3.3, puis permission `READ_TV_LISTINGS` accordée **par Yoann** dans la fenêtre Android (lecture seule du Watch Next) | `adb -s <IP_TV>:5555 shell pm revoke fr.geekyoann.tv android.permission.READ_TV_LISTINGS`, ou Paramètres > Applis > TV Home Lab > Autorisations | `dumpsys package` : accordée |
| 2026-12-01 23h50 | Mise à jour 0.4.0 (widget Réglages rapides, service d'économiseur `CalDream` **déclaré mais non activé**) ; test de veille/réveil par `input keyevent 223/224` | R0 | TV réveillée, HOME inchangé |
| 2026-12-02 00h01 | Mise à jour 0.4.1 : M6+ ajouté aux favoris, carrousel de fonds (CAL / Geek / Photos, 1-2-5-24 h). Fond réglé sur « Geek » depuis l'appli (préférence interne, pas un réglage système). Permission photos déclarée mais **non accordée** | R0 ; fond : choisir « CAL » dans la carte Fond d'écran | — |
| 2026-12-02 01h50 | 0.5.0 (filtre CATEGORY_HOME) + `set-home-activity fr.geekyoann.tv/.MainActivity` → rôle HOME attribué **mais sans effet** (priorité 2 du launcher Google) | R1 | `dumpsys role` |
| 2026-12-02 01h53 | Tentative `pm disable-user` du composant `tvlauncher/.MainActivity` (accord de Yoann) → **refusée par Android** (SecurityException), rien modifié | — | composant toujours actif |
| 2026-12-02 01h56 | 0.5.1 + service d'accessibilité `HomeGuardService` activé (`enabled_accessibility_services` était `null`, `accessibility_enabled` était `0`) — accord de Yoann | R1 | Accueil → TV Home Lab ; 2 allers-retours OK dont 1 après `adb reboot` |
| 2026-12-02 02h05 | Mises à jour 0.5.2 → 0.5.3 : la source « Geek » lit aussi la racine de `Pictures` (29 fonds animés déposés par Yoann) ; voile renforcé cuit dans les fonds photo. Permission `READ_EXTERNAL_STORAGE` accordée **par Yoann** sur la TV | R0 ; `pm revoke fr.geekyoann.tv android.permission.READ_EXTERNAL_STORAGE` | 34 images détectées |
| 2026-12-02 02h11 | Économiseur d'écran : `settings put secure screensaver_components fr.geekyoann.tv/.CalDream` (demande de Yoann). Valeur avant : `com.google.android.backdrop/.Backdrop` ; délai inchangé (5 min) ; puis 0.5.4 (texte centré) | `adb -s <IP_TV>:5555 shell settings put secure screensaver_components com.google.android.backdrop/.Backdrop`, ou Paramètres > Préférences de l'appareil > Économiseur d'écran | Économiseur lancé, sortie → TV Home Lab |
| 2026-12-02 02h15 | 0.5.5 (économiseur branché sur le carrousel) puis 0.5.6 (renommage « TV Home Lab », même paquet `fr.geekyoann.tv`) | R0 | Accueil → TV Home Lab |
| 2026-12-02 02h22–02h31 | 0.5.7 (démarrage accéléré) puis 0.6.0 (sélection des fonds, 20 min, titres Orbitron). `cmd package compile -m speed-profile -f fr.geekyoann.tv` (précompilation de **notre** appli, ce qu'Android fait seul à l'usage) | R0 ; la précompilation disparaît à la réinstallation | Accueil → TV Home Lab |
| 2026-12-02 02h46 | **Incident** : le service du bouton Accueil a été désactivé par Android lui-même, à cause des `am force-stop` utilisés pour mesurer le démarrage (Android 11 désactive les services d'accessibilité d'une appli arrêtée de force). Rétabli (`enabled_accessibility_services` + `accessibility_enabled 1`). Désormais : avertissement dans l'accueil, et `measure_perf.sh` remet le réglage après ses mesures | — | Accueil → TV Home Lab |
| 2026-12-02 02h48 | 0.6.2/0.6.3 déployées par `tools/deployment/deploy.ps1` | R0 | script : vérifications OK |

### 2026-12-02 — V0.7.0 installée (mise à jour de l'appli, accord de Yoann)
- Changement : tuiles d'applis CAL (icône + nom, plus petites), titre « Accueil famille » et « /// » retirés, panneau de l'heure élargi. PSS mesuré 103 Mo [OBS].
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.6.3-release.apk`

### 2026-12-02 — V0.7.2 installée (mise à jour de l'appli, accord de Yoann)
- Changement : retour aux bannières, en bandeaux larges et bas (138×60 dp favoris, 124×54 dp autres), sans nom sous le logo ; liseré à la couleur de la marque. PSS 86 Mo [OBS].
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.7.0-release.apk` (ou 0.6.3)

### 2026-12-02 — V0.7.4 installée (mise à jour de l'appli, accord de Yoann)
- Changement : plaque du nom de l'appli focalisée retirée, rangées remontées ; logos identiques à la 0.7.2 (essai « logo entier » de la 0.7.3 abandonné).
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.7.2-release.apk`

### 2026-12-02 — V0.7.5 installée (mise à jour de l'appli, accord de Yoann)
- Changement : cartes « En ce moment » réduites (~20 %), plus d'espace entre l'en-tête et « Vos applications ».
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.7.4-release.apk`

### 2026-12-02 — V0.7.6 installée (mise à jour de l'appli, accord de Yoann)
- Changement : espace sous l'en-tête porté à 56 dp.
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.7.5-release.apk`

### 2026-12-02 — V0.7.7 installée (mise à jour de l'appli, accord de Yoann)
- Changement : espace sous l'en-tête triplé (168 dp).
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.7.6-release.apk`

### 2026-12-02 11:50 — INCIDENT : touches envoyées par erreur dans le menu Image de la TV
- Contexte : captures pour le post. Une séquence de touches ADB (bas, bas, droite ×4, OK, haut, haut, OK) visait le sélecteur de fonds. Le focus était sur « Réglages rapides › Image » : le panneau Image Xiaomi s'est ouvert et a reçu ces touches.
- Différences constatées par rapport à l'audit du 2026-12-01 (`audit/baseline/2026-12-01-postreboot/settings_global.txt`) [OBS] :
  - picture_mode 7 → 0 ; picture_color_temperature (et _usermode) 3 → 2 ; gains rouge/vert/bleu 1064/1000/1016 → 972/986/1064.
  - [HYP] Il est possible que tout ou partie de ces changements date d'avant (réglage manuel de Yoann entre le 1er et le 2 décembre) : il n'y a pas de relevé intermédiaire.
- Panneau observé juste après : Mode image « Personnaliser », rétroéclairage 100, Température « Froid ».
- Inverse : via le menu Image de la TV (Mode image et Température de la couleur à leurs valeurs habituelles), à valider avec Yoann. Aucune commande `settings put` lancée.
- Fond d'écran : sélection temporairement changée pour les captures, puis rétablie (Geek, 20 min, 1 image) [OBS].

### 2026-12-02 12:02 — Réglage image « optimal » (demande de Yoann)
- Fait via le menu Image de la TV (navigation vérifiée par capture à chaque étape) : Mode image → **Film**.
- La TV applique d'elle-même les valeurs d'usine du mode Film : température **Chaud**, rétroéclairage **51** [OBS].
- Avant [OBS] : picture_mode=0 (Personnaliser), température 2 (Froid), rétroéclairage 100. Audit du 2026-12-01 : picture_mode=7, température 3.
- Après [OBS] : picture_mode=9 (Film), picture_color_temperature=1 (Chaud), picture_backlight=51. Les autres valeurs du mode Personnaliser restent mémorisées par la TV.
- Inverse : menu Image › Mode image › Personnaliser (retrouve rétroéclairage 100 / Froid), ou le mode d'origine du 1er décembre s'il est identifié.
- Retour à l'accueil TV Home Lab vérifié.

### 2026-12-06 — V0.8.0 installée (accord de Yoann)
- Changement : logo C + L de connexions ; thèmes de saison Noël R3 / Halloween R3 (candidats de Yoann) choisis à l'exécution (Auto selon la date, ou carte « Thème ») ; vignette privée de compte à rebours (source src/personal, hors dépôt public).
- Vérifié [OBS] : versionName=0.8.0, service Accueil actif, économiseur CAL, touche Accueil OK ; réglages conservés (fond Geek, 20 min). Thème testé en CAL puis remis sur Auto (Noël).
- Fluidité [OBS], navigation dans les tuiles, même état de TV : Noël 22,4 % / 16,0 % d'images saccadées, CAL 29,4 % / 19,3 % ; pas de surcoût mesurable des décorations (variation de la TV). Neige des 9 premières secondes non mesurée.
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.7.7-release.apk`
- À reprendre (Yoann) : remplissage gris des personnages (renne, bonhomme de neige) qui masque le fond ; titre « Vos applications » et vignette coupés en défilant vers le bas. Pas de push GitHub avant ces réglages.

### 2026-12-06 — V0.8.1 installée (accord de Yoann)
- Changement : fond d'ambiance fixe pendant un thème de saison (assets/season/noel.jpg, halloween.jpg ; accueil et économiseur), fonds personnels conservés pour le thème CAL ; bande du décor intégrée au défilement ; défilement par paliers (aucune rangée ni titre coupé).
- Vérifié [OBS] : versionName=0.8.1, service Accueil, économiseur, touche Accueil OK ; séquence descente / remontée capturée sur la TV, rien de coupé.
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.8.0-release.apk` (ou 0.7.7 pour revenir avant les thèmes).

### 2026-12-06 — V0.8.2 installée (accord de Yoann)
- Changement : économiseur habillé selon le thème (coins, scène de Noël en haut avec neige au démarrage ; manoir d'Halloween en bas), horloge décalée pour laisser la place au décor ; thème CAL inchangé.
- Vérifié [OBS] : versionName=0.8.2, service Accueil, économiseur, touche Accueil OK ; économiseur lancé sur la TV (DreamActivity de fr.geekyoann.tv), décor de Noël affiché.
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.8.1-release.apk`

### 2026-12-06 — V0.8.4 « Apparence Lab » + recherche : INSTALLÉE (accord de Yoann, « tu peux faire un envoi et un test ») — remplace la 0.8.3, jamais installée
- Changement : les cartes « Fond d'écran » et « Thème » et la fenêtre « Sélection » sont remplacées par une seule carte **Apparence Lab** et une seule fenêtre (rubriques à gauche : Thème, Fond d'écran, Sélection, Lisibilité, Couleur, Économiseur).
- Nouveaux réglages (préférences `look_*`, valeurs par défaut = comportement de la 0.8.2) : fond pendant les fêtes (ambiance / garder mon fond), assombrissement Léger / Normal / Fort, accent cyan CAL ou couleur du fond, décor de saison sur l'économiseur oui / non.
- Recherche (étape 1 de la proposition de CAL G) : loupe dans l'en-tête, barre « ouverture laser » 210 ms, clavier de la TV ; la requête est confiée à la recherche Google TV (« Partout ») ou à une appli installée (Netflix, Disney+, YouTube, Crunchyroll, Molotov, M6+). Aucun appel réseau du launcher. Historique local `search_recent` (6 au plus).
- Testé [OBS] sur l'émulateur cal_tv_30 uniquement ; pas encore sur la TV. Sur l'émulateur, Google TV accepte la requête (écran de configuration faute de compte) et YouTube la reçoit par l'adresse youtube.com.
- Aussi dans la 0.8.4 : cartes « Animés » et « Continuer » à sélection élément par élément ; allègement automatique (permission normale `KILL_BACKGROUND_PROCESSES`, ferme seulement des processus en arrière-plan, jamais une appli d'accueil ; rien n'est désactivé ni effacé, donc pas d'inverse propre) ; fuite mémoire de l'économiseur atténuée (vues et image libérées à la fin de chaque séance).
- Vérifié [OBS] sur la TV : versionName=0.8.4, service Accueil actif, rôle HOME = fr.geekyoann.tv, accueil affiché. Défaut vu : case de l'heure trop étroite (chiffres au bord, flocon sur la date) → corrigé en 0.8.5.
- À vérifier sur la TV [HYP] : quelles applis tierces acceptent la recherche directe (sinon elles s'ouvrent simplement, avec un message).
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.8.2-release.apk` (les clés `look_*` et `search_recent` restent dans les préférences et sont ignorées par la 0.8.2).

### 2026-12-06 — V0.8.5 : case de l'heure refaite (accord de Yoann : « il faudra bien refaire la case »)
- Changement d'affichage seul : heure 24 → 20 sp, case 132 → 124 dp, date en petites capitales « DIM · 6 DÉC » (jour en couleur d'accent), flocon / citrouille épinglés sur le coin bas gauche du cadre.
- APK : `builds/tvhomelab-0.8.5-release.apk` (sha256 0d7d6dcd22f3110be5a01714703b3d04fc9cddf61c0672cb5a83ec44846cfd70).
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.8.4-release.apk`
- Vérifié [OBS] sur la TV : versionName=0.8.5, service Accueil actif, case de l'heure lisible (capture).

### 2026-12-06 — V0.8.6 : corrections issues des tests sur la TV (accord de Yoann : « on lance tout »)
- Recherche : Crunchyroll et M6+ déclarent la recherche sans catégorie DEFAULT ; l'intention implicite échouait sans rien faire (et l'appui sur un animé ne lançait rien). On vise désormais leur activité directement ; résolution vérifiée avec MATCH_DEFAULT_ONLY.
- Carte Animés : 8 épisodes au plus (il fallait ~20 appuis sur ▶ pour atteindre la carte suivante).
- APK : `builds/tvhomelab-0.8.6-release.apk` (sha256 4d5d34aa92a9abacdac771c5c7e5e8ba4617656ffcc9674e5eb1ced06500417c).
- Inverse : `adb -s <IP_TV>:5555 install -r -d builds/tvhomelab-0.8.5-release.apk`
