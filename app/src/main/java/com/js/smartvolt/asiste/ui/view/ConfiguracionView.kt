package com.js.smartvolt.asiste.ui.view

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.js.smartvolt.asiste.model.data.local.BalizaSimulacion
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.security.PasswordHasher
import com.js.smartvolt.asiste.ui.components.CommonButton
import com.js.smartvolt.asiste.ui.theme.Medidas
import com.js.smartvolt.asiste.ui.theme.ModoTema
import com.js.smartvolt.asiste.ui.theme.ThemeManager
import com.js.smartvolt.asiste.ui.theme.estados
import com.js.smartvolt.asiste.session.BiometricSessionManager
import com.js.smartvolt.asiste.session.DeviceBindingStore
import com.js.smartvolt.asiste.session.DeviceIdentity
import com.js.smartvolt.asiste.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ConfiguracionView() {
    val context = LocalContext.current
    val modoTema by ThemeManager.modo.collectAsState()

    // ---- Permiso de ubicación ----
    var permisoGps by remember { mutableStateOf(tienePermisoUbicacion(context)) }

    val lanzadorGps = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        permisoGps = tienePermisoUbicacion(context)
        val precisa = resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (!precisa) {
            Toast.makeText(
                context,
                "Se necesita la ubicación precisa. Actívala desde Permisos en los ajustes de la app.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // ---- Estado biométrico ----
    var estadoBiometria by remember { mutableStateOf(consultarBiometria(context)) }
    var biometriaVerificada by remember { mutableStateOf(false) }
    var accesoRapido by remember { mutableStateOf(BiometricSessionManager.haySesion(context)) }
    var mostrarDialogoDesvincular by remember { mutableStateOf(false) }
    var mostrarDialogoClave by remember { mutableStateOf(false) }
    var mostrarDialogoSeguridad by remember { mutableStateOf(false) }
    var simularBaliza by remember { mutableStateOf(BalizaSimulacion.activa(context)) }
    val biometriaFuerte = remember { BiometricSessionManager.admite(context) }
    val usuarioDao = remember { DatabaseProvider.getUsuarioDao(context) }
    val scope = rememberCoroutineScope()

    val enviarToast: (String) -> Unit = { mensaje ->
        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
    }

    val lanzarBiometria: () -> Unit = {
        val actividad = context.findFragmentActivity()
        if (actividad == null) {
            enviarToast("No se pudo abrir la verificación biométrica.")
        } else {
            val prompt = BiometricPrompt(
                actividad,
                ContextCompat.getMainExecutor(context),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        biometriaVerificada = true
                        enviarToast("Datos biométricos verificados correctamente.")
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        enviarToast("No se pudo verificar: $errString")
                    }
                }
            )
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Verificación biométrica")
                .setSubtitle("Confirma tu identidad para usar los datos biométricos")
                .setNegativeButtonText("Cancelar")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                .build()
            prompt.authenticate(info)
        }
    }

    // Revisa los permisos/estado cuando la pantalla vuelve a primer plano
    // (por ejemplo, al regresar de los ajustes del sistema).
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permisoGps = tienePermisoUbicacion(context)
                estadoBiometria = consultarBiometria(context)
                accesoRapido = BiometricSessionManager.haySesion(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        Text(
            text = "Configuración",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(Medidas.EspacioL))

        SeccionConfig("PERMISOS") {
            FilaPermiso(
                titulo = "GPS / Ubicación",
                estado = if (permisoGps) "Concedido" else "No concedido",
                estadoColor = if (permisoGps) MaterialTheme.estados.cumplida
                else MaterialTheme.colorScheme.onSurfaceVariant,
                accionTexto = if (permisoGps) "Ajustes" else "Permitir",
                onAccion = {
                    if (permisoGps) {
                        abrirAjustesApp(context)
                    } else {
                        lanzadorGps.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Medidas.EspacioS),
                color = MaterialTheme.colorScheme.outline
            )

            FilaPermiso(
                titulo = "Datos biométricos",
                estado = when {
                    biometriaVerificada -> "Verificado"
                    estadoBiometria.disponible -> "Disponible"
                    else -> estadoBiometria.mensaje
                },
                estadoColor = if (biometriaVerificada || estadoBiometria.disponible)
                    MaterialTheme.estados.cumplida
                else MaterialTheme.colorScheme.onSurfaceVariant,
                accionTexto = when {
                    biometriaVerificada -> "Verificar"
                    estadoBiometria.disponible -> "Verificar"
                    estadoBiometria.requiereRegistro -> "Registrar"
                    else -> "Revisar"
                },
                onAccion = {
                    when {
                        estadoBiometria.disponible -> lanzarBiometria()
                        estadoBiometria.requiereRegistro -> abrirAjustesBiometria(context)
                        else -> abrirAjustesBiometria(context)
                    }
                }
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Medidas.EspacioS),
                color = MaterialTheme.colorScheme.outline
            )

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Acceso rápido con huella",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (biometriaFuerte) {
                            "Guarda tu sesión (cifrada) y entra con la huella la próxima vez."
                        } else {
                            "Requiere biometría fuerte (huella/rostro clase 3) compatible con el Keystore."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(Medidas.EspacioM))
                Switch(
                    checked = accesoRapido,
                    enabled = biometriaFuerte,
                    onCheckedChange = { activar ->
                        if (activar) {
                            val usuario = SessionManager.usuario
                            val actividad = context.findFragmentActivity()
                            if (usuario == null || actividad == null) {
                                Toast.makeText(
                                    context,
                                    "Inicia sesión para activar el acceso rápido.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                BiometricSessionManager.activar(actividad, usuario.codigo) { ok, mensaje ->
                                    accesoRapido = ok
                                    if (ok) {
                                        BiometricSessionManager.permitirOfrecerActivacion(context)
                                    } else if (!mensaje.isNullOrBlank() && mensaje != "cancelado") {
                                        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                                    }
                                }
                            }
                        } else {
                            BiometricSessionManager.limpiar(context)
                            accesoRapido = false
                        }
                    }
                )
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        SeccionConfig("SEGURIDAD") {
            Text(
                text = "Contraseña de la cuenta",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Cambia tu contraseña periódicamente. Se cerrará el acceso rápido con huella.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Medidas.EspacioM))
            OutlinedButton(
                onClick = { mostrarDialogoClave = true },
                enabled = SessionManager.usuario != null
            ) {
                Text("CAMBIAR CONTRASEÑA")
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = Medidas.EspacioM),
                color = MaterialTheme.colorScheme.outline
            )

            val preguntaActual = SessionManager.usuario?.preguntaSeguridad.orEmpty()
            Text(
                text = "Pregunta de seguridad",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (preguntaActual.isBlank()) {
                    "Sin configurar. La necesitas para recuperar tu contraseña si la olvidas."
                } else {
                    "Configurada: $preguntaActual"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Medidas.EspacioM))
            OutlinedButton(
                onClick = { mostrarDialogoSeguridad = true },
                enabled = SessionManager.usuario != null
            ) {
                Text(if (preguntaActual.isBlank()) "CONFIGURAR PREGUNTA" else "CAMBIAR PREGUNTA")
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        SeccionConfig("DISPOSITIVO") {
            val codigoActual = SessionManager.usuario?.codigo
            val deviceId = DeviceIdentity.id(context)
            val vinculo = codigoActual?.let { DeviceBindingStore.dispositivoDe(context, it) }
            val vinculadoAqui = vinculo != null && vinculo == deviceId

            Text(
                text = "IDENTIFICADOR DEL EQUIPO",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Medidas.EspacioXS))
            Text(
                text = deviceId,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (codigoActual != null) {
                Spacer(Modifier.height(Medidas.EspacioM))
                Text(
                    text = when {
                        vinculadoAqui -> "Vinculado a esta cuenta"
                        vinculo == null -> "Cuenta sin vincular"
                        else -> "Vinculado a otro equipo"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (vinculadoAqui) MaterialTheme.estados.cumplida
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (vinculo != null) {
                    Spacer(Modifier.height(Medidas.EspacioS))
                    TextButton(onClick = { mostrarDialogoDesvincular = true }) {
                        Text("Desvincular equipo")
                    }
                }
            }
        }

        if (BalizaSimulacion.esDebug(context)) {
            Spacer(Modifier.height(Medidas.EspacioL))
            SeccionConfig("DESARROLLO") {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "Simular baliza BLE",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Permite marcar sin una baliza física. Desactívalo para " +
                                    "probar la detección real o simulada desde otro teléfono.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(Medidas.EspacioM))
                    Switch(
                        checked = simularBaliza,
                        onCheckedChange = {
                            simularBaliza = it
                            BalizaSimulacion.configurar(context, it)
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        SeccionConfig("APARIENCIA") {
            Text(
                text = "Tema de la app",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(Medidas.EspacioXS))
            Text(
                text = "Elige cómo se ve la aplicación.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(Medidas.EspacioM))

            Row(horizontalArrangement = Arrangement.spacedBy(Medidas.EspacioS)) {
                ModoTema.values().forEach { modo ->
                    FilterChip(
                        selected = modoTema == modo,
                        onClick = { ThemeManager.set(modo) },
                        label = { Text(modo.etiqueta) }
                    )
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))
    }

    if (mostrarDialogoDesvincular) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoDesvincular = false },
            title = { Text("Desvincular dispositivo") },
            text = {
                Text(
                    "La cuenta quedará libre para iniciar sesión en otro equipo. " +
                            "Hazlo solo si eres administrador o cambiaste de teléfono."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        SessionManager.usuario?.let { usuario ->
                            DeviceBindingStore.desvincular(context, usuario.codigo)
                        }
                        mostrarDialogoDesvincular = false
                        Toast.makeText(
                            context,
                            "Dispositivo desvinculado. Vuelve a iniciar sesión para vincularlo.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Text("Desvincular")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoDesvincular = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoClave) {
        var actual by remember { mutableStateOf("") }
        var nueva by remember { mutableStateOf("") }
        var confirmar by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        var guardando by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!guardando) mostrarDialogoClave = false },
            title = { Text("Cambiar contraseña") },
            text = {
                Column {
                    Text(
                        "La nueva contraseña debe tener al menos 8 caracteres.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Medidas.EspacioM))
                    OutlinedTextField(
                        value = actual,
                        onValueChange = { actual = it; error = null },
                        label = { Text("Contraseña actual") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = !guardando
                    )
                    Spacer(Modifier.height(Medidas.EspacioS))
                    OutlinedTextField(
                        value = nueva,
                        onValueChange = { nueva = it; error = null },
                        label = { Text("Nueva contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = !guardando
                    )
                    Spacer(Modifier.height(Medidas.EspacioS))
                    OutlinedTextField(
                        value = confirmar,
                        onValueChange = { confirmar = it; error = null },
                        label = { Text("Confirmar nueva contraseña") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = !guardando
                    )
                    error?.let {
                        Spacer(Modifier.height(Medidas.EspacioS))
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = {
                        val usuario = SessionManager.usuario
                        if (usuario == null) {
                            error = "La sesión no es válida. Vuelve a iniciar sesión."
                        } else if (actual.isBlank()) {
                            error = "Ingresa tu contraseña actual."
                        } else if (nueva.length < 8) {
                            error = "La nueva contraseña debe tener al menos 8 caracteres."
                        } else if (nueva != confirmar) {
                            error = "Las contraseñas nuevas no coinciden."
                        } else {
                            scope.launch {
                                guardando = true
                                val cuenta = usuarioDao.getByCodigo(usuario.codigo)
                                if (cuenta == null) {
                                    error = "No se encontró tu cuenta."
                                    guardando = false
                                    return@launch
                                }
                                val actualOk = withContext(Dispatchers.Default) {
                                    PasswordHasher.verify(actual, cuenta.passwordHash)
                                }
                                if (!actualOk) {
                                    error = "La contraseña actual no es correcta."
                                    guardando = false
                                    return@launch
                                }
                                val repetida = withContext(Dispatchers.Default) {
                                    PasswordHasher.verify(nueva, cuenta.passwordHash)
                                }
                                if (repetida) {
                                    error = "La nueva contraseña debe ser diferente de la actual."
                                    guardando = false
                                    return@launch
                                }
                                val hash = withContext(Dispatchers.Default) {
                                    PasswordHasher.hash(nueva)
                                }
                                usuarioDao.actualizarPassword(cuenta.id, hash)
                                BiometricSessionManager.limpiar(context)
                                accesoRapido = false
                                guardando = false
                                mostrarDialogoClave = false
                                Toast.makeText(
                                    context,
                                    "Contraseña actualizada. Vuelve a activar el acceso con huella si lo usas.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                ) {
                    Text(if (guardando) "GUARDANDO..." else "GUARDAR")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoClave = false },
                    enabled = !guardando
                ) {
                    Text("CANCELAR")
                }
            }
        )
    }

    if (mostrarDialogoSeguridad) {
        var pregunta by remember {
            mutableStateOf(SessionManager.usuario?.preguntaSeguridad.orEmpty())
        }
        var respuesta by remember { mutableStateOf("") }
        var actual by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        var guardando by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!guardando) mostrarDialogoSeguridad = false },
            title = {
                Text(
                    if (SessionManager.usuario?.preguntaSeguridad.isNullOrBlank()) {
                        "Configurar pregunta de seguridad"
                    } else {
                        "Cambiar pregunta de seguridad"
                    }
                )
            },
            text = {
                Column {
                    Text(
                        "Se usará para recuperar tu contraseña sin depender del administrador. " +
                                "La respuesta no distingue mayúsculas ni espacios al inicio o al final.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Medidas.EspacioM))
                    OutlinedTextField(
                        value = pregunta,
                        onValueChange = { pregunta = it; error = null },
                        label = { Text("Pregunta") },
                        singleLine = true,
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Medidas.EspacioS))
                    OutlinedTextField(
                        value = respuesta,
                        onValueChange = { respuesta = it; error = null },
                        label = { Text("Respuesta") },
                        singleLine = true,
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Medidas.EspacioS))
                    OutlinedTextField(
                        value = actual,
                        onValueChange = { actual = it; error = null },
                        label = { Text("Contraseña actual") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        enabled = !guardando,
                        modifier = Modifier.fillMaxWidth()
                    )
                    error?.let {
                        Spacer(Modifier.height(Medidas.EspacioS))
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !guardando,
                    onClick = {
                        val usuario = SessionManager.usuario
                        if (usuario == null) {
                            error = "La sesión no es válida. Vuelve a iniciar sesión."
                        } else if (pregunta.trim().length < 8) {
                            error = "La pregunta debe tener al menos 8 caracteres."
                        } else if (respuesta.trim().length < 3) {
                            error = "La respuesta debe tener al menos 3 caracteres."
                        } else if (actual.isBlank()) {
                            error = "Ingresa tu contraseña actual."
                        } else {
                            scope.launch {
                                guardando = true
                                val cuenta = usuarioDao.getByCodigo(usuario.codigo)
                                if (cuenta == null) {
                                    error = "No se encontró tu cuenta."
                                    guardando = false
                                    return@launch
                                }
                                val actualOk = withContext(Dispatchers.Default) {
                                    PasswordHasher.verify(actual, cuenta.passwordHash)
                                }
                                if (!actualOk) {
                                    error = "La contraseña actual no es correcta."
                                    guardando = false
                                    return@launch
                                }
                                val respuestaHash = withContext(Dispatchers.Default) {
                                    PasswordHasher.hash(respuesta.trim().lowercase())
                                }
                                usuarioDao.actualizarRecuperacion(
                                    cuenta.id,
                                    pregunta.trim(),
                                    respuestaHash
                                )
                                SessionManager.set(
                                    cuenta.copy(
                                        preguntaSeguridad = pregunta.trim(),
                                        respuestaSeguridadHash = respuestaHash
                                    )
                                )
                                guardando = false
                                mostrarDialogoSeguridad = false
                                Toast.makeText(
                                    context,
                                    "Pregunta de seguridad actualizada.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                ) {
                    Text(if (guardando) "GUARDANDO..." else "GUARDAR")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarDialogoSeguridad = false },
                    enabled = !guardando
                ) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

// ---------------------------------------------------------------
// Estado del permiso de ubicación
// ---------------------------------------------------------------
private fun tienePermisoUbicacion(context: Context): Boolean {
    // UbicacionProvider trabaja con ubicación precisa (FINE), no solo aproximada.
    return ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
}

// ---------------------------------------------------------------
// Estado biométrico
// ---------------------------------------------------------------
private data class EstadoBiometria(
    val mensaje: String,
    val disponible: Boolean,
    val requiereRegistro: Boolean
)

private fun consultarBiometria(context: Context): EstadoBiometria {
    val estado = BiometricManager.from(context)
        .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)

    return when (estado) {
        BiometricManager.BIOMETRIC_SUCCESS ->
            EstadoBiometria("Disponible", disponible = true, requiereRegistro = false)

        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
            EstadoBiometria("Sin huellas registradas", disponible = false, requiereRegistro = true)

        BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
            EstadoBiometria("No disponible en este dispositivo", false, false)

        BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
            EstadoBiometria("Temporalmente no disponible", false, false)

        else -> EstadoBiometria("No disponible", false, false)
    }
}

// ---------------------------------------------------------------
// Utilidades de contexto / intents
// ---------------------------------------------------------------
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun Context.findFragmentActivity(): FragmentActivity? =
    findActivity() as? FragmentActivity

private fun abrirAjustesApp(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun abrirAjustesBiometria(context: Context) {
    val accion = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Settings.ACTION_BIOMETRIC_ENROLL
    } else {
        Settings.ACTION_SECURITY_SETTINGS
    }
    val intent = Intent(accion).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        context.startActivity(
            Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

// ---------------------------------------------------------------
// Componentes
// ---------------------------------------------------------------
@Composable
private fun SeccionConfig(titulo: String, content: @Composable ColumnScope.() -> Unit) {
    Text(
        text = titulo,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(Medidas.EspacioS))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(Medidas.BordeCard, MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(Medidas.PaddingCard), content = content)
    }
}

@Composable
private fun FilaPermiso(
    titulo: String,
    estado: String,
    estadoColor: Color,
    accionTexto: String,
    onAccion: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = estado,
                style = MaterialTheme.typography.labelSmall,
                color = estadoColor
            )
        }
        Spacer(Modifier.width(Medidas.EspacioM))
        CommonButton(
            text = accionTexto,
            onClick = onAccion,
            modifier = Modifier.width(120.dp)
        )
    }
}
