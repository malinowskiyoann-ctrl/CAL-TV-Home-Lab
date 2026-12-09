package fr.geekyoann.tv

import android.animation.ValueAnimator
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val LanternDurationMs = 7_000L

/** Décor peint derrière le contenu de la zone fixe. Aucun nœud de focus supplémentaire. */
@Composable
internal fun halloweenBackdrop(): Modifier {
    val manor = painterResource(R.drawable.halloween_manoir_cal)
    val lanterns = produceState(1f) {
        if (ValueAnimator.areAnimatorsEnabled()) {
            val start = SystemClock.elapsedRealtime()
            value = 0f
            while (value < 1f) {
                delay(67)
                value = ((SystemClock.elapsedRealtime() - start).toFloat() / LanternDurationMs).coerceAtMost(1f)
            }
        }
    }

    return Modifier.drawWithCache {
        val ratio = manor.intrinsicSize.width / manor.intrinsicSize.height
        val width = minOf(760.dp.toPx(), size.width * 0.9f, (size.height - 6.dp.toPx()).coerceAtLeast(0f) * ratio)
        val artwork = Size(width, width / ratio)
        val left = (size.width - artwork.width) / 2f
        val top = (size.height - artwork.height) / 2f
        val unit = minOf(120.dp.toPx(), (left - 40.dp.toPx()).coerceAtLeast(0f)) / 120f
        val ornamentOrigin = Offset(26.dp.toPx(), size.height * 0.72f)
        val stroke = Stroke(width = 1.15.dp.toPx())
        val ironwork = Path().apply {
            moveTo(0f, 0f)
            lineTo(72f * unit, 0f)
            cubicTo(106f * unit, 0f, 104f * unit, -29f * unit, 85f * unit, -26f * unit)
            cubicTo(74f * unit, -24f * unit, 75f * unit, -14f * unit, 87f * unit, -16f * unit)
            moveTo(14f * unit, 7f * unit)
            lineTo(59f * unit, 7f * unit)
        }
        val jewel = Path().apply {
            moveTo(19f * unit, -6f * unit)
            lineTo(24f * unit, 0f)
            lineTo(19f * unit, 6f * unit)
            lineTo(14f * unit, 0f)
            close()
        }
        val edges = listOf(1f, -1f)

        onDrawBehind {
            if (width > 0f) {
                translate(left, top) { with(manor) { draw(artwork) } }
            }
            if (unit > 0.28f) {
                val light = 0.35f + lanterns.value * 0.57f
                for (edge in edges) {
                    scale(edge, 1f, pivot = center) {
                        translate(ornamentOrigin.x, ornamentOrigin.y) {
                            drawPath(ironwork, Cal.TextDim.copy(alpha = 0.62f), style = stroke)
                            drawPath(jewel, Cal.Bg)
                            drawPath(jewel, Cal.Amber.copy(alpha = light), style = stroke)
                            drawCircle(Cal.Amber.copy(alpha = light), 2.dp.toPx(), Offset(87f * unit, -16f * unit))
                        }
                    }
                }
            }
        }
    }
}
