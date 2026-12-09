package com.glucoseforwatch.wear.data

import android.content.Context
import com.glucoseforwatch.wear.R

/**
 * The phone sends refresh messages as French text (feature/sync SyncMessageCatalog, source errors).
 * Known texts are shown in the watch language; unknown ones are shown as received.
 */
internal object PhoneMessageText {
    private const val DEGRADED_SUFFIX = "Mode dégradé montre actif (< 20 % batterie) : cadence réduite."

    private val known =
        mapOf(
            "Actualisation..." to R.string.phone_refresh_in_progress,
            "Aucune nouvelle mesure" to R.string.phone_no_new_reading,
            "Téléphone à jour ; liaison montre indisponible pour l’envoi." to R.string.phone_watch_link_unavailable,
            "Délai dépassé pendant la synchronisation." to R.string.phone_sync_timeout,
            "Erreur inconnue" to R.string.phone_unknown_error,
            "La synchronisation a besoin de votre attention." to R.string.phone_sync_needs_attention,
            "Aucune mesure Dexcom disponible." to R.string.phone_no_dexcom_reading,
            "Aucune source glucose configurée." to R.string.phone_no_source,
            "Autorisation Bluetooth manquante." to R.string.phone_bluetooth_permission,
            "Bluetooth désactivé." to R.string.phone_bluetooth_off,
            "Capteur introuvable." to R.string.phone_sensor_not_found,
            "Capteur trouvé, en attente de la première lecture." to R.string.phone_sensor_waiting,
            "Connexion Dexcom refusée." to R.string.phone_dexcom_refused,
            "Date de la mesure Dexcom manquante." to R.string.phone_dexcom_missing_date,
            "Dexcom est temporairement indisponible." to R.string.phone_dexcom_unavailable,
            "Identifiants Dexcom invalides." to R.string.phone_dexcom_bad_account,
            "Valeur glucose Dexcom manquante." to R.string.phone_dexcom_missing_value,
        )

    fun localize(context: Context, message: String): String {
        if (message.endsWith(" $DEGRADED_SUFFIX")) {
            val base = message.removeSuffix(" $DEGRADED_SUFFIX")
            return localize(context, base) + " " + context.getString(R.string.phone_degraded_suffix)
        }
        return known[message]?.let(context::getString) ?: message
    }
}
