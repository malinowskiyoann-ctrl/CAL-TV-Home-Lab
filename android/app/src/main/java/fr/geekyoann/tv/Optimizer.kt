package fr.geekyoann.tv

// Allègement de la TV (V0.8.4) : ferme les applis restées en mémoire en arrière-plan quand la mémoire libre baisse.
// Moyen : ActivityManager.killBackgroundProcesses (permission « normale » KILL_BACKGROUND_PROCESSES, sans root).
// Android ne ferme que des processus en arrière-plan : jamais l'appli à l'écran, ni un service système persistant.
// Rien n'est désinstallé, désactivé ni effacé : une appli fermée redémarre normalement au prochain lancement
// (elle repart de son écran d'accueil). Aucune commande inverse n'est donc nécessaire.
// Relevé du 2026-12-06 [OBS] : YouTube gardait 300 Mo en arrière-plan.

import android.app.ActivityManager
import android.content.Context
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Mémoire disponible sous laquelle l'allègement automatique se déclenche au retour sur l'accueil. */
private const val AUTO_THRESHOLD_MB = 500
/** Au plus un allègement automatique par période. */
private const val AUTO_MIN_INTERVAL_MS = 10 * 60_000L

/** Applis non lançables mais lourdes et inutiles quand TV Home Lab est l'accueil (relevé du 2026-12-06). */
// (Le launcher Google, 60 Mo, n'en fait pas partie : c'est une appli d'accueil, exclue plus bas.)
private val EXTRA_PACKAGES = listOf(
    "com.google.android.tvrecommendations",
)

class TrimResult(val freedMb: Int, val availMb: Int, val packages: Int, val at: Long = System.currentTimeMillis())

object Optimizer {
    private var lastAuto = 0L

    fun availableMb(context: Context): Int {
        val info = ActivityManager.MemoryInfo()
        context.getSystemService(ActivityManager::class.java).getMemoryInfo(info)
        return (info.availMem / (1024 * 1024)).toInt()
    }

    /** Ferme les processus en arrière-plan des applis données (et des extras), sauf TV Home Lab. */
    suspend fun trim(context: Context, appPackages: Collection<String>): TrimResult = withContext(Dispatchers.IO) {
        val am = context.getSystemService(ActivityManager::class.java)
        val before = availableMb(context)
        // Jamais une appli d'accueil : fermée, Android la relance aussitôt au premier plan (vu sur l'émulateur)
        val homes = context.packageManager.queryIntentActivities(
            android.content.Intent(android.content.Intent.ACTION_MAIN).addCategory(android.content.Intent.CATEGORY_HOME), 0,
        ).map { it.activityInfo.packageName }.toSet()
        val targets = (appPackages + EXTRA_PACKAGES).distinct().filter { it != context.packageName && it !in homes }
        for (p in targets) runCatching { am.killBackgroundProcesses(p) }
        // Le noyau rend la mémoire en quelques centaines de ms
        delay(1500)
        val after = availableMb(context)
        Log.i("TVHomeLabPerf", "allègement : ${targets.size} applis, $before → $after Mo disponibles")
        TrimResult((after - before).coerceAtLeast(0), after, targets.size)
    }

    /** Allègement automatique : seulement si la mémoire est basse et pas plus d'une fois toutes les 10 min. */
    suspend fun autoTrimIfNeeded(context: Context, appPackages: Collection<String>): TrimResult? {
        if (SystemClock.elapsedRealtime() - lastAuto < AUTO_MIN_INTERVAL_MS && lastAuto != 0L) return null
        if (availableMb(context) >= AUTO_THRESHOLD_MB) return null
        lastAuto = SystemClock.elapsedRealtime()
        return trim(context, appPackages)
    }
}

fun trimLabel(r: TrimResult?): String = when {
    r == null -> "Pas encore d’allègement depuis le démarrage de l’accueil."
    else -> {
        // LocalTime.ofInstant n'existe pas sur Android 11 (plantage vu sur l'émulateur) : on passe par LocalDateTime
        val t = java.time.LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(r.at), java.time.ZoneId.systemDefault())
        "Dernier allègement à ${t.format(java.time.format.DateTimeFormatter.ofPattern("HH'h'mm"))} : ${r.freedMb} Mo libérés, ${r.availMb} Mo disponibles."
    }
}
