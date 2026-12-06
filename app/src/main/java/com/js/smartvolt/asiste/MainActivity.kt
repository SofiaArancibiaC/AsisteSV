package com.js.smartvolt.asiste

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.js.smartvolt.asiste.data.remote.ApiResult
import com.js.smartvolt.asiste.data.remote.repository.SyncRepository
import com.js.smartvolt.asiste.data.repository.AuthRepository
import com.js.smartvolt.asiste.model.admin.Rol
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.session.BiometricSessionManager
import com.js.smartvolt.asiste.session.LoginPreferences
import com.js.smartvolt.asiste.session.SessionManager
import com.js.smartvolt.asiste.ui.theme.AsisteSVTheme
import com.js.smartvolt.asiste.ui.theme.ModoTema
import com.js.smartvolt.asiste.ui.theme.ThemeManager
import com.js.smartvolt.asiste.ui.view.LoginView
import com.js.smartvolt.asiste.ui.view.MainView
import com.js.smartvolt.asiste.ui.view.OlvideContrasenaView
import com.js.smartvolt.asiste.ui.view.capataz.CapatazMainView
import com.js.smartvolt.asiste.ui.view.admin.AdminMainView
import com.js.smartvolt.asiste.viewmodel.LoginEstado
import com.js.smartvolt.asiste.viewmodel.LoginViewModel
import com.js.smartvolt.asiste.viewmodel.LoginViewModelFactory
import com.js.smartvolt.asiste.viewmodel.OlvideClaveViewModel
import com.js.smartvolt.asiste.viewmodel.OlvideClaveViewModelFactory
import kotlinx.coroutines.launch


