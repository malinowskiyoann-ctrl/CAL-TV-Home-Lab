package fr.geekyoann.tv

// Économiseur d'écran TV Home Lab × CAL (V0.4, branché sur le carrousel de fonds en V0.5.5). Volontairement en Views classiques (pas de Compose) :
// une image fixe + l'heure, mise à jour une fois par minute, décalée de quelques pixels à chaque minute
// pour ne jamais laisser le texte au même endroit. Aucun réseau, aucune animation continue.
// Activation : Paramètres > Préférences de l'appareil > Économiseur d'écran > « TV Home Lab · CAL ».

import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random

class CalDream : DreamService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var block: LinearLayout
    private lateinit var time: TextView
    private lateinit var date: TextView
    private lateinit var image: ImageView
    private var shownKey: String? = null
    // V0.8.4 : image décodée par cette session, libérée à la fermeture (fuite mesurée : ~16 Mo par session gardés en mémoire)
    private var shownBitmap: android.graphics.Bitmap? = null
    private var root: FrameLayout? = null
    // V0.8.2 : décor de saison (couche Compose) et décalage de l'horloge qui va avec
    private val decorLifecycle = DreamLifecycle()
    private var clockBaseY = 0f
    // Décodage des fonds hors du fil principal (une seule image à la fois)
    private val worker = java.util.concurrent.Executors.newSingleThreadExecutor()

    private val tick = object : Runnable {
        override fun run() {
            val now = LocalDateTime.now()
            time.text = now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE))
            date.text = now.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRANCE)).replaceFirstChar { it.titlecase(Locale.FRANCE) }
            // Petit déplacement à chaque minute (anti-marquage), sans animation
            block.translationX = Random.nextInt(-120, 120).toFloat()
            block.translationY = clockBaseY + Random.nextInt(-60, 60).toFloat()
            refreshBackground()
            val delay = 60_000L - (System.currentTimeMillis() % 60_000L)
            handler.postDelayed(this, delay)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        val density = resources.displayMetrics.density
        val root = FrameLayout(this)
        image = ImageView(this).apply {
            setImageResource(R.drawable.wallpaper_cal)
            scaleType = ImageView.ScaleType.CENTER_CROP
            // Assombri : c'est un écran de repos
            setColorFilter(Color.argb(110, 0, 0, 0))
        }
        root.addView(image)
        this.root = root
        // Décor de saison (Noël, Halloween) entre le fond et l'horloge ; rien pour le thème CAL
        val season = currentSeason(this)
        // Apparence Lab : le décor de saison peut être coupé
        if (season != Season.Cal && loadLook(this).dreamDecor) {
            decorLifecycle.start()
            root.setViewTreeLifecycleOwner(decorLifecycle)
            root.setViewTreeSavedStateRegistryOwner(decorLifecycle)
            root.addView(dreamDecorView(this, season), FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            clockBaseY = dreamClockOffsetDp(season) * density
        }
        block = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        // Orbitron (OFL) : même police « HUD » que les titres de l'accueil
        val orbitron = runCatching {
            Typeface.Builder(assets, "fonts/orbitron.ttf").setFontVariationSettings("'wght' 600").build()
        }.getOrDefault(Typeface.create("sans-serif-light", Typeface.NORMAL))
        time = TextView(this).apply {
            setTextColor(Color.parseColor("#F5F7FA"))
            textSize = 84f
            typeface = orbitron
            letterSpacing = 0.06f
        }
        date = TextView(this).apply {
            setTextColor(Color.parseColor("#20DFF2"))
            textSize = 26f
            letterSpacing = 0.12f
        }
        val brand = TextView(this).apply {
            typeface = runCatching { Typeface.Builder(assets, "fonts/orbitron.ttf").setFontVariationSettings("'wght' 500").build() }.getOrNull()
            text = "TV HOME LAB · CAL"
            setTextColor(Color.parseColor("#9AA4B5"))
            textSize = 16f
            letterSpacing = 0.3f
            setPadding(0, (18 * density).toInt(), 0, 0)
        }
        // Chaque ligne centrée sur la largeur du bloc (sinon l'heure, plus étroite, s'aligne à gauche)
        for (v in listOf(time, date, brand)) {
            v.gravity = Gravity.CENTER_HORIZONTAL
            block.addView(v, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        // Plaque HUD derrière le bloc : fond sombre biseauté + liseré cyan, comme les titres de l'accueil
        block.background = HudPlateDrawable(density)
        block.setPadding((44 * density).toInt(), (18 * density).toInt(), (44 * density).toInt(), (22 * density).toInt())
        for (v in listOf(time, date, brand)) v.setShadowLayer(12f * density, 0f, 2f * density, Color.argb(200, 0, 0, 0))
        root.addView(block, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        setContentView(root)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.post(tick)
    }

    /** Suit le carrousel de l'accueil (même source, même rythme, même image au même moment). */
    private fun refreshBackground() {
        val ctx = applicationContext
        worker.execute {
            val settings = loadBgSettings(ctx)
            val ref = themedBackground(currentSeason(ctx), loadLook(ctx))
                ?: currentBackground(selected(listBackgrounds(ctx, settings.source), settings.excluded), settings.intervalMin) ?: BgRef.CalDefault
            if (ref.key == shownKey) return@execute
            val bmp = decodeBackground(ctx, ref) ?: return@execute
            handler.post {
                // Session terminée pendant le décodage : on ne garde rien
                if (this.root == null) { bmp.recycle(); return@post }
                shownKey = ref.key
                image.setImageBitmap(bmp)
                shownBitmap?.recycle()
                shownBitmap = bmp
                // Photos et fonds animés plus chargés : un peu plus sombres que le fond CAL
                image.setColorFilter(Color.argb(if (ref is BgRef.CalDefault) 110 else 140, 0, 0, 0))
            }
        }
    }

    override fun onDetachedFromWindow() {
        worker.shutdownNow()
        handler.removeCallbacksAndMessages(null)
        decorLifecycle.stop()
        // Android garde des références vers la session terminée : on vide la fenêtre et on rend l'image tout de suite
        image.setImageDrawable(null)
        root?.removeAllViews()
        root = null
        shownBitmap?.recycle()
        shownBitmap = null
        super.onDetachedFromWindow()
    }

    override fun onDreamingStopped() {
        handler.removeCallbacksAndMessages(null)
        super.onDreamingStopped()
    }
}

/** Équivalent View de Modifier.hudPlate (Cal.kt) pour l'économiseur. */
private class HudPlateDrawable(private val density: Float) : android.graphics.drawable.Drawable() {
    private val fill = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(170, 9, 11, 16) }
    private val line = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(40, 255, 255, 255); style = android.graphics.Paint.Style.STROKE; strokeWidth = density
    }
    private val accent = android.graphics.Paint().apply { color = Color.parseColor("#20DFF2") }
    override fun draw(canvas: android.graphics.Canvas) {
        val b = bounds; val cut = 16 * density
        val p = android.graphics.Path().apply {
            moveTo(b.left.toFloat(), b.top.toFloat()); lineTo(b.right - cut, b.top.toFloat()); lineTo(b.right.toFloat(), b.top + cut)
            lineTo(b.right.toFloat(), b.bottom.toFloat()); lineTo(b.left + cut, b.bottom.toFloat()); lineTo(b.left.toFloat(), b.bottom - cut); close()
        }
        canvas.drawPath(p, fill); canvas.drawPath(p, line)
        canvas.drawRect(b.left.toFloat(), b.top.toFloat(), b.left + 4 * density, b.bottom - cut, accent)
    }
    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(cf: android.graphics.ColorFilter?) {}
    @Deprecated("Deprecated in Java") override fun getOpacity() = android.graphics.PixelFormat.TRANSLUCENT
}
