package com.js.smartvolt.asiste.session

import android.content.Context

/**
 * Preferencia local para recordar únicamente el correo con el que se inició sesión.
 * La contraseña nunca se guarda aquí.
 */
object LoginPreferences {
    private const val PREFS = "login_preferences"
    private const val KEY_CORREO = "correo_recordado"

    fun correoRecordado(context: Context): String? =
        prefs(context).getString(KEY_CORREO, null)?.takeIf { it.isNotBlank() }

    fun guardar(context: Context, correo: String) {
        prefs(context).edit().putString(KEY_CORREO, correo.trim()).apply()
    }

    fun limpiar(context: Context) {
        prefs(context).edit().remove(KEY_CORREO).apply()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
