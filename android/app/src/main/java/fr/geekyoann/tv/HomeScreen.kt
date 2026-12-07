package fr.geekyoann.tv

import android.content.Context
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.animation.core.animateDpAsState
import android.app.Activity
import android.content.Intent
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.core.content.ContextCompat
import android.os.SystemClock
import android.util.Log
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.tv.material3.Glow
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Icon
import androidx.tv.material3.LocalTextStyle
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.Text
import androidx.tv.material3.darkColorScheme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Pure black switches OLED pixels off entirely
private val Background = Color.Black
private val CalAccent = Color(0xFFD83BE0)
private val TextPrimary = Color.White
private val TextSecondary = Color.White.copy(alpha = 0.75f)

// V0.7.1 : bannières en tuiles larges et basses (réf. Yoann), sans nom sous le logo
private val TileWidth = 124.dp
private val TileHeight = 54.dp
private val FavouriteTileWidth = 138.dp
private val FavouriteTileHeight = 60.dp
private val TileShape = RoundedCornerShape(12.dp)
// The art fills the screen; the title sits at the bottom of this area, just above the top row
private val HeroAreaHeight = 318.dp
const val BACKDROP_HEIGHT_FRACTION = 1f
private const val HERO_ROTATE_MS = 10_000L
private const val TRENDING_REFRESH_MS = 6 * 60 * 60_000L
// The first TLS handshake after start often fails (AdGuard's HTTPS filtering?); the retry works
private const val TRENDING_RETRY_MS = 15_000L
// Feed key for this week's trending (the other feeds are keyed by package name)
private const val TRENDING_FEED = "trending"
// Focus has to rest on a tile this long before the top of the screen follows it
private const val SHELF_SETTLE_MS = 300L
// Left/right margin for text; rows use it as content padding so tiles can run off the screen edge
private val EdgePadding = 56.dp
// How far the page scrolls before the backdrop has fully dimmed
private val BackdropFadeDistance = 300.dp

// OLED burn-in care: static UI drifts a few px, dims when idle and at night. Set to false on LCD TVs.
private const val OLED_CARE = false
private const val IDLE_DIM_MS = 60_000L
private const val IDLE_DIM = 0.65f
private const val NIGHT_DIM = 0.25f
private const val SHIFT_INTERVAL_MS = 120_000L
private val ShiftOrbit = listOf(0 to 0, 3 to 1, 4 to -2, 1 to -4, -3 to -3, -4 to 1, -1 to 4, 2 to 3)
private val MenuShape = RoundedCornerShape(28.dp)
private const val SHEEN_MS = 700

private data class MenuTarget(val app: TvApp, val canMove: Boolean)

