package com.js.smartvolt.asiste.session

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import java.util.UUID

/**
 * Identidad estable del dispositivo.
 *
 * Se usa [Settings.Secure.ANDROID_ID], que desde Android 8 depende de la firma de la app
 * y del dispositivo (no cambia al reinstalar la app ni al actualizar). Si no está disponible,
 * se genera un UUID y se persiste como respaldo.
 *
 * Nota de seguridad: un `deviceId` por sí solo NO impide que alguien use otro teléfono.
 * El backend debe guardar y validar este valor (tabla usuario-dispositivo). La app solo
 * aporta el identificador y aplica la regla localmente mientras no exista la API.
 */
object DeviceIdentity {
    private const val PREFS = "asiste_dispositivo"
    private const val KEY_ID = "device_id"

    fun id(context: Context): String {
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)

        prefs.getString(KEY_ID, null)?.let { return it }

        val nuevo = generarId(context)
        prefs.edit().putString(KEY_ID, nuevo).apply()
        return nuevo
    }

    @SuppressLint("HardwareIds")
    private fun generarId(context: Context): String {
        val androidId = runCatching {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        }.getOrNull()

        return if (!androidId.isNullOrBlank() && androidId != "9774d56d682e549c") {
            "android-$androidId"
        } else {
            "uuid-${UUID.randomUUID()}"
        }
    }
}
