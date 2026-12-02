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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.data.local.EstadoBaliza
import com.js.smartvolt.asiste.ui.components.OsmMapView
import com.js.smartvolt.asiste.viewmodel.AsistenciaViewModel
import java.time.LocalDate
import java.time.LocalTime

private val PERMISOS_UBICACION = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

private fun permisosNecesarios(): Array<String> = buildList {
    addAll(PERMISOS_UBICACION)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        add(Manifest.permission.BLUETOOTH_SCAN)
        add(Manifest.permission.BLUETOOTH_CONNECT)
    }
}.toTypedArray()

private fun tienePermisoPreciso(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

private fun tienePermisoBaliza(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
    val scan = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.BLUETOOTH_SCAN
    ) == PackageManager.PERMISSION_GRANTED
    val connect = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.BLUETOOTH_CONNECT
    ) == PackageManager.PERMISSION_GRANTED
    return scan && connect
}

private fun textoEstadoBaliza(estado: EstadoBaliza, rssi: Int?): String = when (estado) {
    EstadoBaliza.DETECTADA -> "✓ ${rssi ?: "--"} dBm"
    EstadoBaliza.SIMULADA -> "✓ SIMULADA"
    EstadoBaliza.FUERA_DE_RANGO -> "✕ FUERA DE RANGO"
    EstadoBaliza.NO_DETECTADA -> "✕ NO DETECTADA"
    EstadoBaliza.SIN_PERMISO -> "✕ SIN PERMISO"
    EstadoBaliza.BLUETOOTH_APAGADO -> "✕ BLUETOOTH APAGADO"
    EstadoBaliza.NO_SOPORTADO -> "✕ NO SOPORTADO"
    EstadoBaliza.CONFIGURACION_INVALIDA -> "✕ UUID INVÁLIDO"
    EstadoBaliza.NO_CONFIGURADA -> "SIN CONFIGURAR"
    EstadoBaliza.ERROR -> "✕ ERROR"
}

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun InicioRoute(
    viewModel: AsistenciaViewModel,
    faena: Faena,
    codigoOperario: String,
    fecha: LocalDate,
    inicioTurno: LocalTime?,
    finTurno: LocalTime?,
    frente: String,
    sinConexion: Boolean,
    onResultado: (ResultadoMarca) -> Unit,
    onVerCalendario: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val presencia by viewModel.presencia.collectAsState()
    val asistenciaHoy by viewModel.asistenciaHoy.collectAsState()

    var permisoConcedido by remember { mutableStateOf(tienePermisoPreciso(context)) }
    var permisoBalizaConcedido by remember { mutableStateOf(tienePermisoBaliza(context)) }
    var yaPregunto by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuesta ->
        permisoConcedido = respuesta[Manifest.permission.ACCESS_FINE_LOCATION] == true
        permisoBalizaConcedido = tienePermisoBaliza(context)
        if (permisoConcedido) viewModel.actualizarPresencia(faena)
    }

    val pedirPermiso: () -> Unit = {
        val activity = context.findActivity()
        val rationale = activity != null && (
                ActivityCompat.shouldShowRequestPermissionRationale(
                    activity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) ||
                        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                                (ActivityCompat.shouldShowRequestPermissionRationale(
                                    activity,
                                    Manifest.permission.BLUETOOTH_SCAN
                                ) ||
                                        ActivityCompat.shouldShowRequestPermissionRationale(
                                            activity,
                                            Manifest.permission.BLUETOOTH_CONNECT
                                        )))
                )
        if (yaPregunto && !rationale) {
            // Denegado para siempre: mandar a Ajustes de la app
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
            )
        } else {
            yaPregunto = true
            launcher.launch(permisosNecesarios())
        }
    }

    // Al entrar: lee el GPS/BLE o pide los permisos
    LaunchedEffect(faena.id) {
        permisoBalizaConcedido = tienePermisoBaliza(context)
        if (tienePermisoPreciso(context)) {
            permisoConcedido = true
            viewModel.actualizarPresencia(faena)
        } else {
            permisoConcedido = false
        }
    }

    // Al volver de Ajustes, re-verifica
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val ok = tienePermisoPreciso(context)
                val okBaliza = tienePermisoBaliza(context)
                val permisoNuevo = ok && !permisoConcedido
                val balizaNueva = okBaliza && !permisoBalizaConcedido
                permisoConcedido = ok
                permisoBalizaConcedido = okBaliza
                if (ok && (permisoNuevo || balizaNueva)) {
                    viewModel.actualizarPresencia(faena)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Entrega cada resultado una sola vez
    LaunchedEffect(Unit) {
        viewModel.resultado.collect { r ->
            if (r != null) {
                onResultado(r)
                viewModel.limpiarResultado()
            }
        }
    }

    val entradaHecha = asistenciaHoy?.estado == EstadoAsistencia.CUMPLIDA ||
            asistenciaHoy?.estado == EstadoAsistencia.ATRASADA
    val salidaHecha = asistenciaHoy?.registroSalida != null

    val formatoHora = java.time.format.DateTimeFormatter.ofPattern("HH:mm")

    InicioView(
        codigoOperario = codigoOperario,
        nombreFaena = faena.nombre,
        fecha = fecha,
        inicioTurno = inicioTurno,
        finTurno = finTurno,
        turnoAsignado = inicioTurno != null,
        frente = frente,
        validacion = ValidacionPresencia(
            gpsDentroFaena = presencia.dentroFaena,
            balizaDetectada = presencia.balizaDetectada,
            rssiDbm = presencia.balizaRssi,
            balizaEstadoTexto = textoEstadoBaliza(
                presencia.balizaEstado,
                presencia.balizaRssi
            )
        ),
        sinConexion = sinConexion,
        entradaHecha = entradaHecha,
        salidaHecha = salidaHecha,
        horaEntrada = asistenciaHoy?.registro?.format(formatoHora),
        horaSalida = asistenciaHoy?.registroSalida?.format(formatoHora),
        aviso = presencia.aviso,
        cargando = presencia.cargando,
        onMarcarEntrada = {
            when {
                !permisoConcedido -> pedirPermiso()
                faena.requiereBaliza && !permisoBalizaConcedido -> pedirPermiso()
                inicioTurno == null || entradaHecha || salidaHecha -> Unit
                else -> viewModel.marcarEntrada(
                    faena, fecha, inicioTurno, finTurno, sinConexion, codigoOperario
                )
            }
        },
        onMarcarSalida = {
            when {
                !permisoConcedido -> pedirPermiso()
                faena.requiereBaliza && !permisoBalizaConcedido -> pedirPermiso()
                !entradaHecha || salidaHecha -> Unit
                else -> viewModel.marcarSalida(faena, fecha, sinConexion)
            }
        },
        onVerCalendario = onVerCalendario,
        mapa = {
            OsmMapView(
                faenaLat = faena.latitud,
                faenaLng = faena.longitud,
                radioMetros = faena.radioMetros,
                usuarioLat = presencia.latitud,
                usuarioLng = presencia.longitud
            )
        },
        modifier = modifier
    )
}
