package com.js.smartvolt.asiste.session

import android.content.Context

/**
 * Vinculación cuenta ↔ dispositivo.
 *
 * Regla: cada cuenta puede estar vinculada a **un** dispositivo (el primero desde el que
 * inicia sesión con contraseña). Si más adelante intenta entrar desde otro equipo, se bloquea
 * hasta que un administrador lo autorice.
 *
 * Por ahora se persiste en SharedPreferences porque la app trabaja offline. Cuando exista la
 * API, reemplaza el cuerpo de estos métodos por llamadas al backend; la regla de negocio no cambia.
 */
object DeviceBindingStore {
    private const val PREFS = "asiste_vinculos"
    private const val PREFIX_DEVICE = "device_"
    private const val PREFIX_FECHA = "fecha_"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** `deviceId` al que está amarrada la cuenta, o null si nunca se ha vinculado. */
    fun dispositivoDe(context: Context, codigo: String): String? =
        prefs(context).getString(PREFIX_DEVICE + codigo, null)

    fun fechaVinculacion(context: Context, codigo: String): Long =
        prefs(context).getLong(PREFIX_FECHA + codigo, 0L)

    fun estaVinculadaAOtroEquipo(context: Context, codigo: String): Boolean {
        val guardado = dispositivoDe(context, codigo) ?: return false
        return guardado != DeviceIdentity.id(context)
    }

    fun estaVinculadaAEquipoActual(context: Context, codigo: String): Boolean =
        dispositivoDe(context, codigo) == DeviceIdentity.id(context)

    /** Vincula la cuenta al equipo actual si aún no tiene vínculo. */
    fun vincular(context: Context, codigo: String) {
        prefs(context).edit()
            .putString(PREFIX_DEVICE + codigo, DeviceIdentity.id(context))
            .putLong(PREFIX_FECHA + codigo, System.currentTimeMillis())
            .apply()
    }

    /** Solo para pruebas / administración: elimina el vínculo de esa cuenta. */
    fun desvincular(context: Context, codigo: String) {
        prefs(context).edit()
            .remove(PREFIX_DEVICE + codigo)
            .remove(PREFIX_FECHA + codigo)
            .apply()
    }

    fun limpiarTodo(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
