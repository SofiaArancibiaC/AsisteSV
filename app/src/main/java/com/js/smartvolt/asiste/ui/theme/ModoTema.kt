package com.js.smartvolt.asiste.ui.theme

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Opciones de tema disponibles para el usuario. */
enum class ModoTema(val etiqueta: String) {
    SISTEMA("Sistema"),
    CLARO("Claro"),
    OSCURO("Oscuro")
}

/**
 * Guarda y expone el modo de tema elegido por el usuario.
 * La preferencia se persiste en SharedPreferences y sobrevive al cierre de la app.
 */
object ThemeManager {
    private const val PREFS = "asiste_preferencias"
    private const val KEY_MODO = "modo_tema"

    private var prefs: SharedPreferences? = null

    private val _modo = MutableStateFlow(ModoTema.SISTEMA)
    val modo: StateFlow<ModoTema> = _modo.asStateFlow()

    /** Debe llamarse una sola vez al iniciar la app (AsisteApp.onCreate). */
    fun init(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs = p

        val guardado = p.getString(KEY_MODO, ModoTema.SISTEMA.name)
        _modo.value = runCatching {
            ModoTema.valueOf(guardado ?: ModoTema.SISTEMA.name)
        }.getOrDefault(ModoTema.SISTEMA)
    }

    fun set(modo: ModoTema) {
        _modo.value = modo
        prefs?.edit()?.putString(KEY_MODO, modo.name)?.apply()
    }
}
