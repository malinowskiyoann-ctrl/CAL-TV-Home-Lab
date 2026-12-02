# RISK_REGISTER

Échelles P (probabilité) et I (impact) : 1 = faible, 3 = fort.

| ID | Risque | P | I | Mitigation | Responsable |
|---|---|---|---|---|---|
| R-01 | **Performances insuffisantes** : Mali-470 GLES 2.0, 1,8 Go, low_ram. Compose for TV risque de saccader | 3 | 3 | Prototype V0.1 mesuré (gfxinfo, PSS) avant tout travail graphique. Images pré-réduites, pas de flou ni de shader. Repli possible sur des Views/Leanback | ANDROID-CORE / QA |
| R-02 | Mémoire : le launcher tué en arrière-plan (low_ram), d'où un écran noir au retour HOME | 2 | 3 | Garder un démarrage léger et un état restaurable. Mesurer après le lancement de Netflix | ANDROID-CORE |
| R-03 | ~~HOME ignorant le choix~~ **Avéré [OBS 2026-12-02]** : le launcher Google (priorité 2) gagne sur le rôle HOME ; contourné par HomeGuardService. Risque résiduel : une mise à jour du launcher Google qui renomme `MainActivity` casserait la redirection (Accueil retomberait sur Google, sans danger) | 1 | 1 | Test G5 avant tout engagement. Rien n'est désactivé côté Xiaomi | INTEGRATION |
| R-03b | ~~La touche HOME envoie `KEYCODE_ALL_APPS`~~ **Clos** : `KEYCODE_HOME` standard observé le 2026-12-01 | 0 | — | — | INTEGRATION |
| R-04b | Désactiver ou désinstaller le launcher Google casserait la touche Entrées (`InputsPanelActivity`) | 2 | 3 | Règle : launcher Google toujours installé et activé (ROLLBACK_PLAN, invariants) | INTEGRATION |
| R-14 | HDMI-CEC désactivé dans les réglages : les fonctions CEC (allumage, volume via ampli) ne servent pas aujourd'hui | — | 1 | Constat seulement, ne rien changer sans demande | INTEGRATION |
| R-04 | Perte de fonctions du launcher Google (Play Next, entrées, notifications) | 3 | 2 | Accès explicites aux Entrées/Paramètres dans TV Home Lab. Le launcher Google reste installé et joignable | INTEGRATION |
| R-05 | Faux sentiment de sécurité du mode enfant | 3 | 3 | Le documenter comme une ergonomie, pas comme un verrou. Activer les profils Kids natifs de Netflix, Disney+ et YouTube | FAMILY / QA |
| R-06 | Rangée « Reprendre » vide (Watch Next illisible) | 3 | 1 | La masquer plutôt que la simuler | INTEGRATION |
| R-07 | Logos et personnages sous droits d'auteur (Netflix, Disney, NERV/Evangelion, Spider-Man, Apothecary Diaries) | 3 | 2 | Logos d'applis chargés depuis les bannières officielles **à l'exécution**, jamais redessinés. Avatars et fonds pour **usage familial privé uniquement**, à ne jamais publier ni redistribuer. Prévoir des alternatives originales | UI-DESIGNER |
| R-08 | Port ADB 5555 laissé ouvert sur le LAN | 2 | 3 | Le désactiver après chaque phase de déploiement (R3 du ROLLBACK_PLAN). Vérifier avec une sonde de port | QA-SECURITY |
| R-09 | Confusion avec le téléphone branché en USB | 2 | 3 | Toujours utiliser `-s <IP_TV>:5555`. Les scripts refusent de tourner sans serial | TOUS |
| R-10 | Une mise à jour du firmware Xiaomi ou du launcher Google réattribue le HOME | 2 | 1 | Vérifier le HOME au démarrage du launcher et proposer de le réassigner | INTEGRATION |
| R-11 | Scripts tiers (cleanyourtv, etc.) qui désinstallent ou désactivent des paquets | 2 | 3 | Lecture seule des dépôts. Aucun script tiers exécuté. Revue ligne à ligne avant toute réutilisation | RESEARCHER |
| R-12 | `system_server` instable (watchdog déjà déclenché) | 2 | 2 | Investiguer après redémarrage. Ne pas ajouter de service persistant | TV-AUDITOR |
| R-13 | Fuite de données personnelles (comptes, avatar Google) dans les rapports | 1 | 2 | Paramètres sécurisés filtrés. Captures gardées en local et non publiées | QA-SECURITY |
