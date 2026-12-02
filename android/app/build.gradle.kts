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
// À régler dans gradle.properties, ~/.gradle/gradle.properties ou en ligne de commande (-Ptvhomelab.weather.city=…).
fun weatherProp(name: String, default: String): String =
    providers.gradleProperty("tvhomelab.weather.$name").getOrElse(default).trim()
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
        versionCode = 29
        versionName = "0.7.7"
        // Tailles optiques d'Inter (texte, titres)
        buildConfigField("float", "UI_FONT_OPSZ_TEXT", "14f")
        buildConfigField("float", "UI_FONT_OPSZ_DISPLAY", "32f")
        buildConfigField("String", "WEATHER_CITY", "\"${weatherCity.replace("\"", "")}\"")
        buildConfigField("double", "WEATHER_LAT", "$weatherLat")
        buildConfigField("double", "WEATHER_LON", "$weatherLon")
    }
    sourceSets["main"].res.srcDir(generatedRes)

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
