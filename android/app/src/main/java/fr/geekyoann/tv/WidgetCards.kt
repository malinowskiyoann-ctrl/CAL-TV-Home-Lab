package fr.geekyoann.tv

// V0.3 « Accueil famille » : zone FIXE (en-tête + navigation + titre) et cartes de widgets.
// Règles perf (PERF_V0.1.md) : panneaux remplis (pas de clip non rectangulaire, pas de flou), petites images.

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

val WidgetHeight = 132.dp
private val CardShape = RoundedCornerShape(14.dp)

// ---------- Zone fixe : en-tête avec navigation ----------
enum class NavTab(val label: String, val icon: Int) {
    Home("Accueil", R.drawable.tb_home),
    Apps("Applis", R.drawable.tb_apps),
    Inputs("Entrées", R.drawable.tb_device_tv),
    Settings("Paramètres", R.drawable.tb_settings),
}

@Composable
fun FixedHeader(now: LocalDateTime, online: Boolean, onTab: (NavTab) -> Unit, modifier: Modifier = Modifier, onSearch: (() -> Unit)? = null) {
    val accent = LocalAccent.current
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LabsIcon(Modifier.size(36.dp), color = accent)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.hudPlate(accent).christmasTitleTrim().halloweenTitleTrim().padding(start = 14.dp, end = 16.dp, top = 5.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TV HOME LAB", color = Cal.Text, fontSize = 17.sp, fontFamily = UiTitle, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                Text(" · ", color = Cal.TextDim, fontSize = 16.sp)
                Text("CAL", color = accent, fontSize = 17.sp, fontFamily = UiTitle, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
            Text("ANDROID TV · FAMILLE", color = Cal.TextDim, fontSize = 10.sp, letterSpacing = 3.sp)
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (tab in NavTab.entries) NavPill(tab, onClick = { onTab(tab) })
            if (onSearch != null) {
                SearchPill(onSearch)
            }
        }
        Spacer(Modifier.weight(1f))
        Icon(painterResource(if (online) R.drawable.tb_wifi else R.drawable.tb_wifi_off), contentDescription = null,
            tint = if (online) Cal.Text else Cal.TextDim, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        // Petit panneau sombre derrière l'heure : la barre néon du fond passe dessous (forme remplie, pas de clip)
        Column(
            Modifier
                // Largeur fixe et texte centré : la mesure intrinsèque d'Orbitron (police variable) sous-estimait
                // la largeur réelle des chiffres, et le dernier chiffre débordait du panneau (V0.7)
                // V0.8.4 : heure ramenée à 20 sp (≈ 91 dp mesurés à l'écran) → 16 dp de marge de chaque côté ;
                // les décors de saison sont épinglés sur le coin bas gauche, hors du texte
                .width(124.dp)
                .drawBehind {
                    val cut = 8.dp.toPx()
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cut, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height - cut)
                        lineTo(size.width - cut, size.height); lineTo(0f, size.height); lineTo(0f, cut); close()
                    }
                    drawPath(p, Cal.Bg.copy(alpha = 0.85f))
                    drawPath(p, Cal.Line, style = Stroke(1.dp.toPx()))
                }
                .christmasClockTrim()
                .halloweenClockTrim()
                .padding(top = 6.dp, bottom = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.FRANCE)), color = Cal.Text, fontSize = 20.sp,
                fontFamily = UiTitle, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, letterSpacing = 1.sp)
            Spacer(Modifier.height(2.dp))
            // Même style que « ANDROID TV · FAMILLE » : petites capitales espacées, jour en couleur d'accent
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(now.format(DateTimeFormatter.ofPattern("EEE", Locale.FRANCE)).trimEnd('.').uppercase(Locale.FRANCE),
                    color = accent, fontSize = 10.sp, letterSpacing = 1.5.sp, maxLines = 1, softWrap = false)
                Text(" · ", color = Cal.TextDim, fontSize = 10.sp)
                Text(now.format(DateTimeFormatter.ofPattern("d MMM", Locale.FRANCE)).trimEnd('.').uppercase(Locale.FRANCE),
                    color = Cal.TextDim, fontSize = 10.sp, letterSpacing = 1.5.sp, maxLines = 1, softWrap = false)
            }
        }
    }
}

