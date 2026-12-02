package com.js.smartvolt.asiste.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.js.smartvolt.asiste.model.data.local.UsuarioDAO
import com.js.smartvolt.asiste.security.PasswordHasher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface OlvideEstado {
    data object Idle : OlvideEstado
    data object Cargando : OlvideEstado
    data class Pregunta(
        val correo: String,
        val pregunta: String,
        val error: String? = null,
        val guardando: Boolean = false
    ) : OlvideEstado
    data class Listo(val correo: String, val mensaje: String) : OlvideEstado
    data class Error(val mensaje: String) : OlvideEstado
}

class OlvideClaveViewModel(private val dao: UsuarioDAO) : ViewModel() {

    private val _estado = MutableStateFlow<OlvideEstado>(OlvideEstado.Idle)
    val estado: StateFlow<OlvideEstado> = _estado.asStateFlow()

    fun buscarCuenta(correo: String) {
        val limpio = correo.trim().lowercase()

        if (limpio.isBlank()) {
            _estado.value = OlvideEstado.Error("Ingresa tu correo")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(limpio).matches()) {
            _estado.value = OlvideEstado.Error("Correo inválido")
            return
        }

        viewModelScope.launch {
            _estado.value = OlvideEstado.Cargando
            val cuenta = dao.getByCorreo(limpio)

            _estado.value = when {
                cuenta == null || !cuenta.activo ->
                    OlvideEstado.Error(
                        "No encontramos una cuenta activa con ese correo. " +
                                "Verifica el dato o contacta al administrador."
                    )

                cuenta.preguntaSeguridad.isBlank() ||
                        cuenta.respuestaSeguridadHash.isBlank() ->
                    OlvideEstado.Error(
                        "Esta cuenta aún no tiene configurada una pregunta de seguridad. " +
                                "Inicia sesión y configúrala en Configuración > Seguridad, " +
                                "o pide al administrador que restablezca tu contraseña."
                    )

                else -> OlvideEstado.Pregunta(limpio, cuenta.preguntaSeguridad)
            }
        }
    }

    fun restablecer(
        respuesta: String,
        nueva: String,
        confirmar: String
    ) {
        val actual = _estado.value as? OlvideEstado.Pregunta ?: return

        val respuestaNormalizada = normalizarRespuesta(respuesta)
        val errorValidacion = when {
            respuestaNormalizada.isBlank() -> "Ingresa la respuesta de seguridad."
            nueva.length < 8 -> "La nueva contraseña debe tener al menos 8 caracteres."
            nueva != confirmar -> "Las contraseñas nuevas no coinciden."
            else -> null
        }
        if (errorValidacion != null) {
            _estado.value = actual.copy(error = errorValidacion, guardando = false)
            return
        }

        viewModelScope.launch {
            _estado.value = actual.copy(error = null, guardando = true)

            val cuenta = dao.getByCorreo(actual.correo)
            if (cuenta == null || !cuenta.activo) {
                _estado.value = OlvideEstado.Error(
                    "La cuenta ya no está disponible. Contacta al administrador."
                )
                return@launch
            }

            val respuestaOk = withContext(Dispatchers.Default) {
                PasswordHasher.verify(
                    respuestaNormalizada,
                    cuenta.respuestaSeguridadHash
                )
            }
            if (!respuestaOk) {
                _estado.value = actual.copy(
                    error = "La respuesta de seguridad no es correcta.",
                    guardando = false
                )
                return@launch
            }

            val repetida = withContext(Dispatchers.Default) {
                PasswordHasher.verify(nueva, cuenta.passwordHash)
            }
            if (repetida) {
                _estado.value = actual.copy(
                    error = "La nueva contraseña debe ser diferente de la anterior.",
                    guardando = false
                )
                return@launch
            }

            val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(nueva) }
            dao.actualizarPassword(cuenta.id, hash)

            _estado.value = OlvideEstado.Listo(
                correo = actual.correo,
                mensaje = "Tu contraseña fue actualizada. Ya puedes iniciar sesión con la nueva clave."
            )
        }
    }

    fun reset() {
        _estado.value = OlvideEstado.Idle
    }

    private fun normalizarRespuesta(respuesta: String): String =
        respuesta.trim().lowercase()
}

class OlvideClaveViewModelFactory(private val dao: UsuarioDAO) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return OlvideClaveViewModel(dao) as T
    }
}
