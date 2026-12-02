package fr.geekyoann.tv

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

class Wallpaper(val key: String, val image: ImageBitmap, val frosted: ImageBitmap)

// ~8 MB decoded; only held while the home screen is visible
private const val CACHE_KEEP = 6

private fun cacheFile(context: Context, ref: BgRef): java.io.File {
    val stamp = (ref as? BgRef.Disk)?.file?.lastModified() ?: 0L
    val name = Integer.toHexString((ref.key + stamp).hashCode())
    return java.io.File(context.cacheDir, "wall_$name.jpg")
}

/** Dernier fond affiché (pour démarrer sans écran noir pendant que la liste des fonds se calcule). */
fun lastBackgroundRef(context: Context): BgRef {
    val key = context.getSharedPreferences("geekyoann", Context.MODE_PRIVATE).getString("last_bg", null) ?: return BgRef.CalDefault
    return when {
        key.startsWith("asset:") -> BgRef.Asset(key.removePrefix("asset:"))
        key.startsWith("file:") -> BgRef.Disk(java.io.File(key.removePrefix("file:")))
        else -> BgRef.CalDefault
    }
}

/** Comme [loadWallpaper], mais relit le fond déjà préparé s'il est en cache. */
fun loadWallpaperCached(context: Context, ref: BgRef): Wallpaper? {
    val f = cacheFile(context, ref)
    val w = if (f.exists()) {
        runCatching {
            val bmp = BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })!!
            // Le flou du « verre » est calculé depuis l'image déjà voilée (160 px de large : quelques ms)
            Wallpaper(ref.key, bmp.asImageBitmap(), frostedWallpaper(bmp) { _, _ -> 0f })
        }.getOrNull()
    } else null
    val result = w ?: loadWallpaper(context, ref, saveTo = f)
    if (result != null) context.getSharedPreferences("geekyoann", Context.MODE_PRIVATE).edit().putString("last_bg", ref.key).apply()
    return result
}

