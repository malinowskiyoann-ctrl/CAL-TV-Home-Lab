package fr.geekyoann.tv

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.core.graphics.drawable.toBitmap

// Favoris par profil (V0.3), modifiables par le menu appui long ; les applis non installées sont ignorées.
private val ALL_SIX = listOf(
    "com.netflix.ninja",                  // Netflix
    "com.disney.disneyplus",              // Disney+
    "com.amazon.amazonvideo.livingroom",  // Prime Video
    "com.apple.atve.androidtv.appletv",   // Apple TV
    "com.crunchyroll.crunchyroid",        // Crunchyroll
    "com.google.android.youtube.tv",      // YouTube
    "fr.m6.m6replay",                     // M6+ (ajouté à la demande de Yoann, V0.4.1)
)
/** Clé historique de la liste de favoris (conservée pour garder l'ordre déjà réglé sur la TV). */
const val FAMILY_LIST = "yoann"

private val DEFAULT_FAVOURITES = mapOf(
    "yoann" to ALL_SIX,
    "marion" to ALL_SIX,
    // Enfants : peu de choix, à ajuster par un parent depuis son profil (menu appui long)
    "leo" to listOf("com.google.android.youtube.tv", "com.disney.disneyplus", "com.netflix.ninja"),
    "evan" to listOf("com.disney.disneyplus", "com.google.android.youtube.tv"),
)

private const val PREFS = "geekyoann"
private const val KEY_FAVOURITES = "favourites"
private const val RECENT_DAYS = 14L

private const val ICON_PX = 112
private const val BANNER_WIDTH = 320
private const val BANNER_HEIGHT = 180
private val FALLBACK_GLOW = Color(0xFF3A4A8C)

data class TvApp(
    val packageName: String,
    val label: String,
    val image: ImageBitmap,
    val hasBanner: Boolean,
    val glow: Color,
    val launchIntent: Intent,
    val isInput: Boolean = false,
    // Second line on tiles without a banner, e.g. the HDMI port
    val detail: String? = null,
)

// All TV apps, alphabetical
fun loadApps(context: Context): List<TvApp> {
    val pm = context.packageManager
    val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
    val apps = pm.queryIntentActivities(query, 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }
        .map { toTvApp(context, it) }
    // Ménage des anciens formats de cache (≤ 0.7.0)
    java.io.File(context.cacheDir, "banners").listFiles()
        ?.filter { f -> f.name.endsWith("_b.png") || f.name.endsWith("_i.png") || f.name.contains("_icon") }
        ?.forEach { it.delete() }
    return apps.sortedBy { it.label.lowercase() }
}

fun loadFavourites(context: Context, profileId: String): List<String> {
    val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    // Migration V0.2 → V0.3 : l'ancienne liste unique devient celle de Yoann
    val stored = prefs.getString("${KEY_FAVOURITES}_$profileId", null)
        ?: prefs.getString(KEY_FAVOURITES, null)?.takeIf { profileId == "yoann" }
    val list = stored?.split(',')?.filter { it.isNotBlank() } ?: DEFAULT_FAVOURITES[profileId].orEmpty()
    // Migration V0.4.1 : M6+ ajouté une fois à une liste déjà personnalisée (ensuite, le menu permet de le retirer)
    if (profileId == "yoann" && stored != null && !prefs.getBoolean("m6_added", false)) {
        prefs.edit().putBoolean("m6_added", true).apply()
        if ("fr.m6.m6replay" !in list) return (list + "fr.m6.m6replay").also { saveFavourites(context, profileId, it) }
    }
    return list
}

fun saveFavourites(context: Context, profileId: String, packages: List<String>) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString("${KEY_FAVOURITES}_$profileId", packages.joinToString(","))
        .apply()
}

// The All apps row's order after Move; apps not in it follow alphabetically
private const val KEY_ORDER = "order"

fun loadAppOrder(context: Context): List<String> =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(KEY_ORDER, null)
        ?.split(',')
        ?.filter { it.isNotBlank() }
        .orEmpty()

fun saveAppOrder(context: Context, packages: List<String>) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_ORDER, packages.joinToString(","))
        .apply()
}

private fun toTvApp(context: Context, info: ResolveInfo): TvApp {
    val pm = context.packageManager
    val activity = info.activityInfo
    // V0.7.1 : retour aux bannières (logos reconnaissables), affichées en tuiles larges et basses.
    // Cache disque : une image par appli et par version (une mise à jour de l'appli la renouvelle)
    val version = runCatching { pm.getPackageInfo(activity.packageName, 0).longVersionCode }.getOrDefault(0L)
    val dir = java.io.File(context.cacheDir, "banners").apply { mkdirs() }
    val cachedBanner = java.io.File(dir, "${activity.packageName}_${version}_b$BANNER_WIDTH.png")
    // Fichier « sans bannière » écrit seulement si l'appli n'a pas de bannière (l'ancien cache d'icônes 0.7.0 est ignoré)
    val cachedIcon = java.io.File(dir, "${activity.packageName}_${version}_noban$ICON_PX.png")
    val fromCache = (if (cachedBanner.exists()) cachedBanner else if (cachedIcon.exists()) cachedIcon else null)
        ?.let { f -> android.graphics.BitmapFactory.decodeFile(f.path)?.let { it to (f == cachedBanner) } }
    val (bitmap, hasBanner) = fromCache ?: run {
        val banner = activity.loadBanner(pm)
        val bmp = banner?.toBitmap(BANNER_WIDTH, BANNER_HEIGHT) ?: activity.loadIcon(pm).toBitmap(ICON_PX, ICON_PX)
        runCatching {
            (if (banner != null) cachedBanner else cachedIcon).outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
        }
        bmp to (banner != null)
    }
    // Couleur de la marque = pixel du bord de la bannière (fond du logo), pour le liseré de la tuile (≈ gratuit)
    val brand = if (hasBanner) Color(bitmap.getPixel(6, bitmap.height / 2)) else FALLBACK_GLOW
    val intent = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        .setClassName(activity.packageName, activity.name)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)

    return TvApp(
        packageName = activity.packageName,
        label = info.loadLabel(pm).toString(),
        image = bitmap.asImageBitmap(),
        hasBanner = hasBanner,
        // Pas de Palette (≈ 30 ms par appli sur ce CPU) : un seul pixel échantillonné suffit
        glow = brand,
        launchIntent = intent,
    )
}
