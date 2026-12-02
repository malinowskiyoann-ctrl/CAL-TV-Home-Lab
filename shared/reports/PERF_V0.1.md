# PERF_V0.1 — Gate G2 (performances sur la TV réelle)

- Date : 2026-12-01, sur MiTV-MSSP3 (<IP_TV>)
- Méthode : `tools/adb/measure_perf.sh`. Trois démarrages à froid (`am start -W` après `force-stop`), puis 25 déplacements de focus (D-pad) à 0,4 s d'intervalle. Mesures avec `dumpsys gfxinfo` et `dumpsys meminfo`. Toutes les valeurs sont **[OBS]**.
- Référence : le launcher Google (`com.google.android.tvlauncher`), mesuré avec la même séquence.

## Résultats

| Mesure | Launcher Google | V0.1.0 (fork brut) | **V0.1.1 (optimisée)** | Seuil G2 |
|---|---|---|---|---|
| Images en retard (janky) | 24,0 % | 98,9 % ❌ | **13,8 %** ✅ | ≤ référence |
| Temps d'image médian | 7 ms | 57 ms | **9 ms** | ≤ 16 ms |
| 90e centile | 36 ms | 97 ms | **18 ms** | — |
| 99e centile | — | 113 ms | 48 ms | — |
| « Slow issue draw commands » | 35 | 296 | **0** | — |
| Mémoire PSS au premier plan | 233 Mo | 186 Mo | **73 Mo** ✅ | ≤ 120 Mo |
| Dont mémoire graphique (GL) | 106 Mo | 145 Mo | 32 Mo | — |
| PSS en arrière-plan | — | — | 34 Mo (images libérées) | — |
| Démarrage à froid (1er / suivants) | — | 2,4 s / 0,6–0,8 s | 0,87 s / 0,57–0,62 s ✅ | ≤ 1,5 s |
| Lancement des 6 applis depuis l'UI | — | — | **6/6** ✅ | 6/6 |

**Gate G2 : ✅ VALIDÉE avec la V0.1.1.**

## Cause du problème de la V0.1.0 et correctifs (V0.1.1)

Le Mali-470 (GLES 2.0) est limité en **remplissage de pixels**. Chaque déplacement de focus redessinait plusieurs couches plein écran, plus des effets flous :

| Coût | Correctif |
|---|---|
| Halo flou sous la tuile focalisée (`Glow` tv-material, 20 dp), recalculé à chaque image de l'animation | Supprimé, remplacé par un **contour accent CAL de 3 dp** (`#D83BE0`) et une échelle de 1,06 |
| Reflet animé de 700 ms + dégradé « glare » sur la tuile | Supprimés |
| 3 dégradés plein écran (voile de lisibilité) redessinés à chaque image | **Cuits une seule fois** dans le bitmap du fond au chargement (`bakeScrim`) |
| Fond noir plein écran sous le fond d'écran (surcharge inutile) | Dessiné seulement s'il n'y a pas de fond d'écran |
| « Soin OLED » : assombrissement plein écran la nuit + décalage animé de toute la page toutes les 2 min | Désactivé (`OLED_CARE = false`). La dalle est probablement LCD [HYP] |

## Règles de design qui en découlent (à respecter pour V0.2+)

1. **Aucun flou ni halo calculé à l'exécution.** Les halos néon doivent être des images pré-rendues (9-patch), dessinées seulement sur la tuile focalisée.
2. **Pas plus d'une couche plein écran par image** : le fond, avec voile et motifs cuits dedans.
3. Animations de focus limitées à l'échelle et au contour. Pas d'animation de dégradé.
4. Chaque changement visuel doit être remesuré avec `measure_perf.sh` avant d'être livré.

---

# V0.2 (identité CAL) — mesures du 2026-12-01 (22h40–22h55)

⚠️ **La TV s'est dégradée pendant la session** : 300 Mo de swap, plusieurs applis de streaming en cache après les tests de lancement. Le **launcher Google lui-même** est passé de 24 % à 58–70 % d'images en retard, et la V0.1.1 de 14 % à 72–80 %. Il ne faut donc comparer les résultats **qu'au sein d'un même état de la TV**.

| Variante (même état dégradé, protocole avec préchauffage) | Images en retard | Médiane |
|---|---|---|
| Launcher Google | 58–70 % | 17–25 ms |
| V0.1.1 | 72 % | 23–28 ms |
| V0.2 sans anneaux de halo | 74–82 % | 24–31 ms |
| V0.2 avec anneaux de halo | 79–83 % | 28–30 ms |

Mesure isolée (premier état, avant la dégradation) : la V0.2 avec des cartes profils **découpées** en parallélogramme (clip) atteignait 53 %. Une fois **remplies sans découpage**, elle tombait à 34 %, et à 28 % sans anneaux.

