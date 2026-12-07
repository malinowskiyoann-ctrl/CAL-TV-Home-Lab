package fr.geekyoann.tv

import androidx.compose.runtime.Composable
import java.time.LocalDateTime

/**
 * Emplacement d'une vignette personnelle à droite du titre « Vos applications ».
 * Version standard : n'affiche rien. Une version privée peut être compilée à la place
 * (src/personal, activée par tvhomelab.personalBadge=true dans android/local.properties).
 */
@Composable
@Suppress("UNUSED_PARAMETER")
internal fun PersonalBadgeSlot(now: LocalDateTime) {
}
