package fr.geekyoann.tv

// Données des widgets (V0.3). Sources publiques sans clé ni compte, aucune donnée personnelle envoyée :
// - Météo : Open-Meteo (https://open-meteo.com), ville et coordonnées réglées à la compilation (tvhomelab.weather.* dans gradle.properties), sans permission de localisation
// - Animés de la semaine : API GraphQL publique d'AniList (https://anilist.co), filtrés sur ceux diffusés sur Crunchyroll
// - Applis récentes : UsageStatsManager, seulement si l'accès a été accordé (sinon le widget est masqué)
// Rien n'est inventé : en cas d'échec réseau, le widget l'affiche au lieu de montrer de fausses valeurs.

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.BitmapFactory
import android.os.Process
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

private const val TAG = "GeekYoannWidgets"

private fun http(url: String, body: String? = null): ByteArray {
    val c = URL(url).openConnection() as HttpURLConnection
    c.connectTimeout = 6_000
    c.readTimeout = 10_000
    c.setRequestProperty("User-Agent", "TVHomeLab/0.5")
    if (body != null) {
        c.requestMethod = "POST"
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json")
        c.setRequestProperty("Accept", "application/json")
        c.outputStream.use { it.write(body.toByteArray()) }
    }
    return try { c.inputStream.use { it.readBytes() } } finally { c.disconnect() }
}

// ---------- Météo ----------
val WEATHER_CITY: String = BuildConfig.WEATHER_CITY
private val LAT: Double = BuildConfig.WEATHER_LAT
private val LON: Double = BuildConfig.WEATHER_LON

data class Weather(val temp: Int, val min: Int, val max: Int, val code: Int) {
    val label: String get() = when (code) {
        0 -> "Ciel dégagé"
        1 -> "Plutôt dégagé"
        2 -> "Partiellement nuageux"
        3 -> "Couvert"
        45, 48 -> "Brouillard"
        in 51..57 -> "Bruine"
        in 61..67 -> "Pluie"
        in 71..77, 85, 86 -> "Neige"
        in 80..82 -> "Averses"
        in 95..99 -> "Orage"
        else -> "—"
    }
    val icon: Int get() = when (code) {
        0, 1 -> R.drawable.tb_sun
        2, 3 -> R.drawable.tb_cloud
        45, 48 -> R.drawable.tb_cloud_fog
        in 51..67, in 80..82 -> R.drawable.tb_cloud_rain
        in 71..77, 85, 86 -> R.drawable.tb_snowflake
        in 95..99 -> R.drawable.tb_cloud_storm
        else -> R.drawable.tb_cloud
    }
}

fun fetchWeather(): Weather? = try {
    val url = String.format(
        Locale.US,
        "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f&current=temperature_2m,weather_code" +
            "&daily=temperature_2m_max,temperature_2m_min&forecast_days=1&timezone=Europe%%2FParis",
        LAT, LON,
    )
    val j = JSONObject(String(http(url)))
    val cur = j.getJSONObject("current")
    val daily = j.getJSONObject("daily")
    Weather(
        temp = cur.getDouble("temperature_2m").roundToInt(),
        min = daily.getJSONArray("temperature_2m_min").getDouble(0).roundToInt(),
        max = daily.getJSONArray("temperature_2m_max").getDouble(0).roundToInt(),
        code = cur.getInt("weather_code"),
    )
} catch (e: Exception) {
    Log.w(TAG, "Météo indisponible", e)
    null
}

// ---------- Animés de la semaine (AniList, diffusés sur Crunchyroll) ----------
data class AnimeEpisode(val title: String, val episode: Int, val airingAt: Long, val cover: ImageBitmap?)

private const val ANILIST_QUERY = """
query(${'$'}from:Int,${'$'}to:Int){Page(perPage:50){airingSchedules(airingAt_greater:${'$'}from,airingAt_lesser:${'$'}to,sort:TIME){
 episode airingAt media{title{romaji english} coverImage{medium} popularity isAdult countryOfOrigin externalLinks{site}}}}}
"""

fun fetchWeeklyAnime(max: Int = 8): List<AnimeEpisode>? = try {
    val now = System.currentTimeMillis() / 1000
    val body = JSONObject()
        .put("query", ANILIST_QUERY)
        .put("variables", JSONObject().put("from", now - 4 * 86_400).put("to", now + 3 * 86_400))
        .toString()
    val list = JSONObject(String(http("https://graphql.anilist.co", body)))
        .getJSONObject("data").getJSONObject("Page").getJSONArray("airingSchedules")
    (0 until list.length()).map { list.getJSONObject(it) }
        .filter { s ->
            val m = s.getJSONObject("media")
            val links = m.optJSONArray("externalLinks")
            !m.optBoolean("isAdult") && m.optString("countryOfOrigin") == "JP" &&
                links != null && (0 until links.length()).any { links.getJSONObject(it).optString("site") == "Crunchyroll" }
        }
        .sortedByDescending { it.getJSONObject("media").optInt("popularity") }
        .take(max)
        .map { s ->
            val m = s.getJSONObject("media")
            val t = m.getJSONObject("title")
            val coverUrl = m.getJSONObject("coverImage").optString("medium")
            val cover = runCatching {
                val bytes = http(coverUrl)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
            AnimeEpisode(
                title = t.optString("english").takeIf { it.isNotBlank() && it != "null" } ?: t.optString("romaji"),
                episode = s.getInt("episode"),
                airingAt = s.getLong("airingAt"),
                cover = cover,
            )
        }
} catch (e: Exception) {
    Log.w(TAG, "AniList indisponible", e)
    null
}

// ---------- Applis récentes (si l'accès « données d'utilisation » est accordé) ----------
fun hasUsageAccess(context: Context): Boolean {
    val ops = context.getSystemService(AppOpsManager::class.java)
    @Suppress("DEPRECATION")
    return ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName) == AppOpsManager.MODE_ALLOWED
}

