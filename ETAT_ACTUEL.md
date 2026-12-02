# TV Home Lab — état actuel (2026-12-02, V0.7.7)

**En une phrase :** un accueil Android TV familial au style CAL, installé sur la Xiaomi MiTV-MSSP3 du salon, qui remplace l'accueil Google sur la touche Accueil, avec retour arrière en une commande.

## Ce qui tourne sur la TV

| Élément | État |
|---|---|
| Appli | `fr.geekyoann.tv` (nom affiché « TV Home Lab »), version 0.7.7 (bandeaux logos, widgets compacts) |
| Touche Accueil | Ouvre TV Home Lab (rôle d'accueil + service d'accessibilité « TV Home Lab · bouton Accueil ») |
| Économiseur d'écran | « TV Home Lab · CAL » : heure Orbitron, suit le carrousel de fonds |
| Fonds | Carrousel « Geek » (5 fonds intégrés + images de `Pictures` sur la TV), rythme 20 min à 24 h, écran « Sélection… » |
| Widgets | Météo (ville configurable), animés de la semaine (Crunchyroll via AniList), continuer le visionnage, entrées HDMI, fond d'écran, réglages rapides, applis récentes |
| Autorisations accordées | Données d'utilisation (appops), programmes TV (READ_TV_LISTINGS, par Yoann), images (READ_EXTERNAL_STORAGE, par Yoann) |
| Launcher Google | Toujours installé et actif (panneau Entrées de la touche Source, micro) |
| ADB réseau | **Ouvert** (port 5555) : à couper en fin de travaux |

## Où trouver quoi

| Besoin | Fichier |
|---|---|
| Déployer une nouvelle version | `tools/deployment/deploy.ps1` |
| Revenir à l'accueil Google | `tools/rollback/restore-google.ps1 -Apply` (aperçu sans `-Apply`) |
| Redonner l'accueil à TV Home Lab | `tools/deployment/enable-homelab.ps1 -Apply` |
| Historique de chaque changement sur la TV | `shared/reports/ROLLBACK_PLAN.md` (journal) |
| Décisions | `coordination/DECISIONS.md` |
| Idées et suite | `coordination/BACKLOG.md` |
| Mesures de performance | `shared/reports/PERF_V0.1.md`, `tools/adb/bench_alternate.sh` |
| Matériel et logiciel de la TV | `shared/reports/SYSTEM_INVENTORY.md`, `DEVICE_PROFILE.json`, `REMOTE_KEYMAP.md` |

## Points d'attention

- « Forcer l'arrêt » de TV Home Lab (Paramètres > Applis) désactive le service du bouton Accueil : l'accueil affiche alors un avertissement ambre.
- Les documents de la phase 0 (SYSTEM_DEPENDENCIES, COMPATIBILITY_MATRIX, ARCHITECTURE_DECISION) décrivent l'état **avant** la V0.3 (profils, etc.). Ils servent d'historique. La vérité actuelle est dans cette page et dans `DECISIONS.md`.
