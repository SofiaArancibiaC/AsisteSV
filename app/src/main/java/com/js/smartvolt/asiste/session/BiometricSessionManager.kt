package com.js.smartvolt.asiste.session

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Guarda una sesión local cifrada con Android Keystore.
 *
 * La clave AES vive en el Keystore y está marcada con [KeyGenParameterSpec.Builder.setUserAuthenticationRequired]:
 * el sistema solo la libera después de una autenticación biométrica fuerte (huella/rostro clase 3).
 * Además [KeyGenParameterSpec.Builder.setInvalidatedByBiometricEnrollment] invalida la llave si se
 * registran nuevas huellas, lo que evita que alguien agregue su dedo y reutilice la sesión.
 *
 * Esto convierte la biometría en un desbloqueo de una sesión ya autenticada con contraseña,
 * NUNCA en un reemplazo del login.
 */
object BiometricSessionManager {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "asiste_sesion_biometrica"
    private const val PREFS = "asiste_sesion_biometrica"
    private const val KEY_CIFRADO = "cifrado"
    private const val KEY_IV = "iv"
    private const val PREF_NO_OFRECER = "no_ofrecer_activacion"

    private const val SEPARADOR = "|"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** ¿El equipo tiene biometría fuerte disponible y enrolada? (requisito del Keystore) */
    fun admite(context: Context): Boolean {
        val resultado = BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        return resultado == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun haySesion(context: Context): Boolean {
        val p = prefs(context)
        return p.getString(KEY_CIFRADO, null) != null && p.getString(KEY_IV, null) != null
    }

    fun limpiar(context: Context) {
        prefs(context).edit().remove(KEY_CIFRADO).remove(KEY_IV).apply()
        borrarClave()
    }

    // ---- Control de la oferta automática de activación ----
    fun debeOfrecerActivacion(context: Context): Boolean =
        !prefs(context).getBoolean(PREF_NO_OFRECER, false)

    fun noOfrecerActivacion(context: Context) {
        prefs(context).edit().putBoolean(PREF_NO_OFRECER, true).apply()
    }

    fun permitirOfrecerActivacion(context: Context) {
        prefs(context).edit().putBoolean(PREF_NO_OFRECER, false).apply()
    }

    /**
     * Cifra y guarda la sesión del usuario. Requiere autenticación biométrica porque la
     * clave del Keystore exige autenticación para usarse.
     */
    fun activar(
        activity: FragmentActivity,
        codigoUsuario: String,
        onResultado: (exito: Boolean, mensaje: String?) -> Unit
    ) {
        if (!admite(activity)) {
            onResultado(false, "La biometría fuerte no está disponible en este equipo.")
            return
        }

        val cipher = try {
            Cipher.getInstance(TRANSFORMACION).apply {
                init(Cipher.ENCRYPT_MODE, obtenerOCrearClave())
            }
        } catch (e: KeyPermanentlyInvalidatedException) {
            // Se enrolaron nuevas huellas desde que se creó la clave: se descarta y se rehace.
            borrarClave()
            try {
                Cipher.getInstance(TRANSFORMACION).apply {
                    init(Cipher.ENCRYPT_MODE, obtenerOCrearClave())
                }
            } catch (e2: Exception) {
                onResultado(false, "No se pudo preparar la clave de seguridad: ${e2.message}")
                return
            }
        } catch (e: Exception) {
            onResultado(false, "No se pudo preparar la clave de seguridad: ${e.message}")
            return
        }

        val contenido = codigoUsuario + SEPARADOR + DeviceIdentity.id(activity)

        mostrarPrompt(
            activity = activity,
            cipher = cipher,
            titulo = "Activar acceso rápido",
            subtitulo = "Confirma tu huella para guardar la sesión en este equipo",
            textoNegativo = "Cancelar",
            onExito = { cifrado ->
                val datos = cifrado.cipher.doFinal(contenido.toByteArray(Charsets.UTF_8))
                prefs(activity).edit()
                    .putString(KEY_CIFRADO, Base64.encodeToString(datos, Base64.NO_WRAP))
                    .putString(KEY_IV, Base64.encodeToString(cifrado.cipher.iv, Base64.NO_WRAP))
                    .putBoolean(PREF_NO_OFRECER, false)
                    .apply()
                onResultado(true, null)
            },
            onError = { mensaje -> onResultado(false, mensaje) }
        )
    }

    /**
     * Descifra la sesión guardada tras autenticar con huella. Devuelve el código del usuario.
     */
    fun desbloquear(
        activity: FragmentActivity,
        onExito: (codigoUsuario: String) -> Unit,
        onError: (mensaje: String) -> Unit
    ) {
        val p = prefs(activity)
        val cifradoB64 = p.getString(KEY_CIFRADO, null)
        val ivB64 = p.getString(KEY_IV, null)
        if (cifradoB64 == null || ivB64 == null) {
            onError("No hay una sesión guardada para desbloquear.")
            return
        }

        val cipher = try {
            val iv = Base64.decode(ivB64, Base64.NO_WRAP)
            Cipher.getInstance(TRANSFORMACION).apply {
                init(
                    Cipher.DECRYPT_MODE,
                    obtenerOCrearClave(),
                    GCMParameterSpec(128, iv)
                )
            }
        } catch (e: Exception) {
            // Llave invalidada (p. ej. se enrolaron nuevas huellas) o datos corruptos.
            limpiar(activity)
            onError("La sesión ya no es válida. Inicia sesión con tu contraseña.")
            return
        }

        mostrarPrompt(
            activity = activity,
            cipher = cipher,
            titulo = "Desbloquear AsisteSV",
            subtitulo = "Usa tu huella para entrar",
            textoNegativo = "Usar contraseña",
            onExito = { resultado ->
                try {
                    val plano = String(
                        resultado.cipher.doFinal(Base64.decode(cifradoB64, Base64.NO_WRAP)),
                        Charsets.UTF_8
                    )
                    val partes = plano.split(SEPARADOR)
                    when {
                        partes.size != 2 -> {
                            limpiar(activity)
                            onError("La sesión guardada está dañada. Inicia sesión con tu contraseña.")
                        }

                        partes[1] != DeviceIdentity.id(activity) -> {
                            limpiar(activity)
                            onError("Esta sesión pertenece a otro dispositivo. Inicia sesión con tu contraseña.")
                        }

                        else -> onExito(partes[0])
                    }
                } catch (e: Exception) {
                    limpiar(activity)
                    onError("No se pudo desbloquear la sesión. Inicia sesión con tu contraseña.")
                }
            },
            onError = onError
        )
    }

    // -----------------------------------------------------------
    // Internos
    // -----------------------------------------------------------
    private data class ResultadoCifrado(val cipher: Cipher)

    private fun mostrarPrompt(
        activity: FragmentActivity,
        cipher: Cipher,
        titulo: String,
        subtitulo: String,
        textoNegativo: String,
        onExito: (ResultadoCifrado) -> Unit,
        onError: (String) -> Unit
    ) {
        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    val usado = result.cryptoObject?.cipher
                    if (usado == null) {
                        onError("El sistema no entregó el cifrado biométrico.")
                    } else {
                        onExito(ResultadoCifrado(usado))
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    when (errorCode) {
                        BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                        BiometricPrompt.ERROR_USER_CANCELED,
                        BiometricPrompt.ERROR_CANCELED -> onError("cancelado")
                        else -> onError(errString.toString())
                    }
                }
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(titulo)
            .setSubtitle(subtitulo)
            .setNegativeButtonText(textoNegativo)
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .build()

        prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
    }

    private fun obtenerOCrearClave(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generador.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build()
        )
        return generador.generateKey()
    }

    private fun borrarClave() {
        runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(ALIAS)) keyStore.deleteEntry(ALIAS)
        }
    }

    private const val TRANSFORMACION = "AES/GCM/NoPadding"
}