fun recentLaunchable(context: Context, apps: List<TvApp>, max: Int = 4): List<TvApp> {
    if (!hasUsageAccess(context)) return emptyList()
    val byPkg = apps.associateBy { it.packageName }
    val end = System.currentTimeMillis()
    val usage = context.getSystemService(UsageStatsManager::class.java)
    return usage.queryUsageStats(UsageStatsManager.INTERVAL_BEST, end - 14 * 86_400_000L, end)
        .filter { it.totalTimeInForeground > 0 && it.packageName in byPkg }
        .groupBy { it.packageName }
        .mapValues { (_, s) -> s.maxOf { it.lastTimeUsed } }
        .entries.sortedByDescending { it.value }
        .mapNotNull { byPkg[it.key] }
        .take(max)
}

// ---------- Continuer le visionnage (Watch Next du TvProvider) ----------
// Lecture seule. Android n'expose à une appli tierce que les lignes que chaque appli de streaming
// accepte de partager ; si aucune ne publie rien, le widget le dit au lieu d'inventer.
const val PERM_TV_LISTINGS = "android.permission.READ_TV_LISTINGS"

data class WatchNextItem(
    val title: String,
    val subtitle: String?,
    val packageName: String?,
    val progress: Float?,
    val intent: android.content.Intent?,
    val poster: ImageBitmap?,
)

fun hasWatchNextAccess(context: Context): Boolean =
    context.checkSelfPermission(PERM_TV_LISTINGS) == android.content.pm.PackageManager.PERMISSION_GRANTED

fun loadWatchNext(context: Context, max: Int = 4): List<WatchNextItem>? {
    if (!hasWatchNextAccess(context)) return null
    val cols = arrayOf(
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_TITLE,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_EPISODE_TITLE,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_SEASON_DISPLAY_NUMBER,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_EPISODE_DISPLAY_NUMBER,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_PACKAGE_NAME,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_INTENT_URI,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_POSTER_ART_URI,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_LAST_PLAYBACK_POSITION_MILLIS,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_DURATION_MILLIS,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_LAST_ENGAGEMENT_TIME_UTC_MILLIS,
        android.media.tv.TvContract.WatchNextPrograms.COLUMN_BROWSABLE,
    )
    return try {
        // Le TvProvider refuse une sélection SQL personnalisée aux applis tierces : on filtre ici.
        context.contentResolver.query(android.media.tv.TvContract.WatchNextPrograms.CONTENT_URI, cols, null, null, null)?.use { c ->
            val rows = mutableListOf<Pair<Long, WatchNextItem>>()
            while (c.moveToNext()) {
                if (!c.isNull(10) && c.getInt(10) == 0) continue
                val title = c.getString(0) ?: continue
                val season = c.getString(2)
                val ep = c.getString(3)
                val sub = listOfNotNull(
                    season?.let { "Saison $it" }, ep?.let { "Épisode $it" }, c.getString(1),
                ).joinToString(" · ").ifBlank { null }
                val pos = if (c.isNull(7)) 0L else c.getLong(7)
                val dur = if (c.isNull(8)) 0L else c.getLong(8)
                val intent = c.getString(5)?.let { runCatching { android.content.Intent.parseUri(it, android.content.Intent.URI_INTENT_SCHEME) }.getOrNull() }
                val poster = c.getString(6)?.let { loadPoster(context, it) }
                rows += (if (c.isNull(9)) 0L else c.getLong(9)) to WatchNextItem(
                    title, sub, c.getString(4), if (dur > 0) (pos.toFloat() / dur).coerceIn(0f, 1f) else null, intent, poster,
                )
            }
            rows.sortedByDescending { it.first }.map { it.second }.take(max)
        } ?: emptyList()
    } catch (e: SecurityException) {
        Log.w(TAG, "Watch Next refusé", e)
        null
    } catch (e: Exception) {
        Log.w(TAG, "Watch Next illisible", e)
        emptyList()
    }
}

private fun loadPoster(context: Context, uri: String): ImageBitmap? = runCatching {
    val dir = java.io.File(context.cacheDir, "posters").apply { mkdirs() }
    val cached = java.io.File(dir, Integer.toHexString(uri.hashCode()) + ".img")
    val bytes = if (cached.exists()) cached.readBytes() else {
        val b = if (uri.startsWith("http")) http(uri)
        else context.contentResolver.openInputStream(android.net.Uri.parse(uri))!!.use { it.readBytes() }
        runCatching { cached.writeBytes(b) }
        // On garde au plus 40 affiches
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(40)?.forEach { it.delete() }
        b
    }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= 240) sample *= 2
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
}.getOrNull()
