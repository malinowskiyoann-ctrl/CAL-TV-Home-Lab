package fr.geekyoann.tv

// Carrousel de fonds d'écran (V0.4.1).
// Sources :
//  - CAL   : le fond fixe de Yoann (res/drawable-nodpi/wallpaper_cal.jpg)
//  - Geek  : images intégrées à l'appli (assets/geek/) + celles déposées sur la TV à la racine de Pictures
//            et dans Pictures/TVHomeLab (ou l'ancien Pictures/GeekYoann) (lot de fonds animés de Yoann, 2026-12-02)
//  - Photos: photos de la TV dans Pictures/Photos et DCIM (permission de lecture des photos demandée à l'utilisateur)
// Rotation : l'image affichée dépend de la période (1, 2, 5 ou 24 h) → elle change toute seule, sans minuterie dédiée.
// Perf : une seule image décodée à la fois (≤ 1920×1080, sous-échantillonnée), voile cuit dedans (règles PERF_V0.1).

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.os.Environment
import java.io.File

enum class BgSource(val label: String) { Cal("CAL"), Geek("Geek"), Photos("Photos") }

/** Rythmes proposés, en minutes (20 min ajouté le 2026-12-02 à la demande de Yoann). */
val BG_INTERVALS_MIN = listOf(20, 60, 120, 300, 1440)

fun intervalLabel(min: Int) = if (min < 60) "$min min" else "${min / 60} h"

private const val PREFS = "geekyoann"
private const val KEY_SRC = "bg_source"
private const val KEY_INT_OLD = "bg_interval_h"
private const val KEY_INT = "bg_interval_min"
private const val KEY_EXCLUDED = "bg_excluded"
const val PERM_READ_IMAGES = "android.permission.READ_EXTERNAL_STORAGE"

/** [excluded] : images retirées du carrousel par l'écran « Sélection » (clés BgRef). */
data class BgSettings(val source: BgSource, val intervalMin: Int, val excluded: Set<String> = emptySet())

fun loadBgSettings(context: Context): BgSettings {
    val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    val src = runCatching { BgSource.valueOf(p.getString(KEY_SRC, BgSource.Cal.name)!!) }.getOrDefault(BgSource.Cal)
    // Migration : l'ancien réglage était en heures
    val min = if (p.contains(KEY_INT)) p.getInt(KEY_INT, 120) else p.getInt(KEY_INT_OLD, 2) * 60
    return BgSettings(src, min.takeIf { it in BG_INTERVALS_MIN } ?: 120, p.getStringSet(KEY_EXCLUDED, emptySet())!!.toSet())
}

fun saveBgSettings(context: Context, s: BgSettings) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putString(KEY_SRC, s.source.name).putInt(KEY_INT, s.intervalMin).putStringSet(KEY_EXCLUDED, s.excluded).apply()
}

fun hasImageAccess(context: Context) =
    context.checkSelfPermission(PERM_READ_IMAGES) == android.content.pm.PackageManager.PERMISSION_GRANTED

/** Une image candidate : soit un fichier d'assets, soit un fichier de la TV. */
sealed class BgRef(val key: String) {
    class Asset(val path: String) : BgRef("asset:$path")
    class Disk(val file: File) : BgRef("file:${file.absolutePath}")
    object CalDefault : BgRef("cal")
}

private val IMAGE_EXT = setOf("jpg", "jpeg", "png", "webp")

/** Fichiers image directement dans [dir] (sans sous-dossiers, donc sans .thumbnails). */
private fun topLevelImages(context: Context, dir: String): List<File> {
    if (!hasImageAccess(context)) return emptyList()
    return File(Environment.getExternalStorageDirectory(), dir).listFiles().orEmpty()
        .filter { it.isFile && !it.name.startsWith(".") && it.extension.lowercase() in IMAGE_EXT }
        .sortedBy { it.name.lowercase() }
}

private fun diskImages(context: Context, vararg dirs: String): List<File> {
    if (!hasImageAccess(context)) return emptyList()
    val root = Environment.getExternalStorageDirectory()
    return dirs.flatMap { d -> File(root, d).walkTopDown().maxDepth(3).filter { it.isFile && it.extension.lowercase() in IMAGE_EXT }.toList() }
        .sortedBy { it.name.lowercase() }
}

fun listBackgrounds(context: Context, source: BgSource): List<BgRef> = when (source) {
    BgSource.Cal -> listOf(BgRef.CalDefault)
    BgSource.Geek -> (context.assets.list("geek").orEmpty().sorted().map { BgRef.Asset("geek/$it") }) +
        (topLevelImages(context, "Pictures") + diskImages(context, "Pictures/TVHomeLab", "Pictures/GeekYoann")).map { BgRef.Disk(it) }
    BgSource.Photos -> diskImages(context, "Pictures/Photos", "DCIM").map { BgRef.Disk(it) }
}

/** Les images retenues pour la rotation (toutes si la sélection les exclut toutes). */
fun selected(list: List<BgRef>, excluded: Set<String>): List<BgRef> =
    list.filter { it.key !in excluded }.ifEmpty { list }

/** L'image de la période en cours (change toutes les [intervalMin] minutes). */
fun currentBackground(list: List<BgRef>, intervalMin: Int, nowMs: Long = System.currentTimeMillis()): BgRef? {
    if (list.isEmpty()) return null
    val period = nowMs / (intervalMin * 60_000L)
    return list[(period % list.size).toInt()]
}

/** Décode et recadre en 1920×1080 (centre), avec sous-échantillonnage pour ne jamais charger une photo de 12 Mpx. */
fun decodeBackground(context: Context, ref: BgRef): Bitmap? = runCatching {
    fun bytes(): ByteArray = when (ref) {
        is BgRef.Asset -> context.assets.open(ref.path).use { it.readBytes() }
        is BgRef.Disk -> ref.file.readBytes()
        BgRef.CalDefault -> context.resources.openRawResource(R.drawable.wallpaper_cal).use { it.readBytes() }
    }
    val data = bytes()
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= 1920 && bounds.outHeight / (sample * 2) >= 1080) sample *= 2
    val src = BitmapFactory.decodeByteArray(data, 0, data.size, BitmapFactory.Options().apply {
        inSampleSize = sample; inPreferredConfig = Bitmap.Config.ARGB_8888; inScaled = false
    }) ?: return null
    if (src.width == 1920 && src.height == 1080) return src.copy(Bitmap.Config.ARGB_8888, true)
    val out = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888)
    val scale = maxOf(1920f / src.width, 1080f / src.height)
    val w = (1920 / scale).toInt(); val h = (1080 / scale).toInt()
    val l = (src.width - w) / 2; val t = (src.height - h) / 2
    Canvas(out).drawBitmap(src, Rect(l, t, l + w, t + h), Rect(0, 0, 1920, 1080), Paint(Paint.FILTER_BITMAP_FLAG))
    src.recycle()
    out
}.getOrNull()
