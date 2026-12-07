import java.util.Properties

// TV Home Lab — basé sur product-noob/android-tv-launcher (MIT), allégé : aucune clé, aucun réseau.

// Police de l'interface : app/fonts/inter.ttf (Inter, SIL OFL, voir third_party/Inter-OFL.txt), copiée en res/font/ui.ttf
val generatedRes = layout.buildDirectory.dir("generated/uiFont/res").get().asFile
// Tâche dédiée (et non une copie à la configuration) : survit à « gradlew clean assembleRelease »
val copyUiFont = tasks.register<Copy>("copyUiFont") {
    from(file("fonts/inter.ttf"))
    into(File(generatedRes, "font"))
    rename { "ui.ttf" }
}

// Météo (Open-Meteo, sans clé ni permission de localisation) : ville affichée et coordonnées.
// Ordre de lecture : -Ptvhomelab.weather.* ou gradle.properties, puis local.properties (privé, non versionné), puis Paris.
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun weatherProp(name: String, default: String): String =
    (localProps.getProperty("tvhomelab.weather.$name")
        ?: providers.gradleProperty("tvhomelab.weather.$name").orNull
        ?: default).trim()
// Vignette personnelle privée (src/personal, jamais publiée) : tvhomelab.personalBadge=true dans local.properties
val personalBadge = (providers.gradleProperty("tvhomelab.personalBadge").orNull
    ?: localProps.getProperty("tvhomelab.personalBadge") ?: "false").trim().toBoolean() &&
    file("src/personal").isDirectory
val weatherCity = weatherProp("city", "Paris")
val weatherLat = weatherProp("lat", "48.8566").toDouble()
val weatherLon = weatherProp("lon", "2.3522").toDouble()

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "fr.geekyoann.tv"
    compileSdk = 36

    defaultConfig {
        applicationId = "fr.geekyoann.tv"
        minSdk = 28
        targetSdk = 36
        versionCode = 36
        versionName = "0.8.6"
        // Tailles optiques d'Inter (texte, titres)
        buildConfigField("float", "UI_FONT_OPSZ_TEXT", "14f")
        buildConfigField("float", "UI_FONT_OPSZ_DISPLAY", "32f")
        buildConfigField("String", "WEATHER_CITY", "\"${weatherCity.replace("\"", "")}\"")
        buildConfigField("double", "WEATHER_LAT", "$weatherLat")
        buildConfigField("double", "WEATHER_LON", "$weatherLon")
        // Saison par défaut (auto = selon la date) ; modifiable dans l'appli (carte « Thème »)
        // Test d'une vignette personnelle à une date simulée (ex. 2030-06-01T10:30) ; vide = heure réelle
        buildConfigField("String", "PERSONAL_BADGE_NOW", "\"${providers.gradleProperty("tvhomelab.badgeNow").orElse("").get()}\"")
        buildConfigField("String", "DEFAULT_SEASON_MODE", "\"${providers.gradleProperty("tvhomelab.season").orElse("auto").get()}\"")
    }
    sourceSets["main"].res.srcDir(generatedRes)
    // Une seule implémentation de PersonalBadgeSlot : privée (src/personal) ou vide (src/standard)
    sourceSets["main"].java.srcDir(if (personalBadge) "src/personal/java" else "src/standard/java")
    if (personalBadge) sourceSets["main"].res.srcDir("src/personal/res")

    buildTypes {
        release {
            // Installé hors Play Store : la clé debug locale suffit. R8 rend Compose nettement plus rapide sur TV.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.tv.material)
}

tasks.named("preBuild") { dependsOn(copyUiFont) }
