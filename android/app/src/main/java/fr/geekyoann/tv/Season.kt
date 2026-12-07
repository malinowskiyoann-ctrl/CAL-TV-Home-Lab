package fr.geekyoann.tv

// Thèmes de saison (V0.8) : Noël et Halloween coexistent dans la même appli.
// La saison active se choisit à l'exécution : automatiquement selon la date, ou à la main (carte « Thème »).
// Les décorations (ChristmasTrim, HalloweenTrim…) lisent SeasonState : une seule est dessinée à la fois.

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import java.time.LocalDate
import java.time.MonthDay

enum class Season(val label: String) { Cal("CAL"), Noel("Noël"), Halloween("Halloween") }

enum class SeasonMode(val label: String, val forced: Season?) {
    Auto("Auto", null), Cal("CAL", Season.Cal), Noel("Noël", Season.Noel), Halloween("Halloween", Season.Halloween)
}

// Périodes automatiques (bornes incluses)
private val HalloweenFrom = MonthDay.of(10, 15)
private val HalloweenTo = MonthDay.of(11, 2)
private val ChristmasFrom = MonthDay.of(12, 1)
private val ChristmasTo = MonthDay.of(1, 6)

fun seasonForDate(date: LocalDate): Season {
    val d = MonthDay.from(date)
    return when {
        !d.isBefore(HalloweenFrom) && !d.isAfter(HalloweenTo) -> Season.Halloween
        !d.isBefore(ChristmasFrom) || !d.isAfter(ChristmasTo) -> Season.Noel
        else -> Season.Cal
    }
}

fun resolveSeason(mode: SeasonMode, date: LocalDate): Season = mode.forced ?: seasonForDate(date)

/** Saison affichée. État Compose : les décorations se redessinent quand elle change. */
object SeasonState {
    var current by mutableStateOf(Season.Cal)
    val isChristmas: Boolean get() = current == Season.Noel
    val isHalloween: Boolean get() = current == Season.Halloween
}

private const val PREFS = "geekyoann"
private const val KEY_SEASON = "season_mode"

fun loadSeasonMode(context: Context): SeasonMode {
    val stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_SEASON, null)
    val fallback = BuildConfig.DEFAULT_SEASON_MODE
    return SeasonMode.entries.firstOrNull { it.name.equals(stored ?: fallback, ignoreCase = true) } ?: SeasonMode.Auto
}

fun saveSeasonMode(context: Context, mode: SeasonMode) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_SEASON, mode.name).apply()
}

/** Fond fixe d'un thème de saison (assets/season/…) ; null pour CAL = les fonds choisis par l'utilisateur. */
fun seasonBackground(season: Season): BgRef? = when (season) {
    Season.Noel -> BgRef.Asset("season/noel.jpg")
    Season.Halloween -> BgRef.Asset("season/halloween.jpg")
    Season.Cal -> null
}

/** Saison active hors de l'écran d'accueil (économiseur) : même règle que l'accueil. */
fun currentSeason(context: Context): Season = resolveSeason(loadSeasonMode(context), LocalDate.now())
