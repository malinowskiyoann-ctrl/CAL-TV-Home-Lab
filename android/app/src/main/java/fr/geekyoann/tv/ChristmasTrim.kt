package fr.geekyoann.tv

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.dp

/** Un cadre ajouré, derrière l'accueil. Les angles ne couvrent que les marges physiques. */
internal fun Modifier.christmasFrame(): Modifier = drawWithCache {
    val inset = 13.dp.toPx()
    val stroke = 1.dp.toPx()
    val bend = 10.dp.toPx()
    val topWidth = minOf(146.dp.toPx(), size.width * 0.21f)
    val sideHeight = minOf(49.dp.toPx(), size.height * 0.15f)
    val upperEdge = trimCorner(inset, bend, topWidth, sideHeight)
    val lowerWidth = minOf(36.dp.toPx(), topWidth)
    val lowerEdge = trimCorner(inset, bend, lowerWidth, sideHeight)
    val metal = Cal.Nexus.copy(alpha = 0.66f)
    val frost = Cal.Text.copy(alpha = 0.8f)
    val outline = Stroke(stroke)
    val shadow = Stroke(stroke * 3f)
    val corners = listOf(1f, -1f)
    onDrawBehind {
        for (x in corners) {
            for (y in corners) {
                scale(x, y, pivot = center) {
                    val edge = if (y > 0) upperEdge else lowerEdge
                    val width = if (y > 0) topWidth else lowerWidth
                    val spacing = if (y > 0) 12.dp.toPx() else 7.dp.toPx()
                    drawPath(edge, Cal.Bg.copy(alpha = 0.85f), style = shadow)
                    drawPath(edge, metal, style = outline)
                    drawLine(frost, Offset(inset, inset + bend), Offset(inset + bend, inset), stroke)
                    for (index in 1..3) {
                        val bulb = Offset(inset + width - (index - 1) * spacing, inset)
                        drawCircle(Cal.Bg, 3.dp.toPx(), bulb)
                        drawCircle(if (index == 2) Cal.Emerald else Cal.Amber, 1.65.dp.toPx(), bulb)
                    }
                }
            }
        }
    }
}

private fun trimCorner(inset: Float, bend: Float, width: Float, height: Float): Path =
    Path().apply {
        moveTo(inset, inset + height)
        lineTo(inset, inset + bend)
        lineTo(inset + bend, inset)
        lineTo(inset + width, inset)
    }

/** Le fleuron du bas occupe l'espace déjà réservé après la dernière rangée. */
internal fun Modifier.christmasFooter(): Modifier {
    if (!SeasonState.isChristmas) return this
    return fillMaxWidth().drawWithCache {
        val stroke = 1.dp.toPx()
        val metal = Cal.Nexus.copy(alpha = 0.66f)
        val frost = Cal.Text.copy(alpha = 0.8f)
        val outline = Stroke(stroke)
        val shadow = Stroke(stroke * 3f)
        val sides = listOf(-1f, 1f)
        val midX = size.width / 2f
        val bottom = size.height * 0.57f
        val wing = minOf(196.dp.toPx(), size.width * 0.26f)
        val crestWidth = 19.dp.toPx()
        val crestRise = 7.dp.toPx()
        val left = midX - wing
        val right = midX + wing
        val rail = Path().apply {
            moveTo(left, bottom - crestRise)
            lineTo(left + crestRise, bottom)
            lineTo(midX - crestWidth, bottom)
            lineTo(midX - crestWidth / 2f, bottom - crestRise)
            lineTo(midX + crestWidth / 2f, bottom - crestRise)
            lineTo(midX + crestWidth, bottom)
            lineTo(right - crestRise, bottom)
            lineTo(right, bottom - crestRise)
        }
        val crest = Offset(midX, bottom - crestRise)
        onDrawBehind {
            drawPath(rail, Cal.Bg.copy(alpha = 0.9f), style = shadow)
            drawPath(rail, metal, style = outline)
            drawCircle(Cal.Bg, 7.dp.toPx(), crest)
            frostStar(crest, 5.dp.toPx(), frost, stroke)
            for (direction in sides) {
                val bead = Offset(midX + direction * crestWidth * 1.65f, bottom)
                drawCircle(Cal.Bg, 3.dp.toPx(), bead)
                drawCircle(Cal.Amber, 1.65.dp.toPx(), bead)
            }
        }
    }
}

