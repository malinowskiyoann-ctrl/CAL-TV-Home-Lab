package fr.geekyoann.tv

// Recherche (V0.8.4, étape 1 de la proposition de CAL G) : « Circuit imprimé + Ouverture laser ».
// La loupe reste fixe, un trait cyan jaillit vers la gauche et la barre est ouverte en 210 ms.
// Aucun appel réseau dans le launcher : la requête est confiée à la recherche Google TV (« Partout », qui indique
// sur quelles applis un titre est disponible) ou à la recherche interne d'une appli installée.
// Les dernières recherches restent sur la TV (préférences locales, 6 au plus).

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import java.text.Normalizer

// ---------- Où chercher ----------
/**
 * Une destination de recherche : les intentions sont essayées dans l'ordre, la première que l'appli accepte gagne.
 * [pkg] null : n'importe quelle appli qui sait traiter l'intention (recherche globale).
 * [HYP] les applis tierces ne documentent pas toutes ces entrées : à vérifier sur la TV.
 */
class SearchTarget(val label: String, val pkg: String?, val intents: (String) -> List<Intent>)

private fun q(s: String) = Uri.encode(s)

private fun searchIntent(query: String) = Intent(Intent.ACTION_SEARCH).putExtra(SearchManager.QUERY, query).putExtra("query", query)

val SEARCH_TARGETS = listOf(
    SearchTarget("Partout · Google TV", "com.google.android.katniss") {
        listOf(Intent("android.search.action.GLOBAL_SEARCH").putExtra(SearchManager.QUERY, it),
            Intent(Intent.ACTION_WEB_SEARCH).putExtra(SearchManager.QUERY, it))
    },
    SearchTarget("Netflix", "com.netflix.ninja") {
        listOf(searchIntent(it), Intent(Intent.ACTION_VIEW, Uri.parse("https://www.netflix.com/search?q=${q(it)}")))
    },
    SearchTarget("Disney+", "com.disney.disneyplus") {
        listOf(searchIntent(it), Intent(Intent.ACTION_VIEW, Uri.parse("https://www.disneyplus.com/search?q=${q(it)}")))
    },
    SearchTarget("YouTube", "com.google.android.youtube.tv") {
        listOf(searchIntent(it), Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=${q(it)}")))
    },
    SearchTarget("Crunchyroll", "com.crunchyroll.crunchyroid") {
        listOf(searchIntent(it), Intent(Intent.ACTION_VIEW, Uri.parse("https://www.crunchyroll.com/search?q=${q(it)}")))
    },
    SearchTarget("Molotov", "tv.molotov.app") { listOf(searchIntent(it)) },
    SearchTarget("M6+", "fr.m6.m6replay") { listOf(searchIntent(it)) },
)

private fun installed(context: Context, pkg: String) =
    runCatching { context.packageManager.getPackageInfo(pkg, 0); true }.getOrDefault(false)

/** Destinations proposées : seulement les applis présentes sur la TV (et la recherche globale si elle existe). */
fun availableTargets(context: Context): List<SearchTarget> = SEARCH_TARGETS.filter { t ->
    if (t.pkg != null && installed(context, t.pkg)) return@filter true
    // Pas de Google TV : n'importe quelle recherche globale ou web convient pour « Partout »
    t.pkg == "com.google.android.katniss" &&
        t.intents("x").any { context.packageManager.resolveActivity(it, PackageManager.MATCH_DEFAULT_ONLY) != null }
}

/** Lance la recherche ; à défaut d'entrée de recherche, ouvre l'appli et le dit. */
fun runSearch(context: Context, target: SearchTarget, query: String) {
    val pm = context.packageManager
    val pkgInstalled = target.pkg != null && installed(context, target.pkg)
    // Seul « Partout » peut passer par n'importe quelle appli ; une appli absente ne doit pas ouvrir un sélecteur Android
    val generic = target.pkg == null || target.pkg == "com.google.android.katniss"
    if (pkgInstalled || generic) for (base in target.intents(query)) {
        val withPkg = if (pkgInstalled) Intent(base).setPackage(target.pkg) else base
        // startActivity exige la catégorie DEFAULT : on vérifie avec MATCH_DEFAULT_ONLY.
        if (pm.resolveActivity(withPkg, PackageManager.MATCH_DEFAULT_ONLY) != null) { launch(context, withPkg); return }
        // Relevé TV 2026-12-06 [OBS] : Crunchyroll et M6+ déclarent ACTION_SEARCH sans catégorie DEFAULT ;
        // l'intention implicite échoue, mais elle passe si on vise l'activité directement.
        val direct = if (pkgInstalled) pm.queryIntentActivities(withPkg, 0).firstOrNull()?.activityInfo else null
        if (direct != null && direct.exported) {
            launch(context, Intent(withPkg).setClassName(direct.packageName, direct.name)); return
        }
    }
    val open = target.pkg?.let { pm.getLeanbackLaunchIntentForPackage(it) ?: pm.getLaunchIntentForPackage(it) }
    if (open != null) {
        Toast.makeText(context, "${target.label} n’accepte pas la recherche directe : appli ouverte, tape « $query » dedans", Toast.LENGTH_LONG).show()
        launch(context, open)
    } else {
        Toast.makeText(context, "Recherche indisponible pour ${target.label}", Toast.LENGTH_LONG).show()
    }
}

// ---------- Historique local ----------
private const val KEY_RECENT = "search_recent"

fun loadRecentSearches(context: Context): List<String> =
    context.getSharedPreferences("geekyoann", Context.MODE_PRIVATE).getString(KEY_RECENT, "")!!
        .split('\n').filter { it.isNotBlank() }

private fun saveRecentSearch(context: Context, query: String) {
    val list = (listOf(query) + loadRecentSearches(context).filterNot { it.equals(query, ignoreCase = true) }).take(6)
    context.getSharedPreferences("geekyoann", Context.MODE_PRIVATE).edit().putString(KEY_RECENT, list.joinToString("\n")).apply()
}

private fun fold(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase()

// ---------- Loupe dessinée (pas d'icône Tabler « search » dans le projet) ----------
@Composable
fun Magnifier(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension
        val w = s * 0.11f
        drawCircle(color, radius = s * 0.28f, center = Offset(s * 0.42f, s * 0.42f), style = Stroke(w))
        drawLine(color, Offset(s * 0.63f, s * 0.63f), Offset(s * 0.86f, s * 0.86f), strokeWidth = w, cap = StrokeCap.Round)
    }
}

/** Bouton loupe de l'en-tête (l'en-tête n'a pas la place d'un libellé de plus), même hauteur que les onglets. */
@Composable
fun SearchPill(onClick: () -> Unit) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(50)
    Surface(
        onClick = onClick,
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent, focusedContainerColor = accent.copy(alpha = 0.18f),
            contentColor = Cal.Text, focusedContentColor = Cal.Text,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, Cal.Line), shape = shape),
            focusedBorder = Border(BorderStroke(2.dp, accent), shape = shape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.04f),
    ) {
        Box(Modifier.padding(horizontal = 8.dp, vertical = 7.dp)) {
            Magnifier(Cal.Text, Modifier.size(16.dp))
        }
    }
}

