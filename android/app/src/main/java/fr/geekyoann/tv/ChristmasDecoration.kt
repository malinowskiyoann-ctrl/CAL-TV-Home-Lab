package fr.geekyoann.tv

import android.animation.ValueAnimator
import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val SnowDurationMs = 9_000L
private const val SnowFrameMs = 67L
private const val SnowflakesPerSide = 7

/** Décor peint dans la réservation fixe existante, sans élément interactif. */
@Composable
internal fun christmasBackdrop(): Modifier {
    val center = painterResource(R.drawable.cal_christmas_decoration)
    val left = painterResource(R.drawable.cal_christmas_left)
    val right = painterResource(R.drawable.cal_christmas_right)
    val snowfall = produceState(0f) {
        if (ValueAnimator.areAnimatorsEnabled()) {
            val start = SystemClock.elapsedRealtime()
            while (value < 1f) {
                delay(SnowFrameMs)
                value = ((SystemClock.elapsedRealtime() - start).toFloat() / SnowDurationMs).coerceAtMost(1f)
            }
        } else {
            value = 1f
        }
    }

    return Modifier.drawWithCache {
        val height = (size.height - 20.dp.toPx()).coerceAtLeast(0f)
        val centerSize = center.fit(minOf(500.dp.toPx(), size.width * 0.55f), height)
        val margin = minOf(22.dp.toPx(), size.width * 0.04f)
        val centerX = (size.width - centerSize.width) / 2f
        val sideWidth = (centerX - margin - 10.dp.toPx()).coerceAtLeast(0f)
        val sideSize = left.fit(minOf(186.dp.toPx(), sideWidth), height)
        val leftX = margin
        val rightX = size.width - margin - sideSize.width
        val sideY = (size.height - sideSize.height) / 2f

        onDrawBehind {
            if (centerSize.width > 0f) {
                drawArtwork(center, centerSize, centerX, (size.height - centerSize.height) / 2f)
            }
            if (sideSize.width > 0f) {
                drawArtwork(left, sideSize, leftX, sideY)
                drawArtwork(right, sideSize, rightX, sideY)
                val progress = snowfall.value
                drawSnow(leftX, sideY, sideSize, progress, phase = 0)
                drawSnow(rightX, sideY, sideSize, progress, phase = 3)
            }
        }
    }
}

private fun Painter.fit(maxWidth: Float, maxHeight: Float): Size {
    val aspect = intrinsicSize.width / intrinsicSize.height
    val width = minOf(maxWidth, maxHeight * aspect)
    return Size(width, width / aspect)
}

private fun DrawScope.drawArtwork(art: Painter, artSize: Size, x: Float, y: Float) {
    translate(x, y) { with(art) { draw(artSize) } }
}

private fun DrawScope.drawSnow(x: Float, y: Float, area: Size, progress: Float, phase: Int) {
    for (index in 0 until SnowflakesPerSide) {
        val seed = index + phase
        val radius = minOf((1.1f + seed % 3 * 0.5f).dp.toPx(), area.width * 0.03f)
        val offsetX = 0.09f + (seed * 29 % 72) / 100f + progress * 0.06f
        val offsetY = 0.08f + (seed * 23 % 51) / 100f + progress * (0.25f + seed % 3 * 0.04f)
        val point = Offset(x + area.width * offsetX, y + area.height * offsetY)
        val frost = Cal.Text.copy(alpha = 0.52f + seed % 3 * 0.15f)
        if (index % 3 == 0) {
            drawLine(frost, point.copy(x = point.x - radius), point.copy(x = point.x + radius), radius * 0.42f)
            drawLine(frost, point.copy(y = point.y - radius), point.copy(y = point.y + radius), radius * 0.42f)
        } else {
            drawCircle(frost, radius, point)
        }
    }
}
