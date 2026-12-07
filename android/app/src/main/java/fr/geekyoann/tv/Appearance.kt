package fr.geekyoann.tv

// Apparence Lab (V0.8.3) : thème, fond d'écran, sélection, lisibilité, couleur d'accent et économiseur
// rassemblés dans une seule carte et une seule fenêtre (demande de Yoann, 2026-12-06 : « trop de fenêtres »).
// Fenêtre plein écran : rubriques à gauche, réglages à droite ; tout se fait à la télécommande.
// Perf : une fenêtre opaque (pas de flou), vignettes ≈ 240 px décodées seulement quand la rubrique Sélection est ouverte.

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

// ---------- Réglages enregistrés ----------
enum class ScrimLevel(val label: String) { Leger("Léger"), Normal("Normal"), Fort("Fort") }

enum class AccentMode(val label: String) { Cal("Cyan CAL"), Fond("Couleur du fond") }

/**
 * [seasonBg] : pendant Noël / Halloween, fond d'ambiance du thème (true) ou fond choisi par l'utilisateur (false).
 * [scrim] : assombrissement cuit dans le fond. [accent] : couleur de focus. [dreamDecor] : décor de saison sur l'économiseur.
 */
data class LabLook(
    val seasonBg: Boolean = true,
    val scrim: ScrimLevel = ScrimLevel.Normal,
    val accent: AccentMode = AccentMode.Cal,
    val dreamDecor: Boolean = true,
    val autoTrim: Boolean = true,
)

private const val PREFS = "geekyoann"
private const val KEY_SEASON_BG = "look_season_bg"
private const val KEY_SCRIM = "look_scrim"
private const val KEY_ACCENT = "look_accent"
private const val KEY_DREAM_DECOR = "look_dream_decor"
private const val KEY_AUTO_TRIM = "look_auto_trim"

fun loadLook(context: Context): LabLook {
    val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    return LabLook(
        seasonBg = p.getBoolean(KEY_SEASON_BG, true),
        scrim = ScrimLevel.entries.firstOrNull { it.name == p.getString(KEY_SCRIM, null) } ?: ScrimLevel.Normal,
        accent = AccentMode.entries.firstOrNull { it.name == p.getString(KEY_ACCENT, null) } ?: AccentMode.Cal,
        dreamDecor = p.getBoolean(KEY_DREAM_DECOR, true),
        autoTrim = p.getBoolean(KEY_AUTO_TRIM, true),
    )
}

fun saveLook(context: Context, look: LabLook) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
        .putBoolean(KEY_SEASON_BG, look.seasonBg).putString(KEY_SCRIM, look.scrim.name)
        .putString(KEY_ACCENT, look.accent.name).putBoolean(KEY_DREAM_DECOR, look.dreamDecor)
        .putBoolean(KEY_AUTO_TRIM, look.autoTrim).apply()
}

/** Fond imposé par le thème de saison, sauf si l'utilisateur garde son propre fond pendant les fêtes. */
fun themedBackground(season: Season, look: LabLook): BgRef? = if (look.seasonBg) seasonBackground(season) else null

// ---------- Carte de l'accueil ----------
@Composable
fun AppearanceCard(look: LabLook, mode: SeasonMode, season: Season, bg: BgSettings, count: Int, onOpen: () -> Unit) {
    WidgetCard(340.dp, "Apparence Lab", R.drawable.tb_adjustments_horizontal, onClick = onOpen) {
        val theme = if (mode == SeasonMode.Auto) "Auto · ${season.label}" else season.label
        val fond = when {
            season != Season.Cal && look.seasonBg -> "ambiance ${season.label}"
            bg.source == BgSource.Cal -> "CAL fixe"
            else -> "${bg.source.label} · $count image${if (count > 1) "s" else ""} · ${intervalLabel(bg.intervalMin)}"
        }
        CardLine("Thème", theme)
        CardLine("Fond", fond)
        CardLine("Voile", "${look.scrim.label} · accent ${if (look.accent == AccentMode.Cal) "CAL" else "du fond"}")
    }
}

