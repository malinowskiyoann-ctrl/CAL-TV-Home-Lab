package fr.geekyoann.tv

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp

internal fun Modifier.halloweenFrame(): Modifier = drawWithCache {
    val inset = 13.dp.toPx()
    val stroke = Stroke(1.dp.toPx())
    val shadow = Stroke(2.8.dp.toPx())
    val frameTop = minOf(132.dp.toPx(), size.width * 0.19f)
    val frameBottom = minOf(35.dp.toPx(), frameTop)
    val frameSide = minOf(47.dp.toPx(), size.height * 0.13f)
    val cut = 8.dp.toPx()
    val top = frameCorner(cut, frameTop, frameSide)
    val bottom = frameCorner(cut, frameBottom, frameSide)
    val web = spiderWeb(16.dp.toPx())
    val insetWeb = Offset(8.dp.toPx(), 8.dp.toPx())
    val signs = listOf(1f, -1f)
    onDrawBehind {
        for (x in signs) {
            for (y in signs) {
                scale(x, y, pivot = center) {
                    translate(inset, inset) {
                        val corner = if (y > 0) top else bottom
                        val end = if (y > 0) frameTop else frameBottom
                        drawPath(corner, Cal.Bg, style = shadow)
                        drawPath(corner, Cal.Amber.copy(alpha = 0.68f), style = stroke)
                        drawCircle(Cal.Amber, 1.65.dp.toPx(), Offset(end, 0f))
                        if (y > 0) {
                            translate(insetWeb.x, insetWeb.y) {
                                drawPath(web, Cal.TextDim.copy(alpha = 0.82f), style = stroke)
                            }
                        }
                    }
                }
            }
        }
    }
}

internal fun Modifier.halloweenFooter(): Modifier {
    if (!SeasonState.isHalloween) return this
    return fillMaxWidth().drawWithCache {
        val wing = minOf(179.dp.toPx(), size.width * 0.24f)
        val stroke = Stroke(1.05.dp.toPx())
        val arch = 8.dp.toPx()
        val midX = size.width / 2f
        val y = size.height * 0.61f
        val rail = Path().apply {
            moveTo(midX - wing, y - arch)
            lineTo(midX - wing + arch, y)
            lineTo(midX - arch * 3f, y)
            lineTo(midX - arch, y - arch)
            lineTo(midX + arch, y - arch)
            lineTo(midX + arch * 3f, y)
            lineTo(midX + wing - arch, y)
            lineTo(midX + wing, y - arch)
        }
        val bat = batMark(23.dp.toPx())
        onDrawBehind {
            drawPath(rail, Cal.Bg, style = Stroke(3.dp.toPx()))
            drawPath(rail, Cal.Amber.copy(alpha = 0.76f), style = stroke)
            translate(midX, y - arch) {
                drawPath(bat, Cal.Bg)
                drawPath(bat, Cal.Accent, style = stroke)
            }
        }
    }
}

internal fun Modifier.halloweenTitleTrim(): Modifier = hauntedTrim {
    val bat = batMark(15.dp.toPx())
    val stroke = Stroke(1.dp.toPx())
    val end = size.width - 15.dp.toPx()
    val raised = 3.dp.toPx()
    val left = end - minOf(68.dp.toPx(), size.width * 0.34f)
    onDrawBehind {
        drawLine(Cal.Amber.copy(alpha = 0.7f), Offset(left, raised), Offset(end, raised), stroke.width)
        translate(end, raised) {
            drawPath(bat, Cal.Bg)
            drawPath(bat, Cal.Accent, style = stroke)
        }
    }
}

internal fun Modifier.halloweenClockTrim(): Modifier = hauntedTrim {
    val mark = pumpkinMark(9.dp.toPx())
    val stroke = Stroke(0.9.dp.toPx())
    onDrawBehind {
        // Citrouille épinglée sur le coin bas gauche du cadre, hors du texte (V0.8.4)
        translate(0f, size.height - 2.dp.toPx()) {
            drawPath(mark, Cal.Bg)
            drawPath(mark, Cal.Amber, style = stroke)
        }
        val edge = size.width - 6.dp.toPx()
        drawLine(Cal.Accent.copy(alpha = 0.8f), Offset(edge - 21.dp.toPx(), 2.dp.toPx()),
            Offset(edge, 2.dp.toPx()), stroke.width)
    }
}

