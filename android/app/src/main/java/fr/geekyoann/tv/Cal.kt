package fr.geekyoann.tv

// Identité TV Home Lab × CAL (V0.2) : couleurs, logo, en-tête, profils.
// Règles de perf (shared/reports/PERF_V0.1.md) : aucun flou ni halo calculé, petites surfaces seulement,
// pas d'animation de dégradé. Tout est vectoriel et dessiné une fois par image au plus.

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// ---------- Palette (design/design-system/DESIGN_SYSTEM.md) ----------
object Cal {
    val Bg = Color(0xFF090B10)
    val Surface = Color(0xFF171D28)
    val SurfaceHi = Color(0xFF212A3A)
    val Nexus = Color(0xFF20DFF2)
    val Accent = Color(0xFFD83BE0)
    val Amber = Color(0xFFFFAD42)
    val Emerald = Color(0xFF34E89E)
    val Text = Color(0xFFF5F7FA)
    val TextDim = Color(0xFF9AA4B5)
    val Line = Color(0x24FFFFFF)
}

/** Couleur de focus courante (accent CAL). */
val LocalAccent = compositionLocalOf { Cal.Accent }

// ---------- Logo CAL (hexagone + nœuds), original ----------
@Composable
fun CalLogo(modifier: Modifier = Modifier, color: Color = Cal.Accent, accent: Color = Cal.Nexus) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2 * 0.92f
        val hex = Path().apply {
            for (k in 0 until 6) {
                val a = Math.toRadians((60.0 * k) - 90.0)
                val p = Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat())
                if (k == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
            }
            close()
        }
        drawPath(hex, color, style = Stroke(width = r * 0.13f))
        drawNodes(c, r * 0.48f, accent, r * 0.09f)
    }
}

/**
 * Icône « Labs » (V0.8), d'après le croquis de Yoann : hexagone ouvert à droite (le C de CAL)
 * et L de connexions (trois nœuds reliés), référence à son assistant multi-personnalités CAL.
 * Même géométrie que design/logo/labs_icone.svg.
 */
@Composable
fun LabsIcon(modifier: Modifier = Modifier, color: Color = Cal.Nexus, accent: Color = Cal.Accent) {
    Canvas(modifier) {
        val c = Offset(size.width / 2, size.height / 2)
        val r = size.minDimension / 2 * 0.9f
        val stroke = r * 0.14f
        // Sommets d'un hexagone à côtés horizontaux : 0 droite, 1 bas-droite, 2 bas-gauche, 3 gauche, 4 haut-gauche, 5 haut-droite
        val h = (0 until 6).map { k ->
            val a = Math.toRadians(60.0 * k)
            Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat())
        }
        val openEnd = Offset(h[5].x + (h[0].x - h[5].x) * 0.55f, h[5].y + (h[0].y - h[5].y) * 0.55f)
        val hex = Path().apply {
            moveTo(h[1].x, h[1].y)
            for (k in 2..5) lineTo(h[k].x, h[k].y)
            lineTo(openEnd.x, openEnd.y)
        }
        drawPath(hex, color, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val top = Offset(c.x - r * 0.38f, c.y - r * 0.52f)
        val corner = Offset(c.x - r * 0.38f, c.y + r * 0.42f)
        val foot = Offset(c.x + r * 0.20f, c.y + r * 0.42f)
        val l = Path().apply { moveTo(top.x, top.y); lineTo(corner.x, corner.y); lineTo(foot.x, foot.y) }
        drawPath(l, accent, style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        for (p in listOf(top, corner, foot)) drawCircle(accent, radius = stroke * 0.9f, center = p)
    }
}

private fun DrawScope.drawNodes(c: Offset, r: Float, color: Color, stroke: Float) {
    val pts = (0 until 3).map { k ->
        val a = Math.toRadians(120.0 * k - 90.0)
        Offset(c.x + r * cos(a).toFloat(), c.y + r * sin(a).toFloat())
    }
    for (p in pts) drawLine(color, c, p, strokeWidth = stroke, cap = StrokeCap.Round)
    for (p in pts) drawCircle(color, radius = stroke * 1.6f, center = p)
    drawCircle(color, radius = stroke * 1.2f, center = c)
}

/**
 * Plaque HUD : petit fond sombre à coins biseautés + liseré d'accent à gauche, derrière un titre.
 * Petite surface remplie (règle perf n°5 respectée) : la lisibilité ne dépend plus du fond d'écran.
 */
fun Modifier.hudPlate(accent: Color, alpha: Float = 0.78f): Modifier = this.drawBehind {
    val cut = 9.dp.toPx()
    val p = Path().apply {
        moveTo(0f, 0f); lineTo(size.width - cut, 0f); lineTo(size.width, cut)
        lineTo(size.width, size.height); lineTo(cut, size.height); lineTo(0f, size.height - cut); close()
    }
    drawPath(p, Cal.Bg.copy(alpha = alpha))
    drawPath(p, Color.White.copy(alpha = 0.10f), style = Stroke(1.dp.toPx()))
    drawRect(accent, size = Size(3.dp.toPx(), size.height - cut))
}

/** Titre en Orbitron posé sur une plaque HUD. */
@Composable
fun HudTitle(text: String, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.TextUnit = 20.sp) {
    val accent = LocalAccent.current
    Box(modifier) {
        Text(
            text.uppercase(Locale.FRANCE), color = Cal.Text, fontSize = size, fontFamily = UiTitle,
            fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, maxLines = 1,
            modifier = Modifier.hudPlate(accent).padding(start = 16.dp, end = 18.dp, top = 6.dp, bottom = 6.dp),
        )
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    val accent = LocalAccent.current
    // V0.7 : plus de « /// » ni d'icône, juste la plaque HUD et le titre
    Text(text.uppercase(Locale.FRANCE), color = Cal.Text, fontSize = 14.sp, fontFamily = UiTitle,
        fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp,
        modifier = modifier.hudPlate(accent).padding(start = 16.dp, end = 16.dp, top = 5.dp, bottom = 5.dp))
}