**Décisions :**
1. Cartes profils : **jamais de clip non rectangulaire**. La forme est remplie et tracée.
2. Anneaux de halo autour de la tuile : **désactivés** (`GLOW_RINGS = false`), car leur surcoût est mesurable.
3. La V0.2 coûte environ autant que la V0.1.1 à état égal. Mémoire PSS : 76–110 Mo selon l'état (≤ 120 ✅).
4. Le protocole (`measure_perf.sh`) inclut maintenant un passage de préchauffage et deux passages mesurés.
5. **[TODO]** Benchmark de référence propre **après un redémarrage** de la TV : launcher Google, puis V0.2, en alternance.

---

# Banc de référence après redémarrage — 2026-12-01 23h05 (V0.2.1, fond CAL de Yoann)

Protocole : `tools/adb/bench_alternate.sh` (TV redémarrée, 2 min de stabilisation, 3 tours alternés, préchauffage puis 25 déplacements gauche/droite). **[OBS]**

| Tour | Launcher Google (retard / médiane / 90e) | TV Home Lab V0.2.1 (retard / médiane / 90e) |
|---|---|---|
| 1 | 23,5 % / 5 ms / 40 ms | **3,0 % / 7 ms / 9 ms** |
| 2 | 14,0 % / 5 ms / 26 ms | **1,4 % / 7 ms / 9 ms** |
| 3 | 16,1 % / 5 ms / 31 ms | **0,2 % / 7 ms / 8 ms** |
| PSS | 227–239 Mo | **79–107 Mo** |

**Gate G2 : ✅ confirmée pour la V0.2.1.** TV Home Lab est plus régulier que le launcher Google (90e centile à 8–9 ms contre 26–40 ms), et il consomme 2 à 3 fois moins de mémoire.

---

# V0.3.2 « Accueil famille » (zones fixes + widgets) — 2026-12-01 23h35

| Variante | TV Home Lab | Launcher Google (même tour) |
|---|---|---|
| Widgets en panneaux translucides remplis | 59–61 % en retard, médiane 19 ms (GPU 13 ms/image) ❌ | 20–28 % |
| **Widgets au contour seul (fond seulement au focus)** | **4,1 %, médiane 9 ms, 90e 14 ms, PSS 84 Mo** ✅ | 15,9 % |

**Nouvelle règle n°5 :** aucun grand panneau rempli (même translucide) au repos. Le Mali-470 (Utgard) n'élimine pas les pixels cachés, donc chaque couche plein format se paie entièrement. Un fond n'apparaît que sur l'élément focalisé.

---

# V0.4.0 (réglages rapides + économiseur CAL) — 2026-12-01 23h52

| | TV Home Lab | Launcher Google (même tour) |
|---|---|---|
| Images en retard | **4,6 %** (médiane 10 ms, 90e 14 ms) | 20,3 % (médiane 5 ms, 90e 32 ms) |
| PSS | **92 Mo** | 231 Mo |

**Veille / réveil [OBS]** : `KEYCODE_SLEEP` puis `KEYCODE_WAKEUP`. La TV passe en `Asleep` (ADB reste joignable en Wi-Fi), puis en `Awake`. TV Home Lab revient au premier plan avec **la même activité et le même processus**, l'état et le focus sont conservés.

# V0.4.1 (carrousel de fonds, M6+) — 2026-12-02 00h05
Fond « Geek » actif. Une seule image décodée à la fois (1920×1080, sous-échantillonnée), voile cuit dedans : même coût de rendu que le fond fixe. Mesure dans le tableau ci-dessous (bench_alternate, 1 tour).
| TV Home Lab 0.4.1 | **2,45 %** (médiane 10 ms, 90e 13 ms), PSS 85 Mo |
| Launcher Google | 16,6 % (médiane 5 ms, 90e 32 ms), PSS 226 Mo |

---

# V0.5.7 → V0.6.0 (accélération du démarrage, sélection des fonds, titres Orbitron) — 2026-12-02 02h30

**Démarrage à froid [OBS]** (`am start -W` + journaux `TVHomeLabPerf`) :

| | Avant (0.5.6) | 0.5.7, appli fraîchement installée | 0.5.7 compilée (comme Android le fait à l'usage) |
|---|---|---|---|
| Premier affichage | 2,9–3,2 s | 1,2–1,35 s | **0,7–0,9 s** |
| Fond prêt | 1,2–3,5 s | 1,2–1,8 s | 0,7–1,8 s |
| Applis prêtes | 1,1–1,3 s | 1,8 s | 0,8–1,9 s |

Correctifs : la liste des fonds (34 fichiers via le stockage partagé) et la requête « applis récentes » sont **sorties du fil principal** ; le **dernier fond préparé est mis en cache** sur disque (`cacheDir/wall_*.jpg`, 6 au plus) et sert de fond de départ ; **Palette supprimée** (la couleur de halo n'était plus utilisée).

**Fluidité 0.6.0** : 8,2 % d'images en retard (médiane 11 ms, 90e 16 ms) contre 19,6 % pour le launcher Google. PSS **125 Mo**, légèrement au-dessus du budget de 120 Mo (plaques HUD, police Orbitron, cache de vignettes) **[TODO] à surveiller**.
