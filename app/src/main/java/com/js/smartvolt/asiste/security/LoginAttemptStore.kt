package com.js.smartvolt.asiste.security

import android.content.Context

/**
 * Bloqueo local y temporal tras varios intentos fallidos de contraseña.
 * No reemplaza una protección de backend, pero evita ataques de fuerza bruta
 * simples sobre la pantalla de login.
 */
object LoginAttemptStore {
    private const val PREFS = "asiste_login_intentos"
    private const val MAX_INTENTOS = 5
    private const val BLOQUEO_MS = 60_000L

    fun segundosBloqueo(context: Context, correo: String): Long {
        val hasta = prefs(context).getLong(clave(correo, "hasta"), 0L)
        val restante = hasta - System.currentTimeMillis()
        return if (restante > 0) (restante + 999) / 1000 else 0L
    }

    fun registrarFallo(context: Context, correo: String) {
        val prefs = prefs(context)
        val ahora = System.currentTimeMillis()
        val hasta = prefs.getLong(clave(correo, "hasta"), 0L)
        var intentos = prefs.getInt(clave(correo, "intentos"), 0)
        if (hasta in 1..ahora) {
            intentos = 0
            prefs.edit().putInt(clave(correo, "intentos"), 0).apply()
        }
        intentos += 1
        val editor = prefs.edit().putInt(clave(correo, "intentos"), intentos)
        if (intentos >= MAX_INTENTOS) {
            editor.putLong(clave(correo, "hasta"), ahora + BLOQUEO_MS)
            editor.putInt(clave(correo, "intentos"), 0)
        }
        editor.apply()
    }

    fun limpiar(context: Context, correo: String) {
        prefs(context).edit()
            .remove(clave(correo, "intentos"))
            .remove(clave(correo, "hasta"))
            .apply()
    }

    private fun clave(correo: String, sufijo: String): String =
        correo.trim().lowercase().replace("@", "_at_") + "_$sufijo"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
