package com.js.smartvolt.asiste.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.js.smartvolt.asiste.ui.components.HamburgerScaffold
import com.js.smartvolt.asiste.ui.components.UserBottomBar
import kotlinx.coroutines.flow.first
import androidx.lifecycle.viewmodel.compose.viewModel
import com.js.smartvolt.asiste.data.remote.repository.SyncRepository
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.data.local.BalizaProvider
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.data.location.UbicacionProvider
import com.js.smartvolt.asiste.viewmodel.AsistenciaViewModel
import com.js.smartvolt.asiste.viewmodel.AsistenciaViewModelFactory
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun MainView(codigoOperario: String, onCerrarSesion: () -> Unit) {
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.getAsistenciaDao(context) }
    val ubicacion = remember { UbicacionProvider(context) }
    val baliza = remember { BalizaProvider(context) }

    val alertaDao = DatabaseProvider.getAlertaDao(context)
    val sync = remember {
        SyncRepository(
            DatabaseProvider.getUsuarioDao(context),
            DatabaseProvider.getFaenaDao(context),
            dao,
            alertaDao,
            DatabaseProvider.getTurnoDao(context),
            DatabaseProvider.getHoraExtraDao(context)
        )
    }
    val vm: AsistenciaViewModel = viewModel(
        factory = AsistenciaViewModelFactory(dao, ubicacion, alertaDao, baliza, sync)
    )

    val turnoDao = DatabaseProvider.getTurnoDao(context)
    val usuarioDao = DatabaseProvider.getUsuarioDao(context)
    val faenaDao = DatabaseProvider.getFaenaDao(context)

    var selectedTab by remember { mutableStateOf(0) }
    var resultadoMarca by remember { mutableStateOf<ResultadoMarca?>(null) }
    var inicioTurno by remember { mutableStateOf<LocalTime?>(null) }
    var finTurno by remember { mutableStateOf<LocalTime?>(null) }
    var vistaExtra by remember { mutableStateOf<String?>(null) }
    var faena by remember { mutableStateOf<Faena?>(null) }
    var usuarioId by remember { mutableStateOf<Long?>(null) }
    var usuarioCargado by remember { mutableStateOf(false) }

    // Atrás vuelve a la pantalla anterior del trabajador. Si ya está en el inicio,
    // se deja que el sistema cierre la app (no se cierra la sesión).
    val puedeVolver = resultadoMarca != null || vistaExtra != null || selectedTab != 0
    BackHandler(enabled = puedeVolver) {
        when {
            resultadoMarca != null -> resultadoMarca = null
            vistaExtra != null -> vistaExtra = null
            selectedTab != 0 -> selectedTab = 0
        }
    }

    if (codigoOperario.isBlank()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Sesión no válida", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(
                "Vuelve a iniciar sesión para continuar.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = onCerrarSesion) { Text("VOLVER AL LOGIN") }
        }
        return
    }

    LaunchedEffect(codigoOperario) {
        val u = usuarioDao.getByCodigo(codigoOperario)
        if (u != null) {
            usuarioId = u.id
            vm.configurarUsuario(u.id)
            faena = u.faenaId?.let { faenaDao.getByIdOnce(it) }
            val turnos = turnoDao.getByUsuario(u.id).first()
            val hoy = LocalDate.now()
            val t = turnos.firstOrNull { it.dia == hoy && it.activo }
            inicioTurno = t?.horario
            finTurno = t?.horarioFin
        } else {
            usuarioId = null
            vm.configurarUsuario(null)
        }
        usuarioCargado = true
    }

    if (!usuarioCargado) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val faenaActual = faena
    if (faenaActual == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Sin faena asignada",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Tu usuario no tiene una faena activa. Contacta al administrador para que te asigne una.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
            Button(onClick = onCerrarSesion) { Text("CERRAR SESIÓN") }
        }
        return
    }

    if (resultadoMarca != null) {
        MarcaResultadoScreen(
            resultado = resultadoMarca!!,
            onAccion = { resultadoMarca = null }
        )
        return
    }

    if (vistaExtra != null) {
        HamburgerScaffold(
            title = if (vistaExtra == "config") "Configuración" else "Perfil",
            onConfiguracion = { vistaExtra = "config" },
            onPerfil = { vistaExtra = "perfil" },
            onCerrarSesion = onCerrarSesion,
            content = { padding ->
                Box(Modifier.padding(padding)) {
                    if (vistaExtra == "config") ConfiguracionView() else PerfilView(codigoOperario = codigoOperario)
                }
            }
        )
        return
    }

    HamburgerScaffold(
        title = "AsisteSV",
        onConfiguracion = { vistaExtra = "config" },
        onPerfil = { vistaExtra = "perfil" },
        onCerrarSesion = onCerrarSesion,
        bottomBar = {
            UserBottomBar(selectedTab = selectedTab, onTabSelected = { selectedTab = it })
        },
        content = { padding ->
            when (selectedTab) {
                0 -> InicioRoute(
                    viewModel = vm,
                    faena = faenaActual,
                    codigoOperario = codigoOperario,
                    fecha = LocalDate.now(),
                    inicioTurno = inicioTurno,
                    finTurno = finTurno,
                    frente = faenaActual.frente.ifBlank { faenaActual.nombre },
                    sinConexion = false,
                    onResultado = { resultadoMarca = it },
                    onVerCalendario = { selectedTab = 1 },
                    modifier = Modifier.padding(padding)
                )
                1 -> Box(Modifier.padding(padding)) {
                    usuarioId?.let { CalendarioView(viewModel = vm, usuarioId = it) }
                }
                2 -> Box(Modifier.padding(padding)) {
                    usuarioId?.let { HistorialView(usuarioId = it) }
                }
            }
        }
    )
}
