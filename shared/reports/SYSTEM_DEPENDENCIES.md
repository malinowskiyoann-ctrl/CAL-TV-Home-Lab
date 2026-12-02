# SYSTEM_DEPENDENCIES — cartographie des composants

> **Historique (phase 0 à V0.2).** L'état actuel du projet est dans [`ETAT_ACTUEL.md`](../../ETAT_ACTUEL.md) et `coordination/DECISIONS.md`.


Basé sur l'audit du 2026-12-01. Les flèches pleines sont des liens **observés** (présence du paquet, rôle HOME, fonctions déclarées). Les liens marqués *(HYP)* restent à vérifier, en partie parce que `dumpsys` était bloqué.

```
                         ┌──────────────────────────────────────┐
  Télécommande Xiaomi RC │ InputReader / InputDispatcher (AOSP) │
  (BT) + récepteur IR ──►│  PhoneWindowManager : HOME, BACK…    │
                         └───────┬──────────────┬───────────────┘
                                 │              │ touches dédiées (Netflix, Prime,
                     HOME intent │              │ PatchWall, Entrées…) *(HYP)*
                                 ▼              ▼
          ┌─────────────────────────────┐   com.mediatek.hotkey.dispatcher
          │ Activité HOME préférée       │   com.mstar.netflixobserver
          │ = com.google.android.        │        │ lance directement les applis
          │   tvlauncher/.MainActivity   │        ▼
          └───┬─────────┬──────────┬────┘   Netflix / Prime / PatchWall / LiveTV
              │         │          │
   lit        │         │ lit      │ ouvre
              ▼         ▼          ▼
   TvProvider     tvrecommendations  Paramètres (com.android.tv.settings)
 (com.android.    (chaînes « Play      ├─ Entrées → com.mediatek.wwtv.tvcenter (LiveTV)
  providers.tv)    Next »)             │            └─ com.mediatek.tvinput (TIF / HDMI)
   ▲  Watch Next                       │                 └─ HAL CEC (hdmi.cec)
   │  écrit par Netflix, YouTube…      └─ Contrôle parental (TV en direct seulement) *(HYP)*
   │
   └─ applis de streaming

Services indépendants du launcher (continuent sans lui) :
  Google Cast (8008/8009) · Android TV Remote v2 (6466/6467) · Play Store · mises à jour Xiaomi
  · économiseur com.mitv.dream / Backdrop · ADB
```

## Ce qui dépend du launcher d'origine

| Fonction | Fournie par | Impact si le HOME change | Statut |
|---|---|---|---|
| Écran d'accueil, rangées « Play Next » | `com.google.android.tvlauncher` | Perdues, sauf si le nouveau launcher les recrée | [OBS] rôle HOME |
| Bouton Entrées / Notifications en haut | tvlauncher (icône d'entrée visible sur la capture) | À recréer via un intent vers les sources | [OBS] capture |
| Recherche / Assistant | `com.google.android.katniss` | Fonctionne en dehors du launcher (touche micro) | [HYP] |
| Repli si le launcher plante | `com.android.tv.settings/.system.FallbackHome` | Garde-fou natif | [OBS] |

## Ce qui ne dépend PAS du launcher (à préserver tel quel)

- Applis de streaming, comptes et DRM
- Entrées HDMI, LiveTV (`com.mediatek.wwtv.tvcenter`) et CEC
- Paramètres Android TV, son et image (MediaTek/Xiaomi)
- Cast, télécommande réseau, Play Store, mises à jour
- Touches dédiées de la télécommande *(HYP : routées par HotKeyDispatcher, indépendamment du launcher)*

## Points à vérifier

1. **Bouton HOME** : sur ce modèle, est-il intercepté par HotKeyDispatcher ou PatchWall, ou envoyé normalement à l'activité HOME préférée ? (`getevent` + `logcat -b events` pendant un appui)
2. **Écran « Entrées »** : quelle activité est lancée (probablement `com.mediatek.wwtv.tvcenter`) ? Comment l'ouvrir depuis notre launcher ?
3. **Watch Next** : une appli tierce peut lire le TvProvider avec `READ_TV_LISTINGS`, mais seulement les lignes `searchable=1` [DOC AOSP, voir `research/REPOSITORY_RESEARCH.md`]. Il reste à mesurer ce que les applis y publient vraiment.
4. **Code de la touche HOME** : ✅ **résolu [OBS]**. Sur cette TV, la touche Accueil envoie `KEYCODE_HOME` standard, qui aboutit à l'intent HOME (voir `REMOTE_KEYMAP.md`). Pas besoin de service d'accessibilité.
6. **Touches dédiées** [OBS] : elles sont gérées par `com.xiaomi.android.tvsetup.partnercustomizer` (ACTION_GLOBAL_BUTTON) et non par HotKeyDispatcher. Elles sont indépendantes du launcher.
7. **Panneau Entrées** [OBS] : `VIEW_INPUTS` mène à `com.google.android.tvlauncher/.inputs.InputsPanelActivity`. **Le launcher Google ne doit jamais être désactivé**, même après la V0.5.
5. L'appli de test usine `com.duokan.factorytest`, signalée ailleurs comme pouvant récupérer HOME, est **absente** de cette TV [OBS].
