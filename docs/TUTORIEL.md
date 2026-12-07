# Tutoriel : installer TV Home Lab sur votre Android TV

Ce guide part de zéro : pas besoin d'être développeur. Comptez **environ 45 minutes**, dont une bonne partie de téléchargements.

> **Avant de commencer.** TV Home Lab a été testé sur **une seule TV**, une Xiaomi MiTV sous Android TV 11. Il devrait fonctionner sur d'autres Android TV, mais les menus et certaines touches peuvent être différents.
>
> Rien n'est irréversible : à l'étape 9, une seule commande remet l'accueil d'origine.
> Pas de root, rien de désinstallé ni de désactivé sur la TV.

## Ce qu'il vous faut

- Une **Android TV** ou une box Android TV (pas une TV Samsung ou LG : elles n'utilisent pas Android).
- Un **PC Windows** connecté au **même réseau** (box Internet) que la TV.
- La télécommande de la TV.

---

## Étape 1 : débloquer le « mode développeur » de la TV

1. Sur la TV : **Paramètres** › **Préférences de l'appareil** › **À propos**.
2. Descendez jusqu'à **Build** (ou « Version »).
3. Appuyez **7 fois de suite** sur OK. Un message indique « Vous êtes maintenant développeur ».

## Étape 2 : autoriser la connexion depuis le PC

1. Revenez dans **Préférences de l'appareil**. Un nouveau menu est apparu : **Options pour les développeurs**.
2. Activez **Débogage USB**. Si votre TV propose aussi **Débogage réseau** ou **ADB sur le réseau**, activez-le.

## Étape 3 : noter l'adresse de la TV

**Paramètres** › **Réseau et Internet** › votre Wi-Fi (ou Ethernet) : notez l'**adresse IP** : quatre nombres séparés par des points.

## Étape 4 : installer les outils sur le PC (une seule fois)

1. Installez **[Android Studio](https://developer.android.com/studio)**. Il contient tout le nécessaire.
2. Ouvrez-le une première fois et laissez-le finir son installation (« Standard », puis **Finish**). Vous pouvez ensuite le fermer.
3. Installez **[Git pour Windows](https://git-scm.com/download/win)** (options par défaut), ou passez au point suivant de l'étape 5.

## Étape 5 : récupérer TV Home Lab

- **Le plus simple :** sur la page GitHub du projet, bouton vert **Code** › **Download ZIP**. Clic droit sur le fichier › **Extraire tout**, par exemple dans `Documents`.
- **Ou avec Git :**

  ```powershell
  git clone ADRESSE_DU_DEPOT
  ```

  `ADRESSE_DU_DEPOT` : l'adresse affichée sur la page GitHub, bouton **Code** › onglet **HTTPS**.

## Étape 6 : (facultatif) choisir la ville de la météo

Ouvrez `android/gradle.properties` avec le Bloc-notes et remplacez Paris par votre ville et ses coordonnées. Vous trouverez les coordonnées sur une carte en ligne : clic droit sur votre ville.

```properties
tvhomelab.weather.city=Paris
tvhomelab.weather.lat=48.8566
tvhomelab.weather.lon=2.3522
```

## Étape 7 : installer l'appli sur la TV

1. Ouvrez le dossier du projet dans l'Explorateur, puis **clic droit dans un espace vide** › **Ouvrir dans le terminal**.
2. Copiez ces lignes dans le terminal. Remplacez `ADRESSE_IP_DE_LA_TV` par l'adresse de l'étape 3, en gardant `:5555`.

   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   $env:TVHOMELAB_TV = "ADRESSE_IP_DE_LA_TV:5555"
   .\tools\deployment\deploy.ps1
   ```

3. **Regardez la TV.** Une fenêtre demande « Autoriser le débogage ? ». Cochez **Toujours autoriser** et validez.
   - Si le script s'est arrêté pendant ce temps, relancez la dernière ligne.
4. La première compilation prend quelques minutes. Le script termine par une vérification.

Si Windows refuse de lancer le script (« exécution de scripts désactivée »), tapez d'abord :

```powershell
Set-ExecutionPolicy -Scope Process Bypass
```

## Étape 8 : en faire l'écran d'accueil

D'abord un **aperçu**, qui ne change rien :

```powershell
.\tools\deployment\enable-homelab.ps1
```

Puis pour de bon :

```powershell
.\tools\deployment\enable-homelab.ps1 -Apply
```

Appuyez sur la touche **Accueil** de la télécommande : TV Home Lab s'ouvre.

Ensuite, tout se règle à la télécommande, dans la carte **Apparence Lab** :
- thème de saison ;
- fond d'écran et photos ;
- lisibilité ;
- couleur ;
- économiseur ;
- allègement de la mémoire.

## Étape 9 : revenir à l'accueil d'origine (quand vous voulez)

```powershell
.\tools\rollback\restore-google.ps1 -Apply
```

L'accueil Google revient tel qu'avant ; TV Home Lab reste installé, mais inactif. Pour le désinstaller aussi :

```powershell
.\tools\rollback\restore-google.ps1 -Apply -Uninstall
```

## Étape 10 : refermer la porte

Une fois l'installation terminée, retournez dans **Options pour les développeurs** et désactivez **Débogage USB** et **Débogage réseau**. Ainsi, aucun autre appareil du réseau ne peut se connecter à la TV.

Pour une mise à jour plus tard, réactivez-les le temps de refaire l'étape 7.

---

## En cas de souci

| Message ou symptôme | Solution |
|---|---|
| `TV injoignable ou non autorisée` | Vérifiez l'adresse IP et que le PC et la TV sont sur le même réseau. Regardez si la TV affiche la fenêtre d'autorisation. Après un redémarrage, certaines TV coupent le débogage : réactivez-le (étape 2). |
| `JAVA_HOME is not set` ou `java introuvable` | Vérifiez qu'Android Studio est installé dans `C:\Program Files\Android\Android Studio`, puis relancez les lignes de l'étape 7. |
| `adb.exe introuvable` | Ouvrez Android Studio une fois et laissez-le terminer l'installation du SDK (étape 4). |
| La touche Accueil rouvre l'accueil Google | Relancez l'étape 8. Si vous avez fait « Forcer l'arrêt » sur TV Home Lab, Android coupe son service : l'accueil affiche un avertissement, et l'étape 8 le rétablit. |
| La recherche ouvre l'appli sans chercher | Normal pour certaines applis (Netflix, Molotov, Crunchyroll) : elles n'acceptent pas les recherches venant d'une autre appli. Utilisez « Partout · Google TV ». |