class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val modoTema by ThemeManager.modo.collectAsState()
            val oscuro = when (modoTema) {
                ModoTema.SISTEMA -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }
            AsisteSVTheme(darkTheme = oscuro) {
                // ---- Navegación: "login" | "olvide" | "inicio" | "admin" ----
                var pantalla by remember { mutableStateOf("login") }
                var codigoOperario by remember { mutableStateOf<String?>(null) }
                var correoPendiente by remember { mutableStateOf("") }
                var recordarPendiente by remember { mutableStateOf(false) }

                // Restaurar sesión tras rotación de pantalla si el usuario sigue en memoria.
                LaunchedEffect(Unit) {
                    if (SessionManager.usuario != null && pantalla == "login") {
                        codigoOperario = SessionManager.codigo.orEmpty()
                        pantalla = when (SessionManager.rol) {
                            Rol.ADMIN -> "admin"
                            Rol.CAPATAZ -> "capataz"
                            else -> "inicio"
                        }
                    }
                }

                val context = LocalContext.current
                val actividad = this@MainActivity
                val usuarioDao = remember { DatabaseProvider.getUsuarioDao(context) }
                val vm: LoginViewModel = viewModel(
                    factory = LoginViewModelFactory(AuthRepository(usuarioDao, context))
                )
                val estado by vm.estado.collectAsState()
                val vmOlvide: OlvideClaveViewModel = viewModel(
                    factory = OlvideClaveViewModelFactory(usuarioDao)
                )
                val estadoOlvide by vmOlvide.estado.collectAsState()

                // Si el login con contraseña fue exitoso -> entrar y ofrecer acceso rápido.
                LaunchedEffect(estado) {
                    val exito = estado as? LoginEstado.Exito ?: return@LaunchedEffect
                    val codigo = exito.codigo

                    if (recordarPendiente) {
                        LoginPreferences.guardar(context, correoPendiente)
                    } else {
                        LoginPreferences.limpiar(context)
                    }

                    codigoOperario = codigo
                    pantalla = when (SessionManager.rol) {
                        Rol.ADMIN -> "admin"
                        Rol.CAPATAZ -> "capataz"
                        else -> "inicio"
                    }

                    // Sincronizar con el backend sin bloquear la navegación.
                    // Se usa el scope de la Application para que la rotación o la
                    // recreación de la Activity no cancele la sincronización.
                    val appScope = (application as AsisteApp).applicationScope
                    appScope.launch {
                        val sync = SyncRepository(
                            usuarioDao = DatabaseProvider.getUsuarioDao(context),
                            faenaDao = DatabaseProvider.getFaenaDao(context),
                            asistenciaDao = DatabaseProvider.getAsistenciaDao(context),
                            alertaDao = DatabaseProvider.getAlertaDao(context),
                            turnoDao = DatabaseProvider.getTurnoDao(context),
                            horaExtraDao = DatabaseProvider.getHoraExtraDao(context)
                        )
                        when (val r = sync.sincronizar()) {
                            is ApiResult.Ok -> Toast.makeText(
                                context,
                                "Datos sincronizados",
                                Toast.LENGTH_SHORT
                            ).show()

                            is ApiResult.Error -> Toast.makeText(
                                context,
                                "No se pudo sincronizar: ${r.mensaje}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }

                    if (
                        codigo != null &&
                        BiometricSessionManager.admite(actividad) &&
                        !BiometricSessionManager.haySesion(context) &&
                        BiometricSessionManager.debeOfrecerActivacion(context)
                    ) {
                        BiometricSessionManager.activar(actividad, codigo) { ok, _ ->
                            if (!ok) BiometricSessionManager.noOfrecerActivacion(context)
                        }
                    }
                }

                // Desbloqueo de una sesión ya guardada con huella.
                val desbloquearConHuella: () -> Unit = {
                    BiometricSessionManager.desbloquear(
                        activity = actividad,
                        onExito = { codigo ->
                            lifecycleScope.launch {
                                val usuario = usuarioDao.getByCodigo(codigo)
                                if (usuario == null) {
                                    BiometricSessionManager.limpiar(context)
                                    Toast.makeText(
                                        context,
                                        "No se encontró la cuenta. Inicia sesión con tu contraseña.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    SessionManager.set(usuario)
                                    codigoOperario = usuario.codigo
                                    pantalla = when (usuario.rol) {
                                        Rol.ADMIN -> "admin"
                                        Rol.CAPATAZ -> "capataz"
                                        else -> "inicio"
                                    }
                                }
                            }
                        },
                        onError = { mensaje ->
                            if (mensaje != "cancelado") {
                                Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                            }
                        }
                    )
                }

                val cerrarSesion: () -> Unit = {
                    SessionManager.clear()
                    BiometricSessionManager.limpiar(context)
                    vm.limpiarEstado()
                    codigoOperario = null
                    pantalla = "login"
                }

                // Botón atrás: solo devuelve al login desde "olvidé mi contraseña".
                // En inicio/admin cada pantalla gestiona su propia navegación interna.
                BackHandler(enabled = pantalla == "olvide") {
                    vm.limpiarEstado()
                    vmOlvide.reset()
                    pantalla = "login"
                }

                when (pantalla) {
                    "login" -> Surface(modifier = Modifier.fillMaxSize()) {
                        val puedeDesbloquear =
                            BiometricSessionManager.haySesion(context) &&
                                    BiometricSessionManager.admite(context)

                        LoginView(
                            onLogin = { correo, pass, recordar ->
                                correoPendiente = correo.trim().lowercase()
                                recordarPendiente = recordar
                                vm.login(correo, pass)
                            },
                            onOlvideClave = {
                                vmOlvide.reset()
                                pantalla = "olvide"
                            },
                            cargando = estado is LoginEstado.Cargando,
                            error = (estado as? LoginEstado.Error)?.mensaje,
                            onBiometria = if (puedeDesbloquear) desbloquearConHuella else null
                        )
                    }

                    "olvide" -> OlvideContrasenaView(
                        estado = estadoOlvide,
                        onBuscar = vmOlvide::buscarCuenta,
                        onRestablecer = { respuesta, nueva, confirmar ->
                            vmOlvide.restablecer(respuesta, nueva, confirmar)
                        },
                        onVolver = {
                            vm.limpiarEstado()
                            vmOlvide.reset()
                            pantalla = "login"
                        }
                    )

                    "inicio" -> MainView(
                        codigoOperario = codigoOperario ?: SessionManager.codigo.orEmpty(),
                        onCerrarSesion = cerrarSesion
                    )

                    "admin" -> AdminMainView(onCerrarSesion = cerrarSesion)

                    "capataz" -> CapatazMainView(onCerrarSesion = cerrarSesion)
                }
            }
        }
    }
}