// The Settings tile at the end of All apps (Settings isn't a TV-launcher app on every TV)
private const val SETTINGS_TILE = "settings"

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    reloadKey: Int,
    homePresses: Int,
    resumes: Int,
    visible: Boolean,
    onLaunch: (TvApp) -> Unit,
    onAppInfo: (TvApp) -> Unit,
    onRequestWatchNext: () -> Unit = {},
    onRequestImages: () -> Unit = {},
    permissionTick: Int = 0,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf(emptyList<TvApp>()) }
    // V0.3 : plus de profils (demande de Yoann). Un seul accueil famille ; la liste de favoris historique est conservée.
    var favouriteIds by remember { mutableStateOf(loadFavourites(context, FAMILY_LIST)) }
    var inputs by remember { mutableStateOf(emptyList<TvApp>()) }
    var focusedApp by remember { mutableStateOf<TvApp?>(null) }
    var menu by remember { mutableStateOf<MenuTarget?>(null) }
    var menuBackdrop by remember { mutableStateOf<ImageBitmap?>(null) }
    val window = (context as Activity).window
    // Capture and blur the screen first so the menu opens over frosted glass
    fun openMenu(target: MenuTarget) {
        captureBlurredWindow(window) {
            menuBackdrop = it
            menu = target
        }
    }
    var movingId by remember { mutableStateOf<String?>(null) }
    var swallowKeyUp by remember { mutableStateOf<Key?>(null) }
    var refocus by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()
    val favouritesRow = rememberLazyListState()
    val allAppsRow = rememberLazyListState()
    var orderIds by remember { mutableStateOf(loadAppOrder(context)) }
    val firstTile = remember { FocusRequester() }
    // First tile of each lower row: Down jumps there directly. Those rows start below the screen edge, and Compose
    // won't move focus to a tile it can't see; it scrolls a bit instead, so Down looked like it did nothing.
    val inputsHead = remember { FocusRequester() }
    val allAppsHead = remember { FocusRequester() }
    val settingsTile = remember {
        TvApp(
            packageName = SETTINGS_TILE,
            label = "Paramètres",
            image = ContextCompat.getDrawable(context, R.drawable.tb_settings)!!.toBitmap(96, 96).asImageBitmap(),
            hasBanner = false,
            glow = Color(0xFF4A5568),
            launchIntent = Intent(android.provider.Settings.ACTION_SETTINGS),
        )
    }
    var inputsLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(reloadKey) {
        val t0 = SystemClock.elapsedRealtime()
        apps = withContext(Dispatchers.IO) { loadApps(context) }
        Log.i("TVHomeLabPerf", "applis : ${apps.size} en ${SystemClock.elapsedRealtime() - t0} ms")
    }
    LaunchedEffect(resumes) {
        inputs = withContext(Dispatchers.IO) { loadInputs(context) }
        inputsLoaded = true
    }

    // The HDMI device that names itself over CEC (the Apple TV) leads the top row; any other inputs get their own row
    val hdmiDevice = inputs.firstOrNull { it.detail != null }
    val otherInputs = inputs.filter { it.packageName != hdmiDevice?.packageName }

    val byPackage = remember(apps) { apps.associateBy { it.packageName } }
    val favourites = favouriteIds.mapNotNull { byPackage[it] }
    // Moved apps first, in their saved order; the rest stay alphabetical (sortedBy is stable)
    val others = apps.filter { it.packageName !in favouriteIds }
        .sortedBy { app -> orderIds.indexOf(app.packageName).let { if (it < 0) Int.MAX_VALUE else it } }

    fun updateFavourites(ids: List<String>) {
        favouriteIds = ids
        saveFavourites(context, FAMILY_LIST, ids)
    }

    // Move mode, in the top row or All apps: left/right shifts the tile, OK or Back finishes
    fun handleMoveKey(key: Key): Boolean {
        val id = movingId ?: return false
        val inFavourites = id in favouriteIds
        val row = if (inFavourites) favourites else others
        val from = row.indexOfFirst { it.packageName == id }
        val to = when (key) {
            Key.DirectionLeft -> from - 1
            Key.DirectionRight -> from + 1
            Key.DirectionCenter, Key.Enter, Key.Back, Key.Escape -> {
                movingId = null
                // Otherwise the release reaches the tile and launches the app
                swallowKeyUp = key
                return true
            }
            else -> return true
        }
        if (from < 0 || to !in row.indices) return true
        val reordered = row.map { it.packageName }.toMutableList().apply { add(to, removeAt(from)) }
        if (inFavourites) {
            updateFavourites(reordered)
        } else {
            orderIds = reordered
            saveAppOrder(context, reordered)
        }
        // Focus stays on the moved tile but nothing scrolls it into view, so do it by hand. The top row starts with
        // the HDMI device's tile, which isn't a favourite, so its positions are one more than favourite positions.
        val state = if (inFavourites) favouritesRow else allAppsRow
        val item = to + if (inFavourites && hdmiDevice != null) 1 else 0
        if (!state.isFullyVisible(item)) {
            val first = state.firstVisibleItemIndex
            scope.launch { state.animateScrollToItem(if (item <= first) item else first + 1) }
        }
        return true
    }

    // Home starts on the first tile of the top row: the Apple TV when there is one, so Home → OK is back on it
    LaunchedEffect(apps.isNotEmpty(), hdmiDevice != null, homePresses, refocus) {
        if (apps.isEmpty()) return@LaunchedEffect
        movingId = null
        scroll.animateScrollTo(0)
        favouritesRow.scrollToItem(0)
        // On cold start the tile may not be attached for a few frames; if focus is never set,
        // Android picks an arbitrary element (seen: the Settings pill)
        firstTile.requestFocusWhenAttached()
    }

    val shownApp = focusedApp ?: favourites.firstOrNull() ?: others.firstOrNull()
    val glow by animateColorAsState(shownApp?.glow ?: Background, tween(600), label = "glow")

    // The top follows focus after a short rest, so skating along the row swaps (and decodes) once, not per tile
    var shelfApp by remember { mutableStateOf<TvApp?>(null) }
    LaunchedEffect(focusedApp) {
        delay(SHELF_SETTLE_MS)
        shelfApp = focusedApp
    }
    val now = rememberNow()
    // ---- Widgets : rafraîchis seulement quand l'accueil est visible ----
    var weatherRefresh by remember { mutableIntStateOf(0) }
    val weatherState by produceState<Pair<Weather?, Boolean>>(null to false, visible, weatherRefresh) {
        while (visible) {
            val w = withContext(Dispatchers.IO) { fetchWeather() }
            value = (w ?: value.first) to (w == null)
            delay(if (w == null) 60_000L else 30 * 60_000L)
        }
    }
    val weather = weatherState.first
    val weatherFailed = weatherState.second
    val animeState by produceState<Pair<List<AnimeEpisode>?, Boolean>>(null to false, visible) {
        while (visible) {
            val l = withContext(Dispatchers.IO) { fetchWeeklyAnime() }
            value = (l ?: value.first) to (l == null)
            delay(if (l == null) 120_000L else 6 * 3_600_000L)
        }
    }
    val anime = animeState.first
    val animeFailed = animeState.second
    // Hors du fil principal : la requête d'usage sur 14 jours bloquait le premier affichage
    val recent by produceState(emptyList<TvApp>(), apps, resumes) {
        value = withContext(Dispatchers.IO) { recentLaunchable(context, apps) }
    }
    val watchNextGranted = remember(resumes, permissionTick) { hasWatchNextAccess(context) }
    val guardMissing = remember(resumes) { HomeGuardService.isGuardMissing(context) }
    val watchNext by produceState<List<WatchNextItem>?>(null, visible, resumes, permissionTick) {
        value = if (visible && watchNextGranted) withContext(Dispatchers.IO) { loadWatchNext(context, max = 6) } else null
    }
    val online = remember(resumes, now.minute) {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }
    // ---- Fond : fixe (CAL) ou carrousel Geek / Photos, changé toutes les 1, 2, 5 ou 24 h ----
    var bg by remember { mutableStateOf(loadBgSettings(context)) }
    // Thème de saison (V0.8) : selon la date ou choisi à la main ; les décorations lisent SeasonState
    var seasonMode by remember { mutableStateOf(loadSeasonMode(context)) }
    // Positions (px, dans la zone qui défile) des titres « Vos applications » et « En ce moment »
    var favTitleY by remember { mutableIntStateOf(0) }
    var momentTitleY by remember { mutableIntStateOf(0) }
    val season = resolveSeason(seasonMode, now.toLocalDate())
    SideEffect { SeasonState.current = season }
    // Apparence Lab (V0.8.3) : une seule carte, une seule fenêtre pour thème, fond, voile, accent et économiseur
    var look by remember { mutableStateOf(loadLook(context)) }
    var lookOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    // Allègement (V0.8.4) : automatique au retour sur l'accueil si la mémoire est basse, ou à la demande
    var lastTrim by remember { mutableStateOf<TrimResult?>(null) }
    LaunchedEffect(resumes, look.autoTrim) {
        if (!look.autoTrim || apps.isEmpty()) return@LaunchedEffect
        // On laisse l'accueil s'afficher d'abord
        delay(3000)
        Optimizer.autoTrimIfNeeded(context, apps.map { it.packageName })?.let { lastTrim = it }
    }
    // Hors du fil principal : lister ~34 fichiers via le stockage partagé (FUSE) coûte cher au démarrage.
    // En attendant, on part du dernier fond affiché (cache disque) pour ne jamais montrer d'écran noir.
    val bgList by produceState<List<BgRef>?>(null, bg.source, resumes, permissionTick) {
        value = withContext(Dispatchers.IO) { listBackgrounds(context, bg.source) }
    }
    // Thème de saison actif : fond d'ambiance fixe, sauf si « Garder mon fond » est choisi dans Apparence Lab
    val bgRef = themedBackground(season, look)
        ?: bgList?.let { currentBackground(selected(it, bg.excluded), bg.intervalMin, System.currentTimeMillis()) ?: BgRef.CalDefault }
        ?: lastBackgroundRef(context)
    // Decoded only while the home screen is on screen; ~8 MB freed the moment an app or input takes over.
    val wallpaper by produceState<Wallpaper?>(null, visible, bgRef.key, look.scrim) {
        val t0 = SystemClock.elapsedRealtime()
        value = if (visible) withContext(Dispatchers.Default) {
            loadWallpaperCached(context, bgRef, look.scrim) ?: loadWallpaperCached(context, BgRef.CalDefault, look.scrim)
        } else null
        Log.i("TVHomeLabPerf", "fond ${bgRef.key.takeLast(40)} en ${SystemClock.elapsedRealtime() - t0} ms")
    }
    val driftClock = rememberDriftClock(visible)
    var keyPresses by remember { mutableIntStateOf(0) }
    var idle by remember { mutableStateOf(false) }
    LaunchedEffect(keyPresses, resumes) {
        idle = false
        delay(IDLE_DIM_MS)
        idle = true
    }
    val night = now.hour >= 22 || now.hour < 6
    val idleDim = if (OLED_CARE && idle) IDLE_DIM else 0f
    val nightDim = if (OLED_CARE && night) NIGHT_DIM else 0f
    val dim by animateFloatAsState(
        targetValue = 1 - (1 - idleDim) * (1 - nightDim),
        animationSpec = tween(if (idle) 3000 else 250),
        label = "dim",
    )

    val density = LocalDensity.current
    val shiftStep by produceState(resumes, resumes) {
        while (true) {
            delay(SHIFT_INTERVAL_MS)
            value++
        }
    }
    val (shiftX, shiftY) = if (OLED_CARE) ShiftOrbit[shiftStep % ShiftOrbit.size] else (0 to 0)
    val shift by animateIntOffsetAsState(
        with(density) { IntOffset(shiftX.dp.roundToPx(), shiftY.dp.roundToPx()) },
        tween(2000),
        label = "shift",
    )

    val edgeMargin = with(density) { 40.dp.toPx() }
    val accent = if (look.accent == AccentMode.Fond) wallpaper?.accent ?: Cal.Nexus else Cal.Nexus
    MaterialTheme(colorScheme = darkColorScheme()) {
        CompositionLocalProvider(
            LocalBringIntoViewSpec provides remember(edgeMargin) { minimalScroll(edgeMargin) },
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = UiText),
            LocalAccent provides accent,
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .onPreviewKeyEvent {
                        val down = it.type == KeyEventType.KeyDown
                        if (down) keyPresses++
                        when {
                            !down && it.key == swallowKeyUp -> {
                                swallowKeyUp = null
                                true
                            }
                            // Swallow key-ups too while moving, e.g. the OK release from the menu
                            movingId != null -> !down || handleMoveKey(it.key)
                            else -> false
                        }
                    }
                    .drawWithContent {
                        drawContent()
                        if (dim > 0f) drawRect(Color.Black.copy(alpha = dim))
                    }
                    .drawBehind {
                        // The wallpaper brings its own light; the app-colour glow is for the plain black screen
                        if (wallpaper != null) return@drawBehind
                        drawRect(Background)
                        drawRect(
                            Brush.radialGradient(
                                0f to glow.copy(alpha = 0.9f),
                                0.45f to glow.copy(alpha = 0.3f),
                                1f to Color.Transparent,
                                // With a backdrop up top, the glow sits behind the shelves instead
                                center = Offset(size.width * 0.36f, size.height * 0.42f),
                                radius = size.width * 0.6f,
                            )
                        )
                        drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))))
                    }
            ) {
                val configuration = LocalConfiguration.current
                val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
                val screenSize = with(density) { Size(screenWidth, configuration.screenHeightDp.dp.toPx()) }
                // ZONE FIXE : le fond ne bouge jamais (ni défilement, ni assombrissement au scroll)
                LivingWallpaper(wallpaper, driftClock) { 0f }
                if (SeasonState.isChristmas) {
                    Box(Modifier.matchParentSize().christmasFrame())
                }
                if (SeasonState.isHalloween) {
                    Box(Modifier.matchParentSize().halloweenFrame())
                }
                val glassSource = wallpaper?.let { GlassSource(it.frosted, { wallpaperBounds(screenSize, driftClock.value) }) }
                CompositionLocalProvider(LocalGlassSource provides glassSource) {
                Column(Modifier.fillMaxSize()) {
                    // ---- Zone fixe : en-tête (logo, navigation, Wi-Fi, heure) et titre de page ----
                    FixedHeader(now, online, onTab = { tab ->
                        when (tab) {
                            NavTab.Home -> { refocus++ }
                            NavTab.Apps -> { scope.launch { scroll.animateScrollTo(scroll.maxValue); allAppsHead.requestFocusWhenAttached() } }
                            NavTab.Inputs -> launch(context, Intent("com.android.tv.action.VIEW_INPUTS"))
                            NavTab.Settings -> launch(context, Intent(android.provider.Settings.ACTION_SETTINGS))
                        }
                    }, Modifier.padding(start = EdgePadding, end = EdgePadding, top = 22.dp), onSearch = { searchOpen = true })
                    val movingHint = movingId?.let { id -> byPackage[id]?.label }?.let { "Déplacement : $it  ·  ◀ ▶ pour déplacer, OK pour terminer" }
                    val decoration = if (visible && movingHint == null && !guardMissing) {
                        when (SeasonState.current) {
                            Season.Noel -> christmasBackdrop()
                            Season.Halloween -> halloweenBackdrop()
                            Season.Cal -> Modifier
                        }
                    } else {
                        Modifier
                    }
                    // V0.8.1 : la bande décorée (168 dp) défile avec les rangées, pour que rien ne glisse « sous » elle ;
                    // seule la ligne de message (déplacement, avertissement) reste fixe quand elle est affichée
                    if (movingHint != null || guardMissing) Row(
                        Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(start = EdgePadding, end = EdgePadding, top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // V0.7 : plus de grand titre « Accueil famille » ; il ne reste que le nom de l'appli focalisée, à droite
                        Spacer(Modifier.weight(1f))
                        // Nom de l'appli focalisée (ou consigne de déplacement) : sur plaque HUD, lisible sur tous les fonds
                        if (guardMissing) {
                            Text(
                                "⚠ Bouton Accueil inactif · à réactiver dans Accessibilité › TV Home Lab",
                                color = Cal.Amber, fontSize = 12.sp, maxLines = 2,
                                modifier = Modifier.widthIn(max = 330.dp).hudPlate(Cal.Amber).padding(start = 14.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        // V0.7.3 : plus de plaque avec le nom de l'appli focalisée (le logo suffit) ; seule la consigne de déplacement reste
                        val label = movingHint.orEmpty()
                        if (label.isNotEmpty()) {
                            val accent = LocalAccent.current
                            Text(
                                if (movingHint != null) label else label.uppercase(java.util.Locale.FRANCE),
                                color = Cal.Text, fontSize = if (movingHint != null) 13.sp else 15.sp,
                                fontFamily = if (movingHint != null) UiText else UiTitle, fontWeight = FontWeight.SemiBold,
                                letterSpacing = if (movingHint != null) 0.sp else 1.5.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.hudPlate(accent).padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                            )
                        }
                    }
                    // ---- Zone mobile : seules les rangées défilent sous le focus ----
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(scroll)
                    ) {
                    val onFocused = { app: TvApp -> focusedApp = app }
                    // Palier de défilement, lancé juste après le défilement automatique du focus (sinon il l'annule)
                    fun scrollToStep(y: Int) { scope.launch { delay(60); scroll.animateScrollTo(y) } }
                    // Retour sur la rangée des applis : on remonte tout en haut (décor, titre et vignette entiers)
                    val onFavouriteFocused = { app: TvApp -> focusedApp = app; scrollToStep(0); Unit }
                    // Défilement par paliers : chaque rangée s'affiche entière, jamais coupée sous l'en-tête
                    val onAllAppsFocused = { app: TvApp -> focusedApp = app; scrollToStep(momentTitleY); Unit }
                    if (movingHint == null && !guardMissing) Box(Modifier.fillMaxWidth().height(168.dp).then(decoration))
                    Box(Modifier.fillMaxWidth().onGloballyPositioned { favTitleY = it.positionInParent().y.toInt() }) {
                        SectionTitle("Vos applications", Modifier.padding(start = EdgePadding, top = 8.dp))
                        // Emplacement d'une vignette personnelle (vide dans la version publique)
                        if (visible) Box(Modifier.matchParentSize().padding(end = EdgePadding, top = 8.dp), contentAlignment = Alignment.CenterEnd) {
                            PersonalBadgeSlot(now)
                        }
                    }
                    val topRow = favourites
                    val allAppsFirst = if (topRow.isEmpty()) firstTile else allAppsHead
                    Shelf(
                        topRow,
                        favouritesRow,
                        firstTile.takeIf { topRow.isNotEmpty() },
                        onLaunch,
                        { openMenu(MenuTarget(it, canMove = true)) },
                        onFavouriteFocused,
                        FavouriteTileWidth,
                        FavouriteTileHeight,
                    )
                    SectionTitle("En ce moment", Modifier.padding(start = EdgePadding, top = 2.dp)
                        .onGloballyPositioned { momentTitleY = it.positionInParent().y.toInt() })
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = EdgePadding, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth().onFocusChanged { if (it.hasFocus) scrollToStep(favTitleY) },
                    ) {
                        item(key = "meteo") {
                            WidgetCard(240.dp, "Météo · $WEATHER_CITY", R.drawable.tb_cloud, onClick = { weatherRefresh++ }) {
                                WeatherContent(weather, weatherFailed)
                            }
                        }
                        // V0.8.4 : dès qu'une carte a des éléments, chacun se choisit à part (avant : OK lançait le premier)
                        item(key = "animes") {
                            val list = anime
                            if (!list.isNullOrEmpty()) ItemsCard(310.dp, "Animés de la semaine · Crunchyroll", R.drawable.tb_apps) {
                                // L'épisode choisi est cherché dans Crunchyroll (sinon l'appli s'ouvre, avec un message)
                                AnimeContent(list, animeFailed, onPick = { ep ->
                                    SEARCH_TARGETS.firstOrNull { it.pkg == "com.crunchyroll.crunchyroid" }?.let { runSearch(context, it, ep.title) }
                                })
                            } else WidgetCard(310.dp, "Animés de la semaine · Crunchyroll", R.drawable.tb_apps, onClick = {
                                byPackage["com.crunchyroll.crunchyroid"]?.let(onLaunch)
                            }) { AnimeContent(list, animeFailed) }
                        }
                        item(key = "continuer") {
                            val list = watchNext
                            if (watchNextGranted && !list.isNullOrEmpty()) ItemsCard(310.dp, "Continuer le visionnage", R.drawable.tb_history) {
                                ContinueContent(list, true, onPick = { w -> w.intent?.let { launch(context, it) } })
                            } else WidgetCard(310.dp, "Continuer le visionnage", R.drawable.tb_history, onClick = {
                                if (!watchNextGranted) onRequestWatchNext()
                            }) { ContinueContent(list, watchNextGranted) }
                        }
                        item(key = "entrees") {
                            if (inputs.isNotEmpty()) ItemsCard(310.dp, "Entrées / HDMI", R.drawable.tb_device_tv) {
                                MiniTiles(inputs, "", onPick = onLaunch)
                            } else WidgetCard(310.dp, "Entrées / HDMI", R.drawable.tb_device_tv, onClick = {
                                launch(context, Intent("com.android.tv.action.VIEW_INPUTS"))
                            }) { MiniTiles(inputs, "Aucun appareil HDMI détecté") }
                        }
                        item(key = "apparence") {
                            AppearanceCard(look, seasonMode, season, bg, count = bgList?.let { selected(it, bg.excluded).size } ?: 0,
                                onOpen = { lookOpen = true })
                        }
                        item(key = "reglages") {
                            QuickSettingsCard(onOpen = { action -> launch(context, Intent(action)) })
                        }
                        if (recent.isNotEmpty()) item(key = "recents") {
                            ItemsCard(310.dp, "Récemment utilisées", R.drawable.tb_history) {
                                MiniTiles(recent, "", onPick = onLaunch)
                            }
                        }
                    }
                    SectionTitle("Toutes les applis", Modifier.padding(start = EdgePadding, top = 2.dp))
                    Shelf(
                        // Settings only once the apps are in: a lazy row keeps its first visible item when the list
                        // changes, so a row that started as just [Settings] would stay scrolled to the end
                        if (others.isEmpty()) emptyList() else others + settingsTile,
                        allAppsRow,
                        allAppsFirst,
                        onLaunch,
                        { if (it.packageName != SETTINGS_TILE) openMenu(MenuTarget(it, canMove = true)) },
                        onAllAppsFocused,
                    )
                    Spacer(Modifier.height(40.dp).christmasFooter().halloweenFooter())
                    // Marge de fin : permet le palier « Toutes les applis » (favoris entièrement sortis, jamais coupés)
                    Spacer(Modifier.height(220.dp))
                    }
                }
                }
            }
        }

        if (searchOpen) CompositionLocalProvider(
            LocalAccent provides accent,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = UiText),
        ) {
            SearchOverlay(apps = apps, onLaunchApp = onLaunch, onDismiss = { searchOpen = false })
        }

        if (lookOpen) CompositionLocalProvider(
            LocalAccent provides accent,
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = UiText),
        ) {
            AppearanceScreen(
                mode = seasonMode,
                season = season,
                look = look,
                bg = bg,
                images = bgList,
                imageAccess = hasImageAccess(context),
                currentAccent = accent,
                trimStatus = trimLabel(lastTrim),
                onTrimNow = { scope.launch { lastTrim = Optimizer.trim(context, apps.map { it.packageName }) } },
                onMode = { seasonMode = it; saveSeasonMode(context, it) },
                onLook = { look = it; saveLook(context, it) },
                onBg = {
                    bg = it
                    saveBgSettings(context, it)
                    // Geek et Photos lisent les images de la TV : Android demande l'accès (fenêtre) si besoin
                    if (it.source != BgSource.Cal && !hasImageAccess(context)) onRequestImages()
                },
                onDismiss = { lookOpen = false },
            )
        }

        menu?.let { (app, canMove) ->
            val isFavourite = app.packageName in favouriteIds
            AppMenu(
                app = app,
                backdrop = menuBackdrop,
                isFavourite = isFavourite,
                canMove = canMove,
                onDismiss = { menu = null },
                onMove = {
                    menu = null
                    movingId = app.packageName
                },
                onToggleFavourite = {
                    menu = null
                    updateFavourites(if (isFavourite) favouriteIds - app.packageName else favouriteIds + app.packageName)
                    // The focused tile just jumped rows (or vanished); start again from the first tile
                    refocus++
                },
                onAppInfo = {
                    menu = null
                    onAppInfo(app)
                },
            )
        }
    }
}