@Composable
private fun NavPill(tab: NavTab, onClick: () -> Unit) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(50)
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = accent.copy(alpha = 0.18f),
            contentColor = Cal.Text, focusedContentColor = Cal.Text,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(2.dp, accent), shape = shape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
    ) {
        // 8 dp (au lieu de 11) : place pour la loupe de recherche sans pousser l'heure hors de l'écran
        Row(Modifier.christmasNavTrim(tab).halloweenNavTrim(tab).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(tab.icon), contentDescription = null, tint = Cal.Text, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(tab.label, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
        }
    }
}

// ---------- Cartes de widgets ----------
/** Panneau de widget focalisable : fond graphite translucide, contour fin, accent au focus. */
@Composable
fun WidgetCard(
    width: Dp,
    title: String,
    icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val accent = LocalAccent.current
    Surface(
        onClick = onClick,
        modifier = modifier.size(width, WidgetHeight),
        shape = ClickableSurfaceDefaults.shape(CardShape),
        colors = ClickableSurfaceDefaults.colors(
            // Pas de remplissage au repos : sur le Mali-470 (sans élimination des pixels cachés), chaque panneau
            // translucide ajoute une couche complète à dessiner. Contour seul, fond seulement au focus.
            containerColor = Color.Transparent,
            focusedContainerColor = Cal.SurfaceHi.copy(alpha = 0.92f),
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, Cal.Line), shape = CardShape),
            focusedBorder = Border(BorderStroke(3.dp, accent), shape = CardShape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painterResource(icon), contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(title, color = Cal.Text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(painterResource(R.drawable.tb_chevron_right), contentDescription = null, tint = Cal.TextDim, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun WeatherContent(w: Weather?, failed: Boolean) {
    if (w == null) {
        Text(if (failed) "Météo indisponible (réseau)" else "Chargement…", color = Cal.TextDim, fontSize = 14.sp)
        return
    }
    Box(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(w.icon), contentDescription = null, tint = Cal.Amber, modifier = Modifier.size(38.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("${w.temp} °C", color = Cal.Text, fontSize = 26.sp, fontFamily = UiDisplay, fontWeight = FontWeight.SemiBold)
                Text(w.label, color = Cal.Text, fontSize = 12.sp)
                Text("↑ ${w.max} °C   ↓ ${w.min} °C   ·  $WEATHER_CITY", color = Cal.TextDim, fontSize = 10.sp)
            }
        }
        // Attribution demandée par la licence CC BY 4.0 des données Open-Meteo : discrète, style HUD CAL
        Text(
            "OPEN-METEO.COM", color = Cal.TextDim.copy(alpha = 0.7f), fontSize = 8.sp, fontFamily = UiTitle,
            letterSpacing = 1.sp, maxLines = 1, modifier = Modifier.align(Alignment.BottomEnd),
        )
    }
}

private val DAY_FR = DateTimeFormatter.ofPattern("EEE HH'h'mm", Locale.FRANCE)

@Composable
fun AnimeContent(list: List<AnimeEpisode>?, failed: Boolean, onPick: ((AnimeEpisode) -> Unit)? = null) {
    if (list.isNullOrEmpty()) {
        Text(if (failed) "Programme indisponible (réseau)" else if (list == null) "Chargement…" else "Aucun épisode trouvé cette semaine",
            color = Cal.TextDim, fontSize = 14.sp)
        return
    }
    // Au plus 8 épisodes : avec toute la semaine (20+), il fallait 20 appuis sur ▶ pour atteindre la carte suivante (TV, 0.8.5)
    PickRow(list, if (onPick == null) 4 else minOf(list.size, 8), onPick, spacing = 8.dp) { ep ->
            Column(Modifier.width(60.dp)) {
                Box(Modifier.size(60.dp, 52.dp).drawBehind { drawRoundRect(Cal.SurfaceHi, cornerRadius = CornerRadius(12f)) }) {
                    ep.cover?.let { Image(it, contentDescription = ep.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                }
                Spacer(Modifier.height(4.dp))
                Text(ep.title, color = Cal.Text, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val at = LocalDateTime.ofInstant(Instant.ofEpochSecond(ep.airingAt), ZoneId.systemDefault())
                Text("Ép. ${ep.episode} · ${at.format(DAY_FR)}", color = Cal.TextDim, fontSize = 9.sp, maxLines = 1)
            }
    }
}

/** Mini-tuiles d'applis (récents) ou d'entrées : icône/bannière + libellé. */
@Composable
fun MiniTiles(items: List<TvApp>, empty: String, onPick: ((TvApp) -> Unit)? = null) {
    if (items.isEmpty()) {
        Text(empty, color = Cal.TextDim, fontSize = 13.sp)
        return
    }
    PickRow(items, if (onPick == null) 4 else items.size, onPick, spacing = 10.dp) { app ->
            Column(Modifier.width(60.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(60.dp, 34.dp).drawBehind {
                        drawRoundRect(Cal.SurfaceHi, cornerRadius = CornerRadius(10f))
                        drawRoundRect(Cal.Line, cornerRadius = CornerRadius(10f), style = Stroke(1f))
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(app.image, contentDescription = app.label,
                        contentScale = if (app.hasBanner) ContentScale.Crop else ContentScale.Fit,
                        modifier = if (app.hasBanner) Modifier.fillMaxSize() else Modifier.size(26.dp))
                }
                Spacer(Modifier.height(5.dp))
                Text(app.label, color = Cal.Text, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                app.detail?.let { Text(it, color = Cal.TextDim, fontSize = 9.sp, maxLines = 1) }
            }
    }
}

@Composable
fun ContinueContent(items: List<WatchNextItem>?, granted: Boolean, onPick: ((WatchNextItem) -> Unit)? = null) {
    when {
        !granted -> {
            Text("Appuie sur OK pour autoriser la lecture des programmes en cours (fenêtre Android).", color = Cal.TextDim, fontSize = 13.sp)
            return
        }
        items == null -> { Text("Chargement…", color = Cal.TextDim, fontSize = 14.sp); return }
        items.isEmpty() -> {
            Text("Aucune appli ne partage de programme en cours pour l’instant.", color = Cal.TextDim, fontSize = 13.sp)
            return
        }
    }
    PickRow(items!!, if (onPick == null) 2 else items.size, onPick, spacing = 12.dp) {
            Column(Modifier.width(122.dp)) {
                Box(Modifier.size(122.dp, 54.dp).drawBehind { drawRoundRect(Cal.SurfaceHi, cornerRadius = CornerRadius(10f)) }) {
                    it.poster?.let { p -> Image(p, contentDescription = it.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                    it.progress?.let { pr ->
                        val accent = LocalAccent.current
                        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(4.dp).drawBehind {
                            drawRect(Color.Black.copy(alpha = 0.6f))
                            drawRect(accent, size = size.copy(width = size.width * pr))
                        })
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(it.title, color = Cal.Text, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                it.subtitle?.let { s -> Text(s, color = Cal.TextDim, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
    }
}

// ---------- Cartes à éléments (V0.8.4) : chaque animé, programme ou appli se choisit à la télécommande ----------
/**
 * Sans [onPick] : rangée fixe des [max] premiers éléments (la carte entière est cliquable).
 * Avec [onPick] : rangée défilante, chaque élément focalisable (contour seul au repos : règle perf n°5).
 */
@Composable
private fun <T> PickRow(items: List<T>, max: Int, onPick: ((T) -> Unit)?, spacing: Dp, content: @Composable (T) -> Unit) {
    if (onPick == null) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing)) { for (it in items.take(max)) content(it) }
        return
    }
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(10.dp)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing - 6.dp), contentPadding = PaddingValues(horizontal = 2.dp)) {
        items(items.take(max)) { item ->
            Surface(
                onClick = { onPick(item) },
                shape = ClickableSurfaceDefaults.shape(shape),
                colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Cal.SurfaceHi),
                border = ClickableSurfaceDefaults.border(
                    border = Border(BorderStroke(1.dp, Color.Transparent), shape = shape),
                    focusedBorder = Border(BorderStroke(2.dp, accent), shape = shape),
                ),
                scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
            ) {
                Box(Modifier.padding(3.dp)) { content(item) }
            }
        }
    }
}

/** Carte non focalisable dont les éléments se choisissent un par un (même gabarit que [WidgetCard]). */
@Composable
fun ItemsCard(width: Dp, title: String, icon: Int, content: @Composable () -> Unit) {
    val accent = LocalAccent.current
    Column(
        Modifier
            .size(width, WidgetHeight)
            .drawBehind { drawRoundRect(Cal.Line, cornerRadius = CornerRadius(14.dp.toPx()), style = Stroke(1.dp.toPx())) }
            .padding(start = 7.dp, end = 7.dp, top = 10.dp, bottom = 4.dp)
    ) {
        Row(Modifier.padding(start = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(icon), contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, color = Cal.Text, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(4.dp))
        content()
    }
}

// ---------- Réglages rapides (V0.4) : raccourcis vers les écrans NATIFS de la TV, vérifiés sur MiTV-MSSP3 ----------
data class QuickSetting(val label: String, val icon: Int, val action: String)

val QUICK_SETTINGS = listOf(
    QuickSetting("Image", R.drawable.tb_photo, "com.mitv.settings.PICTURE_SETTINGS"),
    QuickSetting("Son", R.drawable.tb_volume, "android.settings.SOUND_SETTINGS"),
    QuickSetting("Réseau", R.drawable.tb_wifi, "android.settings.WIFI_SETTINGS"),
    QuickSetting("Tout", R.drawable.tb_settings, "android.settings.SETTINGS"),
)

/** Carte non focalisable contenant 4 boutons focalisables (contour seul au repos : règle perf n°5). */
@Composable
fun QuickSettingsCard(onOpen: (String) -> Unit) {
    val accent = LocalAccent.current
    Column(
        Modifier
            .size(300.dp, WidgetHeight)
            .drawBehind { drawRoundRect(Cal.Line, cornerRadius = CornerRadius(14.dp.toPx()), style = Stroke(1.dp.toPx())) }
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.tb_adjustments_horizontal), contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Réglages rapides", color = Cal.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (q in QUICK_SETTINGS) {
                val shape = RoundedCornerShape(12.dp)
                Surface(
                    onClick = { onOpen(q.action) },
                    modifier = Modifier.size(62.dp, 64.dp),
                    shape = ClickableSurfaceDefaults.shape(shape),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Color.Transparent, focusedContainerColor = Cal.SurfaceHi),
                    border = ClickableSurfaceDefaults.border(
                        border = Border(BorderStroke(1.dp, Cal.Line), shape = shape),
                        focusedBorder = Border(BorderStroke(3.dp, accent), shape = shape),
                    ),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
                ) {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(painterResource(q.icon), contentDescription = null, tint = Cal.Text, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(q.label, color = Cal.Text, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ---------- Pastille de choix (Apparence Lab) : sélectionnée = accent, focus = contour blanc ----------
@Composable
internal fun Chip(label: String, selected: Boolean, enabled: Boolean = true, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(50)
    Surface(
        onClick = { if (enabled) onClick() },
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
            focusedContainerColor = Cal.SurfaceHi,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(if (selected) 2.dp else 1.dp, if (selected) accent else Cal.Line), shape = shape),
            focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = shape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
    ) {
        Text(label, color = if (enabled) Cal.Text else Cal.TextDim, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp))
    }
}
