package fr.geekyoann.tv

// Basé sur product-noob/android-tv-launcher (MIT, © 2026 Prince Jain), allégé pour TV Home Lab :
// pas de bascule HDMI au démarrage, pas de service en arrière-plan, pas de « kill » avant lancement.

import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private var reloadKey by mutableIntStateOf(0)
    private var homePresses by mutableIntStateOf(0)
    private var resumes by mutableIntStateOf(0)
    // Faux quand une autre appli ou une entrée HDMI est au premier plan : l'accueil met ses minuteries en pause
    // et libère ses images
    private var onScreen by mutableStateOf(false)
    private var permissionTick by mutableIntStateOf(0)
    // « Continuer le visionnage » : Android affiche sa propre fenêtre d'autorisation, l'utilisateur décide
    private val askWatchNext = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {
        permissionTick++
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            reloadKey++
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Retour : si TV Home Lab est l'accueil, il ne fait rien (on est déjà à la racine) ;
        // sinon (appli indépendante), il quitte normalement. Réévalué à chaque appui.
        onBackPressedDispatcher.addCallback(this) { if (!isDefaultHome()) finish() }

        registerReceiver(packageReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        })

        setContent {
            HomeScreen(
                reloadKey = reloadKey,
                homePresses = homePresses,
                resumes = resumes,
                visible = onScreen,
                onLaunch = { launch(this, it.launchIntent) },
                onAppInfo = { app ->
                    launch(this, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}")))
                },
                onRequestWatchNext = { askWatchNext.launch(PERM_TV_LISTINGS) },
                onRequestImages = { askWatchNext.launch(PERM_READ_IMAGES) },
                permissionTick = permissionTick,
            )
        }
    }

    private fun isDefaultHome(): Boolean {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return packageManager.resolveActivity(home, 0)?.activityInfo?.packageName == packageName
    }

    // Accueil pressé alors qu'on est déjà sur l'accueil : retour à la première tuile
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        homePresses++
    }

    override fun onStart() {
        super.onStart()
        onScreen = true
    }

    override fun onResume() {
        super.onResume()
        resumes++
    }

    override fun onStop() {
        onScreen = false
        super.onStop()
    }

    override fun onDestroy() {
        unregisterReceiver(packageReceiver)
        super.onDestroy()
    }
}

fun launch(context: Context, intent: Intent) {
    try {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: ActivityNotFoundException) {
        Log.w("GeekYoann", "Aucune activité pour $intent", e)
    }
}