@Composable
private fun CardLine(label: String, value: String) {
    Row(Modifier.padding(bottom = 3.dp)) {
        Text(label, color = Cal.TextDim, fontSize = 11.sp, modifier = Modifier.width(48.dp))
        Text(value, color = Cal.Text, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ---------- Fenêtre Apparence Lab ----------
private enum class LookSection(val label: String, val icon: Int) {
    Theme("Thème", R.drawable.tb_snowflake),
    Fond("Fond d’écran", R.drawable.tb_photo),
    Selection("Sélection", R.drawable.tb_apps),
    Lisibilite("Lisibilité", R.drawable.tb_sun),
    Couleur("Couleur", R.drawable.tb_heart),
    Economiseur("Économiseur", R.drawable.tb_device_tv),
    Performances("Performances", R.drawable.tb_settings),
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun AppearanceScreen(
    mode: SeasonMode,
    season: Season,
    look: LabLook,
    bg: BgSettings,
    images: List<BgRef>?,
    imageAccess: Boolean,
    currentAccent: Color,
    trimStatus: String,
    onTrimNow: () -> Unit,
    onMode: (SeasonMode) -> Unit,
    onLook: (LabLook) -> Unit,
    onBg: (BgSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    var section by remember { mutableStateOf(LookSection.Theme) }
    val sectionReqs = remember { LookSection.entries.associateWith { FocusRequester() } }
    val firstSection = sectionReqs.getValue(LookSection.Theme)
    val paneFirst = remember { FocusRequester() }
    // ▶ depuis une rubrique : toujours le premier réglage (sauf si la rubrique n'a rien de focalisable)
    val paneFocusable = !(section == LookSection.Selection && bg.source != BgSource.Cal && images == null)
    LaunchedEffect(Unit) {
        // La fenêtre doit être attachée avant de recevoir le focus
        delay(80)
        runCatching { firstSection.requestFocus() }
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Row(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(Cal.Bg.copy(alpha = 0.97f)) }
                .padding(horizontal = 48.dp, vertical = 28.dp)
        ) {
            // Rubriques : le focus suffit à afficher les réglages ; OK ou ▶ passe à droite
            Column(Modifier.width(250.dp).fillMaxHeight()) {
                HudTitle("Apparence Lab", size = 16.sp)
                Spacer(Modifier.height(18.dp))
                // ◀ depuis les réglages : on revient sur la rubrique ouverte, pas sur la plus proche à l'écran
                Column(Modifier.focusProperties { enter = { sectionReqs.getValue(section) } }.focusGroup()) {
                for (s in LookSection.entries) {
                    SectionButton(
                        s, selected = s == section,
                        modifier = Modifier.focusRequester(sectionReqs.getValue(s))
                            .focusProperties { if (paneFocusable) right = paneFirst },
                        onFocus = { section = s },
                        onClick = { if (paneFocusable) runCatching { paneFirst.requestFocus() } },
                    )
                    Spacer(Modifier.height(8.dp))
                }
                }
                Spacer(Modifier.weight(1f))
                Text("Retour pour fermer · tout est enregistré tout de suite", color = Cal.TextDim, fontSize = 11.sp)
            }
            Spacer(Modifier.width(36.dp))
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .drawBehind {
                        drawRoundRect(Cal.Surface, cornerRadius = CornerRadius(16.dp.toPx()))
                        drawRoundRect(Cal.Line, cornerRadius = CornerRadius(16.dp.toPx()), style = Stroke(1.dp.toPx()))
                    }
                    .padding(24.dp)
            ) {
                when (section) {
                    LookSection.Theme -> ThemePane(mode, season, look, paneFirst, onMode, onLook)
                    LookSection.Fond -> FondPane(bg, images, imageAccess, paneFirst, onBg)
                    LookSection.Selection -> SelectionPane(bg, images, paneFirst, onBg)
                    LookSection.Lisibilite -> Options(
                        "Assombrissement du fond",
                        "Un voile sombre est cuit dans l’image pour garder les textes lisibles. Fort convient aux photos très claires ; Léger laisse voir tout le fond.",
                        ScrimLevel.entries.map { it.label }, look.scrim.ordinal, paneFirst,
                    ) { onLook(look.copy(scrim = ScrimLevel.entries[it])) }
                    LookSection.Couleur -> {
                        Column {
                            Options(
                                "Couleur d’accent",
                                "Contours de focus, icônes et barres. « Couleur du fond » prend la teinte vive dominante de l’image affichée (cyan CAL si le fond est terne).",
                                AccentMode.entries.map { it.label }, look.accent.ordinal, paneFirst,
                            ) { onLook(look.copy(accent = AccentMode.entries[it])) }
                            Spacer(Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(28.dp).drawBehind { drawCircle(currentAccent) })
                                Spacer(Modifier.width(10.dp))
                                Text("Couleur actuelle", color = Cal.TextDim, fontSize = 13.sp)
                            }
                        }
                    }
                    LookSection.Economiseur -> Options(
                        "Décor de saison sur l’économiseur",
                        "Pendant Noël ou Halloween, l’économiseur CAL ajoute guirlandes ou toiles autour de l’horloge. Non : horloge seule sur le fond.",
                        listOf("Oui", "Non"), if (look.dreamDecor) 0 else 1, paneFirst,
                    ) { onLook(look.copy(dreamDecor = it == 0)) }
                    LookSection.Performances -> Column {
                        Options(
                            "Allègement automatique",
                            "Au retour sur l’accueil, si la TV a moins de 500 Mo de mémoire libre, TV Home Lab ferme les applis restées en arrière-plan (au plus une fois toutes les 10 min). Rien n’est désinstallé : une appli fermée redémarre normalement, depuis son écran d’accueil.",
                            listOf("Oui", "Non"), if (look.autoTrim) 0 else 1, paneFirst,
                        ) { onLook(look.copy(autoTrim = it == 0)) }
                        SubTitle("Maintenant")
                        PickerButton("Alléger la TV") { onTrimNow() }
                        Spacer(Modifier.height(10.dp))
                        Text(trimStatus, color = Cal.TextDim, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionButton(s: LookSection, selected: Boolean, modifier: Modifier, onFocus: () -> Unit, onClick: () -> Unit) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(12.dp)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(46.dp).onFocusChanged { if (it.isFocused) onFocus() },
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (selected) accent.copy(alpha = 0.16f) else Color.Transparent,
            focusedContainerColor = Cal.SurfaceHi,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, if (selected) accent.copy(alpha = 0.6f) else Color.Transparent), shape = shape),
            focusedBorder = Border(BorderStroke(3.dp, accent), shape = shape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.03f),
    ) {
        Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(s.icon), contentDescription = null, tint = if (selected) accent else Cal.TextDim, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Text(s.label, color = Cal.Text, fontSize = 15.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
        }
    }
}

@Composable
private fun PaneTitle(title: String, help: String) {
    Text(title, color = Cal.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(6.dp))
    Text(help, color = Cal.TextDim, fontSize = 13.sp)
    Spacer(Modifier.height(16.dp))
}

/** Une question, une rangée de choix ; le premier choix reçoit le focus quand on arrive depuis les rubriques. */
@Composable
private fun Options(title: String, help: String, labels: List<String>, selected: Int, first: FocusRequester?, onPick: (Int) -> Unit) {
    Column {
        PaneTitle(title, help)
        ChoiceRow(labels, selected, first, onPick = onPick)
    }
}

/**
 * Rangée de pastilles. [up] / [down] : rangée voisine, reliée explicitement (sinon ▼ peut sauter vers une rubrique
 * de gauche plus proche à l'écran que la pastille du dessous).
 */
@Composable
private fun ChoiceRow(
    labels: List<String>, selected: Int, first: FocusRequester?, enabled: Boolean = true,
    up: FocusRequester? = null, down: FocusRequester? = null, onPick: (Int) -> Unit,
) {
    val links = Modifier.focusProperties {
        if (up != null) this.up = up
        if (down != null) this.down = down
    }
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        labels.forEachIndexed { i, l ->
            Chip(l, i == selected, enabled = enabled,
                modifier = (if (i == 0 && first != null) Modifier.focusRequester(first) else Modifier).then(links)) { onPick(i) }
        }
    }
}

@Composable
private fun SubTitle(text: String) {
    Text(text, color = Cal.Text, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 18.dp, bottom = 8.dp))
}

@Composable
private fun ThemePane(mode: SeasonMode, season: Season, look: LabLook, first: FocusRequester, onMode: (SeasonMode) -> Unit, onLook: (LabLook) -> Unit) {
    Column {
        PaneTitle("Thème", "Habille l’accueil (cadre, bandeau, pied de page) et l’économiseur. Auto suit la date : Halloween du 15 oct. au 2 nov., Noël du 1er déc. au 6 janv.")
        val row2 = remember { FocusRequester() }
        ChoiceRow(SeasonMode.entries.map { it.label }, mode.ordinal, first, down = row2) { onMode(SeasonMode.entries[it]) }
        Spacer(Modifier.height(8.dp))
        Text(if (mode == SeasonMode.Auto) "Aujourd’hui : ${season.label}" else "Thème ${season.label} choisi à la main",
            color = Cal.TextDim, fontSize = 12.sp)
        SubTitle("Fond pendant les fêtes")
        ChoiceRow(listOf("Fond d’ambiance du thème", "Garder mon fond"), if (look.seasonBg) 0 else 1, row2, up = first) {
            onLook(look.copy(seasonBg = it == 0))
        }
        Spacer(Modifier.height(8.dp))
        Text("Sans effet avec le thème CAL : c’est toujours ton fond qui s’affiche.", color = Cal.TextDim, fontSize = 12.sp)
    }
}

@Composable
private fun FondPane(bg: BgSettings, images: List<BgRef>?, imageAccess: Boolean, first: FocusRequester, onBg: (BgSettings) -> Unit) {
    Column {
        PaneTitle("Fond d’écran", "CAL : le fond fixe. Geek : les fonds intégrés et ceux déposés dans Pictures. Photos : Pictures/Photos et DCIM.")
        val row2 = remember { FocusRequester() }
        ChoiceRow(BgSource.entries.map { it.label }, bg.source.ordinal, first, down = row2) { onBg(bg.copy(source = BgSource.entries[it])) }
        val rotating = bg.source != BgSource.Cal
        SubTitle("Changer de fond toutes les…")
        ChoiceRow(BG_INTERVALS_MIN.map(::intervalLabel), BG_INTERVALS_MIN.indexOf(bg.intervalMin).takeIf { rotating } ?: -1, row2, enabled = rotating, up = first) {
            onBg(bg.copy(intervalMin = BG_INTERVALS_MIN[it]))
        }
        Spacer(Modifier.height(14.dp))
        val count = images?.let { selected(it, bg.excluded).size } ?: 0
        val status = when {
            !rotating -> "Fond CAL fixe : pas de rotation."
            images == null -> "Recherche des images…"
            !imageAccess -> "$count fond${if (count > 1) "s" else ""} intégré${if (count > 1) "s" else ""}. Autorise l’accès aux images (fenêtre Android) pour lire celles de la TV."
            count == 0 && bg.source == BgSource.Photos -> "Aucune photo : dépose-les dans Pictures/Photos."
            else -> "$count image${if (count > 1) "s" else ""} dans la rotation · rubrique Sélection pour choisir."
        }
        Text(status, color = Cal.TextDim, fontSize = 12.sp)
    }
}

@Composable
private fun SelectionPane(bg: BgSettings, images: List<BgRef>?, first: FocusRequester, onBg: (BgSettings) -> Unit) {
    val context = LocalContext.current
    val accent = LocalAccent.current
    Column {
        if (bg.source == BgSource.Cal) {
            PaneTitle("Sélection", "Le fond CAL est unique. Passe à Geek ou Photos pour composer ta rotation.")
            Box(Modifier.focusRequester(first)) { PickerButton("Passer aux fonds Geek") { onBg(bg.copy(source = BgSource.Geek)) } }
            return@Column
        }
        if (images == null) {
            PaneTitle("Sélection", "Recherche des images…")
            return@Column
        }
        val kept = images.count { it.key !in bg.excluded }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Sélection · ${bg.source.label}", color = Cal.Text, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("$kept / ${images.size} retenues · OK sur une image pour l’ajouter ou la retirer. Si aucune n’est retenue, toutes tournent.",
                    color = Cal.TextDim, fontSize = 12.sp)
            }
            Box(Modifier.focusRequester(first)) { PickerButton("Tout") { onBg(bg.copy(excluded = emptySet())) } }
            Spacer(Modifier.width(8.dp))
            PickerButton("Aucune") { onBg(bg.copy(excluded = images.map { it.key }.toSet())) }
        }
        Spacer(Modifier.height(12.dp))
        val thumbs = remember { mutableStateMapOf<String, ImageBitmap?>() }
        LaunchedEffect(images) {
            for (ref in images) if (ref.key !in thumbs) thumbs[ref.key] = withContext(Dispatchers.IO) { decodeThumb(context, ref) }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(images, key = { it.key }) { ref ->
                val on = ref.key !in bg.excluded
                val shape = RoundedCornerShape(10.dp)
                Surface(
                    onClick = { onBg(bg.copy(excluded = if (on) bg.excluded + ref.key else bg.excluded - ref.key)) },
                    modifier = Modifier.height(88.dp),
                    shape = ClickableSurfaceDefaults.shape(shape),
                    colors = ClickableSurfaceDefaults.colors(containerColor = Cal.SurfaceHi, focusedContainerColor = Cal.SurfaceHi),
                    border = ClickableSurfaceDefaults.border(
                        border = Border(BorderStroke(if (on) 2.dp else 1.dp, if (on) accent else Cal.Line), shape = shape),
                        focusedBorder = Border(BorderStroke(3.dp, Color.White), shape = shape),
                    ),
                    scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
                ) {
                    Box(Modifier.fillMaxSize()) {
                        thumbs[ref.key]?.let {
                            Image(it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize(),
                                alpha = if (on) 1f else 0.30f)
                        }
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(6.dp).size(20.dp).drawBehind {
                                drawCircle(if (on) accent else Cal.Bg.copy(alpha = 0.8f))
                                drawCircle(Color.White.copy(alpha = 0.8f), style = Stroke(2f))
                                if (on) {
                                    val w = size.width
                                    drawLine(Cal.Bg, Offset(w * 0.27f, w * 0.52f), Offset(w * 0.45f, w * 0.70f), strokeWidth = 3f)
                                    drawLine(Cal.Bg, Offset(w * 0.45f, w * 0.70f), Offset(w * 0.75f, w * 0.33f), strokeWidth = 3f)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
