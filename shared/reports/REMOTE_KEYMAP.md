# REMOTE_KEYMAP — télécommande « Xiaomi RC » (Bluetooth, /dev/input/event3)

Capture du 2026-12-01 après redémarrage : `getevent -lt` + logcat filtré (lignes touches/activités uniquement). Toutes les lignes sont **[OBS]**.

| Touche physique | HID usage | Code noyau | Keycode Android | Traité par | Résultat |
|---|---|---|---|---|---|
| Accueil | 0x0C0223 | KEY_HOMEPAGE | **KEYCODE_HOME** | PhoneWindowManager (standard) | Intent `MAIN/HOME` → HOME par défaut (`com.google.android.tvlauncher/.MainActivity`) |
| Retour | 0x0C0224 | KEY_BACK | KEYCODE_BACK | appli au premier plan | — |
| Netflix | 0x0C008E | KEY_VIDEOPHONE | 193 (BUTTON_6) | `GlobalKey` dans `com.xiaomi.android.tvsetup.partnercustomizer` (ACTION_GLOBAL_BUTTON) | Diffusion Netflix puis `com.netflix.ninja/.MainActivity` (affichée en 824 ms) |
| Prime Video | 0x0C00B0 | KEY_PLAY | 194 (BUTTON_7) | idem | `AMAZON_BUTTON` → `IgnitionActivity` (affichée en 1,05 s) |
| Entrées / Source | 0x0C00B2 | KEY_RECORD | **178 KEYCODE_TV_INPUT** | idem | `com.android.tv.action.VIEW_INPUTS` → **`com.google.android.tvlauncher/.inputs.InputsPanelActivity`** |
| Paramètres | 0x0C018F | KEY_TASKMANAGER | 176 KEYCODE_SETTINGS | idem, puis `com.android.tv.settings` | `android.settings.SETTINGS` → `MainSettings` |
| Micro | 0x0C00CF | KEY_VOICECOMMAND | (assistant) | `com.google.android.katniss` | Assistant Google |

Aucune touche PatchWall n'a été observée : la séquence de Yoann ne contient pas de touche supplémentaire entre Prime et Entrées.

## Conséquences pour le launcher

1. **HOME est standard** : l'intent HOME est résolu vers l'activité HOME préférée. `cmd package set-home-activity` devrait suffire en V0.5, **sans service d'accessibilité**. L'hypothèse `KEYCODE_ALL_APPS` (rapportée sur un autre modèle) est **infirmée ici**.
2. Les touches Netflix, Prime, Paramètres et Entrées sont gérées **hors du launcher**, par Xiaomi PartnerCustomizer. Elles continueront de fonctionner avec TV Home Lab.
3. **Le panneau « Entrées » appartient au launcher Google** (`InputsPanelActivity`). Le launcher Google doit donc rester **installé et activé**. TV Home Lab pourra ouvrir ce même panneau via l'intent `com.android.tv.action.VIEW_INPUTS` (à tester depuis une appli tierce).
