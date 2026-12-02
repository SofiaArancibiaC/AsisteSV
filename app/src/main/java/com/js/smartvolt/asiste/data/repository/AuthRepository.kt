package com.js.smartvolt.asiste.data.repository

import android.content.Context
import com.js.smartvolt.asiste.model.admin.Usuario
import com.js.smartvolt.asiste.model.data.local.UsuarioDAO
import com.js.smartvolt.asiste.security.LoginAttemptStore
import com.js.smartvolt.asiste.security.PasswordHasher
import com.js.smartvolt.asiste.session.DeviceBindingStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface ResultadoLogin {
    data class Ok(val usuario: Usuario) : ResultadoLogin
    data object CredencialesInvalidas : ResultadoLogin
    data object CuentaInactiva : ResultadoLogin
    data class DispositivoBloqueado(val mensaje: String) : ResultadoLogin
    data class Bloqueado(val mensaje: String) : ResultadoLogin
}

class AuthRepository(
    private val dao: UsuarioDAO,
    private val contexto: Context
) {
    suspend fun login(correo: String, pass: String): ResultadoLogin {
        val normalizado = correo.trim().lowercase()

        val segundos = LoginAttemptStore.segundosBloqueo(contexto, normalizado)
        if (segundos > 0) {
            return ResultadoLogin.Bloqueado(
                "Demasiados intentos fallidos. Espera $segundos segundo(s)."
            )
        }

        val usuario = dao.getByCorreo(normalizado)
        if (usuario == null) {
            LoginAttemptStore.registrarFallo(contexto, normalizado)
            return ResultadoLogin.CredencialesInvalidas
        }

        // bcrypt es deliberadamente costoso: no debe ejecutarse en el hilo principal.
        val passwordOk = withContext(Dispatchers.Default) {
            PasswordHasher.verify(pass, usuario.passwordHash)
        }
        if (!passwordOk) {
            LoginAttemptStore.registrarFallo(contexto, normalizado)
            return ResultadoLogin.CredencialesInvalidas
        }

        LoginAttemptStore.limpiar(contexto, normalizado)

        if (!usuario.activo) return ResultadoLogin.CuentaInactiva

        // Device binding: la cuenta solo funciona en el primer equipo donde inició sesión.
        if (DeviceBindingStore.estaVinculadaAOtroEquipo(contexto, usuario.codigo)) {
            return ResultadoLogin.DispositivoBloqueado(
                "Esta cuenta está vinculada a otro dispositivo. Contacta al administrador."
            )
        }

        // Primer login de la cuenta: se amarra al equipo actual.
        if (DeviceBindingStore.dispositivoDe(contexto, usuario.codigo) == null) {
            DeviceBindingStore.vincular(contexto, usuario.codigo)
        }

        // Migración transparente de hashes antiguos (SHA-256/PBKDF2) a bcrypt.
        if (PasswordHasher.necesitaActualizar(usuario.passwordHash)) {
            val nuevoHash = withContext(Dispatchers.Default) { PasswordHasher.hash(pass) }
            val actualizado = usuario.copy(passwordHash = nuevoHash)
            dao.actualizarPassword(usuario.id, actualizado.passwordHash)
            return ResultadoLogin.Ok(actualizado)
        }

        return ResultadoLogin.Ok(usuario)
    }
}