fun loadWallpaper(context: Context, ref: BgRef, saveTo: java.io.File? = null): Wallpaper? {
    val bitmap = decodeBackground(context, ref) ?: return null
    val frosted = frostedWallpaper(bitmap, ::scrimAlpha)
    // TV Home Lab : le voile de lisibilité est « cuit » une fois dans l'image, au lieu de 3 dégradés plein écran
    // redessinés à chaque image (le Mali-470 est limité en remplissage)
    val baked = bakeScrim(bitmap)
    // Fonds photo/animés (très chargés) : voile renforcé, cuit une fois → lisibilité sans coût de rendu
    if (ref !is BgRef.CalDefault && !(ref is BgRef.Asset && ref.path.contains("neon_"))) bakeDenseScrim(baked)
    if (saveTo != null) runCatching {
        saveTo.outputStream().use { baked.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        // On ne garde que les derniers fonds préparés
        saveTo.parentFile?.listFiles { f -> f.name.startsWith("wall_") }?.sortedByDescending { it.lastModified() }
            ?.drop(CACHE_KEEP)?.forEach { it.delete() }
    }
    return Wallpaper(ref.key, baked.asImageBitmap(), frosted)
}

private fun bakeDenseScrim(out: Bitmap) {
    val canvas = android.graphics.Canvas(out)
    val w = out.width.toFloat()
    val h = out.height.toFloat()
    fun black(a: Float) = android.graphics.Color.argb((a * 255).toInt(), 0, 0, 0)
    canvas.drawColor(black(0.28f))
    val paint = android.graphics.Paint()
    // Zone des widgets et des rangées (moitié basse)
    paint.shader = android.graphics.LinearGradient(0f, h * 0.45f, 0f, h, black(0f), black(0.55f), android.graphics.Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, h, paint)
    // En-tête et titre (haut gauche)
    paint.shader = android.graphics.LinearGradient(0f, 0f, 0f, h * 0.30f, black(0.35f), black(0f), android.graphics.Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, h, paint)
}

private fun bakeScrim(source: Bitmap): Bitmap {
    val out = if (source.isMutable) source else source.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = android.graphics.Canvas(out)
    val w = out.width.toFloat()
    val h = out.height.toFloat()
    val paint = android.graphics.Paint()
    fun black(a: Float) = android.graphics.Color.argb((a * 255).toInt(), 0, 0, 0)
    paint.shader = android.graphics.LinearGradient(0f, 0f, w * SCRIM_LEFT_END, 0f, black(SCRIM_LEFT), black(0f), android.graphics.Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, h, paint)
    paint.shader = android.graphics.LinearGradient(0f, h * SCRIM_BOTTOM_START, 0f, h, black(0f), black(SCRIM_BOTTOM), android.graphics.Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, h, paint)
    paint.shader = android.graphics.LinearGradient(0f, 0f, 0f, h * SCRIM_TOP_END, black(SCRIM_TOP), black(0f), android.graphics.Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, w, h, paint)
    return out
}

// The darkening drawn over the wallpaper so text stays readable, as an alpha at a point (fractions of the screen):
// the left side behind the hero text, the bottom behind the shelves and a little at the top behind the header.
// WallpaperScrim draws the same thing with gradients; keep the two in sync.
private const val SCRIM_LEFT = 0.35f
private const val SCRIM_LEFT_END = 0.6f
private const val SCRIM_BOTTOM = 0.5f
private const val SCRIM_BOTTOM_START = 0.38f
private const val SCRIM_TOP = 0.3f
private const val SCRIM_TOP_END = 0.22f

fun scrimAlpha(x: Float, y: Float): Float {
    val left = SCRIM_LEFT * (1f - x / SCRIM_LEFT_END).coerceIn(0f, 1f)
    val bottom = SCRIM_BOTTOM * ((y - SCRIM_BOTTOM_START) / (1f - SCRIM_BOTTOM_START)).coerceIn(0f, 1f)
    val top = SCRIM_TOP * (1f - y / SCRIM_TOP_END).coerceIn(0f, 1f)
    return 1f - (1f - left) * (1f - bottom) * (1f - top)
}

// Slow drift, off: the image is drawn larger and wanders inside that margin on two unrelated periods. Off because
// sub-pixel steps make detailed photos (stars, snow, ripples) shimmer, and the enlargement softens them; still and
// 1:1 is sharper and draws nothing while idle. DRIFT = true brings it back.
private const val DRIFT = false
private const val DRIFT_SCALE = 1.08f
private const val DRIFT_X = 0.035f
private const val DRIFT_Y = 0.03f
private const val DRIFT_PERIOD_X_S = 240f
private const val DRIFT_PERIOD_Y_S = 170f
private const val DRIFT_TICK_MS = 250L

/** Seconds since the home screen came up, ticking only while it is visible (and only if [DRIFT] is on). */
@Composable
fun rememberDriftClock(visible: Boolean): State<Float> = produceState(0f, visible) {
    val start = System.nanoTime()
    while (DRIFT && visible) {
        value = (System.nanoTime() - start) / 1e9f
        delay(DRIFT_TICK_MS)
    }
}

// Where the wallpaper sits on a screen of this size at time t. Glass uses it to line its blur up.
fun wallpaperBounds(screen: Size, t: Float): Rect {
    if (!DRIFT) return Rect(0f, 0f, screen.width, screen.height)
    val w = screen.width * DRIFT_SCALE
    val h = screen.height * DRIFT_SCALE
    val dx = screen.width * DRIFT_X * sin(2 * PI.toFloat() * t / DRIFT_PERIOD_X_S)
    val dy = screen.height * DRIFT_Y * sin(2 * PI.toFloat() * t / DRIFT_PERIOD_Y_S + 1f)
    val left = (screen.width - w) / 2 + dx
    val top = (screen.height - h) / 2 + dy
    return Rect(left, top, left + w, top + h)
}

/**
 * Full-screen wallpaper that crossfades when the part of the day changes and drifts slowly.
 * [dim] darkens it further (scrolling down the page). Draw-phase only: the drift never recomposes anything.
 */
@Composable
fun LivingWallpaper(wallpaper: Wallpaper?, clock: State<Float>, dim: () -> Float) {
    Crossfade(wallpaper, animationSpec = tween(1500), label = "wallpaper") { shown ->
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    if (shown == null) return@drawBehind
                    val bounds = wallpaperBounds(size, clock.value)
                    drawImage(
                        shown.image,
                        dstOffset = IntOffset(bounds.left.roundToInt(), bounds.top.roundToInt()),
                        dstSize = IntSize(bounds.width.roundToInt(), bounds.height.roundToInt()),
                        filterQuality = FilterQuality.Low,
                    )
                    val extra = dim()
                    if (extra > 0f) drawRect(Color.Black.copy(alpha = extra))
                }
        )
    }
}