internal fun Modifier.christmasTitleTrim(): Modifier = christmasTrim {
    val end = size.width - 15.dp.toPx()
    val length = minOf(68.dp.toPx(), size.width * 0.35f)
    val high = 2.dp.toPx()
    val stroke = 1.dp.toPx()
    drawLine(Cal.Text.copy(alpha = 0.66f), Offset(end - length, high), Offset(end, high), stroke, StrokeCap.Round)
    drawCircle(Cal.Emerald, 1.7.dp.toPx(), Offset(end - 26.dp.toPx(), high))
    drawCircle(Cal.Amber, 2.dp.toPx(), Offset(end, high))
    drawLine(Cal.Nexus.copy(alpha = 0.8f), Offset(10.dp.toPx(), size.height - high),
        Offset(57.dp.toPx(), size.height - high), stroke, StrokeCap.Round)
}

internal fun Modifier.christmasClockTrim(): Modifier = christmasTrim {
    val inset = 7.dp.toPx()
    val stroke = 1.dp.toPx()
    // Étoile épinglée sur le coin bas gauche du cadre (V0.8.4) : à l'intérieur, elle chevauchait la date
    frostStar(Offset(0f, size.height), 4.2.dp.toPx(), Cal.Text, stroke)
    val end = size.width - inset
    drawLine(Cal.Amber, Offset(end - 23.dp.toPx(), 2.dp.toPx()), Offset(end, 2.dp.toPx()), stroke)
    drawCircle(Cal.Amber, 1.8.dp.toPx(), Offset(end, 2.dp.toPx()))
}

internal fun Modifier.christmasNavTrim(tab: NavTab): Modifier = christmasTrim {
    val point = Offset(18.dp.toPx(), size.height - 2.dp.toPx())
    val stroke = 1.dp.toPx()
    val length = 8.dp.toPx()
    drawLine(Cal.Text.copy(alpha = 0.72f), point.copy(x = point.x - length / 2),
        point.copy(x = point.x + length / 2), stroke, StrokeCap.Round)
    val color = when (tab) {
        NavTab.Home, NavTab.Settings -> Cal.Amber
        NavTab.Apps -> Cal.Emerald
        NavTab.Inputs -> Cal.Nexus
    }
    drawCircle(color, 1.4.dp.toPx(), point)
}

/** Les repères sont dans la marge verticale de la rangée, à l'extérieur de la bannière. */
internal fun Modifier.christmasTileTrim(): Modifier = christmasTrim {
    val crown = Offset(size.width - 17.dp.toPx(), -6.dp.toPx())
    val stroke = 1.dp.toPx()
    val distance = 7.dp.toPx()
    drawLine(Cal.Emerald, crown.copy(x = crown.x - distance), crown.copy(x = crown.x + distance), stroke, StrokeCap.Round)
    drawCircle(Cal.Bg, 3.2.dp.toPx(), crown)
    frostStar(crown, 3.8.dp.toPx(), Cal.Amber, stroke)

    val x = 20.dp.toPx()
    val y = size.height + 6.dp.toPx()
    drawLine(Cal.Text.copy(alpha = 0.72f), Offset(x, y), Offset(x + 24.dp.toPx(), y), stroke, StrokeCap.Round)
    drawCircle(Cal.Nexus, 1.4.dp.toPx(), Offset(x, y))
}

private fun Modifier.christmasTrim(draw: DrawScope.() -> Unit): Modifier =
    if (SeasonState.isChristmas) drawBehind(draw) else this

private fun DrawScope.frostStar(point: Offset, radius: Float, color: Color, stroke: Float) {
    val branch = radius * 0.69f
    drawLine(color, Offset(point.x, point.y - radius), Offset(point.x, point.y + radius), stroke, StrokeCap.Round)
    drawLine(color, Offset(point.x - radius, point.y), Offset(point.x + radius, point.y), stroke, StrokeCap.Round)
    drawLine(color, Offset(point.x - branch, point.y - branch), Offset(point.x + branch, point.y + branch), stroke, StrokeCap.Round)
    drawLine(color, Offset(point.x - branch, point.y + branch), Offset(point.x + branch, point.y - branch), stroke, StrokeCap.Round)
}