// ---------- Fenêtre de recherche ----------
@Composable
fun SearchOverlay(apps: List<TvApp>, onLaunchApp: (TvApp) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val accent = LocalAccent.current
    val targets = remember { availableTargets(context) }
    var recent by remember { mutableStateOf(loadRecentSearches(context)) }
    var text by remember { mutableStateOf("") }
    val open = remember { Animatable(0f) }
    val field = remember { FocusRequester() }
    val firstResult = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        open.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
        runCatching { field.requestFocus() }
    }
    val query = text.trim()
    val matchingApps = if (query.length < 2) emptyList() else apps.filter { fold(it.label).contains(fold(query)) }.take(6)
    val hasResults = if (query.isEmpty()) recent.isNotEmpty() else targets.isNotEmpty() || matchingApps.isNotEmpty()
    fun go(t: SearchTarget, s: String) {
        saveRecentSearch(context, s)
        recent = loadRecentSearches(context)
        onDismiss()
        runSearch(context, t, s)
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(Cal.Bg.copy(alpha = 0.92f * open.value)) }
                .padding(start = 48.dp, end = 48.dp, top = 22.dp)
        ) {
            // Barre : bord droit (loupe) fixe, bord gauche qui part vers la gauche avec le trait laser
            BoxWithConstraints(Modifier.fillMaxWidth().height(58.dp)) {
                val full = maxWidth * 0.72f
                val bar = 58.dp + (full - 58.dp) * open.value
                Box(
                    Modifier
                        .align(Alignment.CenterEnd)
                        .width(bar)
                        .height(58.dp)
                        .drawBehind {
                            val cut = 10.dp.toPx()
                            val p = Path().apply {
                                moveTo(cut, 0f); lineTo(size.width, 0f); lineTo(size.width, size.height - cut)
                                lineTo(size.width - cut, size.height); lineTo(0f, size.height); lineTo(0f, cut); close()
                            }
                            drawPath(p, Cal.Surface.copy(alpha = 0.95f))
                            drawPath(p, Cal.Line, style = Stroke(1.dp.toPx()))
                            // Piste de circuit : trait cyan en bas, du nœud de gauche à la loupe
                            val y = size.height - 1.5.dp.toPx()
                            drawLine(Cal.Nexus, Offset(cut, y), Offset(size.width - cut, y), strokeWidth = 2.dp.toPx())
                            // Nœuds soudés aux extrémités, et deux petites pistes qui montent à gauche
                            val r = 3.dp.toPx()
                            drawCircle(Cal.Nexus, r, Offset(cut, y))
                            drawLine(Cal.Nexus.copy(alpha = 0.6f), Offset(cut, y), Offset(cut + 14.dp.toPx(), y - 14.dp.toPx()), strokeWidth = 1.dp.toPx())
                            drawCircle(Cal.Nexus.copy(alpha = 0.6f), 2.dp.toPx(), Offset(cut + 14.dp.toPx(), y - 14.dp.toPx()))
                            // Tête du laser : point lumineux tant que la barre s'ouvre
                            if (open.value < 1f) {
                                drawCircle(Cal.Nexus.copy(alpha = 0.25f), 12.dp.toPx(), Offset(cut, y))
                                drawCircle(Color.White, 2.5.dp.toPx(), Offset(cut, y))
                            }
                        }
                ) {
                    Row(Modifier.fillMaxSize().padding(start = 26.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (text.isEmpty() && open.value > 0.6f) {
                                Text("Film, série, animé, appli…", color = Cal.TextDim, fontSize = 20.sp, maxLines = 1)
                            }
                            BasicTextField(
                                value = text,
                                onValueChange = { text = it.take(80) },
                                singleLine = true,
                                textStyle = TextStyle(color = Cal.Text, fontSize = 20.sp, fontFamily = UiText),
                                cursorBrush = SolidColor(accent),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                // « Rechercher » du clavier : on descend sur les destinations
                                keyboardActions = KeyboardActions(onSearch = { if (hasResults) runCatching { firstResult.requestFocus() } }),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(field)
                                    // Le champ garde les flèches pour son curseur : ▼ descend explicitement sur les choix
                                    .onPreviewKeyEvent {
                                        if (hasResults && it.type == KeyEventType.KeyDown && it.key == Key.DirectionDown) {
                                            runCatching { firstResult.requestFocus() }; true
                                        } else false
                                    },
                            )
                        }
                        Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                            Magnifier(accent, Modifier.size(24.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
            if (open.value < 1f) return@Column
            Column(Modifier.align(Alignment.End).fillMaxWidth(0.72f)) {
                if (query.isEmpty()) {
                    if (recent.isNotEmpty()) {
                        SearchLabel("Recherches récentes")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            recent.forEachIndexed { i, r ->
                                Chip(r, false, modifier = if (i == 0) Modifier.focusRequester(firstResult) else Modifier) { text = r }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("OK pour écrire avec le clavier de la TV, puis choisis où chercher. Rien n’est envoyé par TV Home Lab : c’est l’appli choisie qui cherche.",
                        color = Cal.TextDim, fontSize = 13.sp)
                } else {
                    SearchLabel("Chercher « $query » dans")
                    if (targets.isEmpty()) {
                        Text("Aucune appli de recherche trouvée sur la TV.", color = Cal.TextDim, fontSize = 13.sp)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            targets.forEachIndexed { i, t ->
                                Chip(t.label, false, modifier = if (i == 0) Modifier.focusRequester(firstResult) else Modifier) { go(t, query) }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("« Partout » montre sur quelles applis le titre est disponible.", color = Cal.TextDim, fontSize = 12.sp)
                    }
                    if (matchingApps.isNotEmpty()) {
                        SearchLabel("Applis installées")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            matchingApps.forEachIndexed { i, app ->
                                AppResult(app, if (targets.isEmpty() && i == 0) Modifier.focusRequester(firstResult) else Modifier) {
                                    onDismiss(); onLaunchApp(app)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchLabel(text: String) {
    Text(text, color = Cal.Text, fontSize = 15.sp, fontWeight = FontWeight.Medium,
        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp, bottom = 10.dp))
}

@Composable
private fun AppResult(app: TvApp, modifier: Modifier, onClick: () -> Unit) {
    val accent = LocalAccent.current
    val shape = RoundedCornerShape(10.dp)
    Surface(
        onClick = onClick,
        modifier = modifier.size(120.dp, 68.dp),
        shape = ClickableSurfaceDefaults.shape(shape),
        colors = ClickableSurfaceDefaults.colors(containerColor = Cal.SurfaceHi, focusedContainerColor = Cal.SurfaceHi),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.dp, Cal.Line), shape = shape),
            focusedBorder = Border(BorderStroke(3.dp, accent), shape = shape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.06f),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Image(app.image, contentDescription = app.label,
                contentScale = if (app.hasBanner) ContentScale.Crop else ContentScale.Fit,
                modifier = if (app.hasBanner) Modifier.fillMaxSize() else Modifier.size(34.dp))
        }
    }
}