private fun LazyListState.isFullyVisible(index: Int): Boolean {
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return false
    return item.offset >= 0 && item.offset + item.size <= info.viewportEndOffset - info.afterContentPadding
}

// Retries for a few frames: freshly composed tiles aren't attached immediately
private suspend fun FocusRequester.requestFocusWhenAttached() {
    repeat(30) {
        withFrameNanos { }
        try {
            requestFocus()
            return
        } catch (e: IllegalStateException) {
            // not attached yet, try next frame
        }
    }
}

@Composable
private fun ShelfLabel(text: String) {
    Text(
        text,
        color = TextPrimary.copy(alpha = 0.92f),
        fontSize = 19.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = EdgePadding, top = 14.dp),
    )
}

// Opens over a blurred capture of the screen, like tvOS context menus
@Composable
private fun AppMenu(
    app: TvApp,
    backdrop: ImageBitmap?,
    isFavourite: Boolean,
    canMove: Boolean,
    onDismiss: () -> Unit,
    onMove: () -> Unit,
    onToggleFavourite: () -> Unit,
    onAppInfo: () -> Unit,
) {
    val firstItem = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstItem.requestFocusWhenAttached() }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            val bounds = with(LocalDensity.current) { Rect(0f, 0f, maxWidth.toPx(), maxHeight.toPx()) }
            if (backdrop != null) {
                Image(backdrop, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
            }
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
            CompositionLocalProvider(LocalGlassSource provides backdrop?.let { GlassSource(it, { bounds }) }) {
                Column(
                    Modifier
                        .width(360.dp)
                        .glass(MenuShape)
                        .padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)) {
                        Image(app.image, contentDescription = null, modifier = Modifier.size(32.dp), contentScale = ContentScale.Fit)
                        Spacer(Modifier.width(12.dp))
                        Text(app.label, color = TextPrimary, fontSize = 20.sp, fontFamily = UiDisplay, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    val itemModifier = Modifier.fillMaxWidth()
                    if (canMove) Pill(null, "Déplacer", onMove, itemModifier.focusRequester(firstItem), fillWidth = true)
                    Pill(
                        null,
                        if (isFavourite) "Retirer des favoris" else "Ajouter aux favoris",
                        onToggleFavourite,
                        if (canMove) itemModifier else itemModifier.focusRequester(firstItem),
                        fillWidth = true,
                    )
                    Pill(null, "Infos sur l’appli", onAppInfo, itemModifier, fillWidth = true)
                }
            }
        }
    }
}

