package com.js.smartvolt.asiste.security

import at.favre.lib.crypto.bcrypt.BCrypt
import at.favre.lib.crypto.bcrypt.LongPasswordStrategies
import com.js.smartvolt.asiste.model.data.local.sha256
import java.security.MessageDigest
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hash de contraseñas con bcrypt (coste 12) y salt aleatorio incluido en el propio hash.
 *
 * Las contraseñas antiguas se guardaron con PBKDF2 o SHA-256 sin salt. [verify] las sigue
 * aceptando para que las cuentas existentes puedan iniciar sesión, y [necesitaActualizar]
 * permite reemplazar el hash por bcrypt en ese momento.
 */
object PasswordHasher {
    private const val COSTO_BCRYPT = 12
    private const val COSTO_MINIMO_ACTUAL = 12
    private const val PREFIJO_PBKDF2 = "pbkdf2_sha256"
    private const val SEPARADOR = ":"

    private val version = BCrypt.Version.VERSION_2A
    private val hasher = BCrypt.with(version, LongPasswordStrategies.hashSha512(version))
    private val verifier = BCrypt.verifyer(version, LongPasswordStrategies.hashSha512(version))
    private val formatoBcrypt = Regex("""^\$2[aby]\$(\d{2})\$""")

    fun hash(password: String): String =
        hasher.hashToString(COSTO_BCRYPT, password.toCharArray())

    fun verify(password: String, almacenado: String): Boolean {
        if (almacenado.startsWith("\$2")) {
            return try {
                verifier.verify(password.toCharArray(), almacenado).verified
            } catch (_: IllegalArgumentException) {
                false
            }
        }

        if (almacenado.startsWith("$PREFIJO_PBKDF2$SEPARADOR")) {
            return verificarPbkdf2(password, almacenado)
        }

        // Compatibilidad con hashes SHA-256 sin salt de versiones anteriores.
        val legado = sha256(password).lowercase()
        return MessageDigest.isEqual(
            legado.toByteArray(Charsets.UTF_8),
            almacenado.lowercase().toByteArray(Charsets.UTF_8)
        )
    }

    fun necesitaActualizar(almacenado: String): Boolean {
        val coincidencia = formatoBcrypt.find(almacenado) ?: return true
        val costo = coincidencia.groupValues[1].toIntOrNull() ?: return true
        return costo < COSTO_MINIMO_ACTUAL
    }

    private fun verificarPbkdf2(password: String, almacenado: String): Boolean {
        val partes = almacenado.split(SEPARADOR)
        if (partes.size != 4) return false
        val iteraciones = partes[1].toIntOrNull() ?: return false
        if (iteraciones !in 10_000..1_000_000) return false
        return try {
            val salt = Base64.getDecoder().decode(partes[2])
            val esperado = Base64.getDecoder().decode(partes[3])
            val calculado = derivarPbkdf2(password, salt, iteraciones)
            MessageDigest.isEqual(esperado, calculado)
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun derivarPbkdf2(
        password: String,
        salt: ByteArray,
        iteraciones: Int
    ): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iteraciones, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }
}