internal fun Modifier.halloweenNavTrim(tab: NavTab): Modifier = hauntedTrim {
    val mark = pumpkinMark(6.dp.toPx())
    val y = size.height - 2.dp.toPx()
    val x = 19.dp.toPx()
    val stroke = Stroke(0.85.dp.toPx())
    onDrawBehind {
        if (tab == NavTab.Home) {
            translate(x, y) { drawPath(mark, Cal.Amber, style = stroke) }
        } else {
            drawLine(Cal.TextDim.copy(alpha = 0.66f), Offset(x - 5.dp.toPx(), y),
                Offset(x + 5.dp.toPx(), y), stroke.width)
            drawCircle(Cal.Amber, 1.25.dp.toPx(), Offset(x, y))
        }
    }
}

/** Une chauve-souris et un liseré restent dans la marge verticale de la liste d'applications. */
internal fun Modifier.halloweenTileTrim(): Modifier = hauntedTrim {
    val bat = batMark(17.dp.toPx())
    val stroke = Stroke(1.15.dp.toPx())
    val y = size.height + 6.dp.toPx()
    onDrawBehind {
        translate(size.width - 18.dp.toPx(), -7.dp.toPx()) {
            drawPath(bat, Cal.Bg)
            drawPath(bat, Cal.Accent, style = stroke)
        }
        val start = Offset(20.dp.toPx(), y)
        drawLine(Cal.Amber.copy(alpha = 0.74f), start, Offset(44.dp.toPx(), y), stroke.width)
        drawCircle(Cal.Amber, 1.45.dp.toPx(), start)
    }
}

private fun Modifier.hauntedTrim(draw: androidx.compose.ui.draw.CacheDrawScope.() -> androidx.compose.ui.draw.DrawResult): Modifier =
    if (SeasonState.isHalloween) drawWithCache(draw) else this

private fun frameCorner(cut: Float, width: Float, height: Float): Path = Path().apply {
    moveTo(0f, height)
    lineTo(0f, cut)
    lineTo(cut, 0f)
    lineTo(width, 0f)
}

private fun spiderWeb(radius: Float): Path = Path().apply {
    moveTo(radius, 0f)
    lineTo(0f, 0f)
    lineTo(0f, radius)
    moveTo(0f, 0f)
    lineTo(radius * 0.78f, radius * 0.78f)
    for (fraction in listOf(0.42f, 0.69f, 1f)) {
        val arc = radius * fraction
        moveTo(arc, 0f)
        quadraticTo(arc * 0.79f, arc * 0.25f, arc * 0.78f, arc * 0.78f)
        quadraticTo(arc * 0.25f, arc * 0.79f, 0f, arc)
    }
}

private fun batMark(width: Float): Path = Path().apply {
    val u = width / 24f
    moveTo(-12f * u, -1f * u)
    quadraticTo(-8f * u, -5f * u, -3f * u, -2f * u)
    lineTo(-2f * u, -5f * u)
    lineTo(0f, -3f * u)
    lineTo(2f * u, -5f * u)
    lineTo(3f * u, -2f * u)
    quadraticTo(8f * u, -5f * u, 12f * u, -1f * u)
    quadraticTo(7f * u, -1f * u, 6f * u, 3f * u)
    quadraticTo(3f * u, 1f * u, 0f, 5f * u)
    quadraticTo(-3f * u, 1f * u, -6f * u, 3f * u)
    quadraticTo(-7f * u, -1f * u, -12f * u, -1f * u)
    close()
}

private fun pumpkinMark(width: Float): Path = Path().apply {
    val u = width / 12f
    moveTo(0f, -2f * u)
    cubicTo(-8f * u, -7f * u, -8f * u, 6f * u, 0f, 4f * u)
    cubicTo(8f * u, 6f * u, 8f * u, -7f * u, 0f, -2f * u)
    close()
    moveTo(0f, -3f * u)
    lineTo(1f * u, -5f * u)
}