// Compose's TV default pins the focused item 30% from the edge, which scrolls the header away.
// Scroll only when the item would leave the screen, keeping a margin so the focus scale isn't clipped.
@OptIn(ExperimentalFoundationApi::class)
private fun minimalScroll(margin: Float) = object : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val start = offset - margin
        val end = offset + size + margin
        return when {
            start < 0 -> start
            end > containerSize -> end - containerSize
            else -> 0f
        }
    }
}

// Ticks on the minute boundary
@Composable
private fun rememberNow(): LocalDateTime {
    val now by produceState(LocalDateTime.now()) {
        while (true) {
            value = LocalDateTime.now()
            delay(60_000 - System.currentTimeMillis() % 60_000)
        }
    }
    return now
}
@Composable
private fun Pill(
    @DrawableRes icon: Int?,
    label: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false,
) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        modifier = modifier.onFocusChanged { focused = it.isFocused },
        shape = ClickableSurfaceDefaults.shape(CircleShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = Color.Transparent,
            contentColor = TextPrimary,
            focusedContainerColor = Color.White,
            focusedContentColor = Color.Black,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.08f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow(Color.White.copy(alpha = 0.25f), 12.dp)),
    ) {
        Row(
            Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .glass(CircleShape, enabled = !focused)
                .padding(horizontal = if (label == null) 11.dp else 20.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
            }
            if (icon != null && label != null) Spacer(Modifier.width(8.dp))
            if (label != null) Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// No container: tiles float and run off the screen edge, like tvOS rows
@Composable
private fun Shelf(
    apps: List<TvApp>,
    state: LazyListState,
    firstTile: FocusRequester?,
    onLaunch: (TvApp) -> Unit,
    onMenu: (TvApp) -> Unit,
    onFocused: (TvApp) -> Unit,
    tileWidth: Dp = TileWidth,
    tileHeight: Dp = TileHeight,
    // Where Down goes from any tile in this row (the next row's first tile)
    down: FocusRequester? = null,
) {
    if (apps.isEmpty()) return
    LazyRow(
        state = state,
        // Vertical room for the focus scale and glow
        contentPadding = PaddingValues(horizontal = EdgePadding, vertical = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
            val requester = if (index == 0) firstTile else null
            AppTile(
                app = app,
                onClick = { onLaunch(app) },
                onLongClick = { onMenu(app) },
                width = tileWidth,
                height = tileHeight,
                modifier = Modifier
                    .then(if (down != null) Modifier.focusProperties { this.down = down } else Modifier)
                    .then(if (requester != null) Modifier.focusRequester(requester) else Modifier)
                    .onFocusChanged { if (it.isFocused) onFocused(app) },
            )
        }
    }
}

// Tuile bannière : logo de l'appli recadré en bandeau, coins arrondis, liseré à la couleur de la marque.
// Au focus : contour accent CAL net (pas de halo flou, règles PERF) et léger agrandissement.
@Composable
private fun AppTile(
    app: TvApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    width: Dp,
    height: Dp,
    modifier: Modifier,
) {
    val accent = LocalAccent.current
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier.size(width, height).christmasTileTrim().halloweenTileTrim(),
        shape = ClickableSurfaceDefaults.shape(TileShape),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = if (app.hasBanner) Color.Transparent else Cal.Bg.copy(alpha = 0.78f),
            focusedContainerColor = if (app.hasBanner) Color.Transparent else Cal.SurfaceHi,
            contentColor = Cal.Text, focusedContentColor = Cal.Text,
        ),
        border = ClickableSurfaceDefaults.border(
            border = Border(BorderStroke(1.5.dp, app.glow.copy(alpha = 0.75f)), shape = TileShape),
            focusedBorder = Border(BorderStroke(3.dp, accent), shape = TileShape),
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.07f),
    ) {
        if (app.hasBanner) {
            Image(app.image, contentDescription = app.label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            // Applis sans bannière et entrées HDMI : icône + nom sur une ligne
            Row(Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(app.image, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(height * 0.5f))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(app.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (app.detail != null) Text(app.detail, color = Cal.TextDim, fontSize = 10.sp, maxLines = 1)
                }
            }
        }
    }
}
