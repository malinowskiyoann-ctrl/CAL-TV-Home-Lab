# TV Home Lab : appli Android (V0.1)

**Basé sur [product-noob/android-tv-launcher](https://github.com/product-noob/android-tv-launcher)**, commit `d514608`, licence MIT, © 2026 Prince Jain (voir `LICENSE-product-noob`). L'audit qui a précédé le fork est dans `../research/repositories/AUDIT_product-noob_android-tv-launcher.md`.

## Ce qui a été retiré par rapport à l'original

- `TvPower.kt` (service d'accessibilité : lecture des logs CEC, réglages sécurisés, wake locks, mise en veille), `Hotword.kt` (micro), `Trending.kt` / `Http.kt` (TMDB), `Weather.kt` (localisation + Open-Meteo)
- La bascule automatique sur une entrée HDMI au démarrage, et le « kill » de l'appli avant son lancement
- **Toutes les permissions.** L'APK ne déclare que la permission interne générée par AndroidX pour le récepteur de paquets
- `CATEGORY_HOME` : en V0.1, l'appli est **indépendante** et apparaît dans la liste des applis comme les autres
- `deploy.sh`, les scripts de debloat, le générateur de fonds par IA et les fonds de l'auteur

## Ce qui a été changé

- Paquet `fr.geekyoann.tv`, nom « TV Home Lab », bannière CAL
- Textes en français. Favoris par défaut : Netflix, Disney+, Prime Video, Apple TV, Crunchyroll, YouTube
- Fonds d'écran originaux CAL (`tools/design/make_cal_wallpapers.py`)
- compileSdk/targetSdk 36. Wrapper Gradle 8.14.3 régénéré (empreinte vérifiée contre services.gradle.org)

## Compiler

```powershell
cd android
.\gradlew.bat assembleRelease
```

APK : `app/build/outputs/apk/release/app-release.apk`. Une copie est archivée dans `builds/`. Il faut toujours livrer la **release** (R8) : le debug Compose est trop lent sur une TV.

## Installer (⚠️ uniquement avec l'accord de Yoann, Gate G0)

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" -s <IP_TV>:5555 install builds\geekyoann-tv-0.1.0-release.apk
```

Commande inverse : `adb -s <IP_TV>:5555 uninstall fr.geekyoann.tv`
