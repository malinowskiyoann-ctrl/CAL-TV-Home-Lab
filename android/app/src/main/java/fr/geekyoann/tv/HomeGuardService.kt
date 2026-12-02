package fr.geekyoann.tv

// V0.5 — Garde du bouton Accueil.
// Sur la MiTV-MSSP3, le launcher Google déclare une priorité système (2) qui l'emporte toujours sur l'accueil
// choisi par l'utilisateur, et ADB ne peut pas désactiver son écran (SecurityException, voir PERF/ROLLBACK).
// Ce service d'accessibilité MINIMAL :
//  - ne reçoit que les changements de fenêtre du paquet com.google.android.tvlauncher (filtre dans la config XML) ;
//  - ne lit AUCUN contenu d'écran (canRetrieveWindowContent=false) ;
//  - quand l'écran d'accueil Google (.MainActivity) passe au premier plan, ouvre TV Home Lab à la place.
// Le panneau Entrées (touche Source), qui appartient au même paquet, n'est pas intercepté.
// Désactivation : retirer le service de enabled_accessibility_services (voir ROLLBACK_PLAN).

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class HomeGuardService : AccessibilityService() {
    private var lastRedirect = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        // Juste après le démarrage de la TV, le launcher Google a pu s'afficher avant que ce service soit prêt
        if (SystemClock.elapsedRealtime() < 5 * 60_000L) openHomeLab("démarrage")
        // Après une mise à jour, Android coupe puis relance ce service : l'appui sur Accueil fait pendant ce temps
        // affichait l'accueil Google. On ramène donc TV Home Lab si la mise à jour date de moins de 2 minutes.
        val updated = runCatching { packageManager.getPackageInfo(packageName, 0).lastUpdateTime }.getOrDefault(0L)
        if (System.currentTimeMillis() - updated < 2 * 60_000L) openHomeLab("mise à jour")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (event.packageName != GOOGLE_LAUNCHER) return
        if (event.className?.toString() != GOOGLE_HOME_ACTIVITY) return
        openHomeLab("accueil Google affiché")
    }

    private fun openHomeLab(why: String) {
        val now = SystemClock.elapsedRealtime()
        if (now - lastRedirect < 700) return // anti-rebond
        lastRedirect = now
        Log.i("GeekYoannHome", "Redirection vers TV Home Lab ($why)")
        startActivity(
            Intent(this, MainActivity::class.java)
                .addCategory(Intent.CATEGORY_HOME)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        )
    }

    override fun onInterrupt() {}

    companion object {
        /**
         * Vrai si TV Home Lab détient le rôle d'accueil mais que ce service est coupé (ex. après un « Forcer l'arrêt »,
         * qu'Android 11 traite en désactivant les services d'accessibilité de l'appli). Dans ce cas la touche Accueil
         * retombe sur Google : l'accueil affiche un avertissement.
         */
        fun isGuardMissing(context: android.content.Context): Boolean {
            val roles = context.getSystemService(android.app.role.RoleManager::class.java)
            val holdsHome = runCatching { roles.isRoleHeld(android.app.role.RoleManager.ROLE_HOME) }.getOrDefault(false)
            if (!holdsHome) return false
            val enabled = android.provider.Settings.Secure.getString(context.contentResolver, "enabled_accessibility_services").orEmpty()
            return !enabled.contains("${context.packageName}/") 
        }

        const val GOOGLE_LAUNCHER = "com.google.android.tvlauncher"
        const val GOOGLE_HOME_ACTIVITY = "com.google.android.tvlauncher.MainActivity"
    }
}
