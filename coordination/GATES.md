# GATES — points de validation

| Gate | Condition de passage | Validé par |
|---|---|---|
| G0 | Toute commande qui **modifie** la TV (install, settings put, appops, set-home-activity) a une commande inverse dans ROLLBACK_PLAN | COORDINATOR + Yoann |
| G1 | Audit complet (dumpsys OK), touches de la télécommande cartographiées | TV-AUDITOR |
| G2 | Prototype : PSS ≤ 120 Mo, démarrage à froid ≤ 1,5 s, focus fluide, 6 applis lancées | QA-SECURITY |
| G3 | Profils persistants après redémarrage, contraste et tailles des profils enfants vérifiés | FAMILY + QA |
| G4 | HDMI/CEC, son, réglages toujours accessibles et inchangés | INTEGRATION + QA |
| G5 | Aller-retour HOME (TV Home Lab ↔ tvlauncher) réussi 2 fois, dont 1 après redémarrage | QA + **Yoann** — ✅ **validée le 2026-12-02** (méthode : service d'accessibilité) |
| G6 | Checklist des 13 points du plan directeur à 13/13, ADB réseau désactivé | **Yoann** |

Opérations **toujours** soumises à l'accord explicite de Yoann : installer ou désinstaller un APK, changer le HOME, accorder une permission/appop, modifier un `settings`, redémarrer la TV.
Opérations **interdites** : root, flash, `pm disable` / `pm uninstall --user 0` sur des paquets système, `pm clear`, extraction de comptes ou de jetons.
