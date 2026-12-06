package com.js.smartvolt.asiste.ui.view.admin

import com.js.smartvolt.asiste.ui.components.*

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel
import com.js.smartvolt.asiste.data.remote.ApiResult
import com.js.smartvolt.asiste.data.remote.repository.SyncRepository
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.admin.Rol
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.session.SessionManager
import com.js.smartvolt.asiste.viewmodel.FaenaViewModel
import com.js.smartvolt.asiste.viewmodel.FaenaViewModelFactory
import com.js.smartvolt.asiste.viewmodel.UsuarioViewModelFactory
import kotlinx.coroutines.launch
import java.time.Instant

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun AdminPanelView(
    onOpenAlertas: () -> Unit,
    onOpenUsuarios: () -> Unit,
    onOpenReporte: () -> Unit,
    onOpenAlerta: (String) -> Unit = {},
    onOpenFaenas: () -> Unit = {}
) {
    val context = LocalContext.current
    val usuarioDao = DatabaseProvider.getUsuarioDao(context)
    val asistenciaDao = DatabaseProvider.getAsistenciaDao(context)
    val faenaDao = DatabaseProvider.getFaenaDao(context)
    val faenaVm: FaenaViewModel = viewModel(factory = FaenaViewModelFactory(faenaDao))
    val faenas by faenaVm.faenas.collectAsState()
    val vm: com.js.smartvolt.asiste.viewmodel.UsuarioViewModel = viewModel(factory = UsuarioViewModelFactory(usuarioDao))
    val usuarios by vm.usuarios.collectAsState()
    val asistencias by asistenciaDao.getAll().collectAsState(initial = emptyList())
    val alertaDao = DatabaseProvider.getAlertaDao(context)
    val alertas by alertaDao.getAll().collectAsState(initial = emptyList())
    val pendientes = alertas.filter {
        !it.estado.equals("VALIDADA", ignoreCase = true) &&
                !it.estado.equals("RECHAZADA", ignoreCase = true)
    }

    var dia by remember { mutableStateOf(LocalDate.now()) }
    var faenaSeleccionadaId by remember { mutableStateOf<Long?>(null) }
    var mostrarSelector by remember { mutableStateOf(false) }
    var mostrarFaenas by remember { mutableStateOf(false) }

    val formato = remember {
        DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", Locale.forLanguageTag("es-CL"))
    }
    val textoDia = dia.format(formato).replaceFirstChar { it.uppercase() }

    val usuariosFiltrados = if (faenaSeleccionadaId == null) {
        usuarios
    } else {
        usuarios.filter { it.faenaId == faenaSeleccionadaId }
    }
    val idsUsuariosFiltrados = usuariosFiltrados.map { it.id }.toSet()
    val asistenciasDelDia = asistencias.filter { a ->
        a.fecha == dia && (
            faenaSeleccionadaId == null ||
                (a.usuarioId != null && a.usuarioId in idsUsuariosFiltrados)
            )
    }
    val operariosFiltrados = usuariosFiltrados.filter { it.rol == Rol.OPERARIO && it.activo }
    val idsPresentes = asistenciasDelDia
        .filter {
            it.estado == EstadoAsistencia.CUMPLIDA ||
                it.estado == EstadoAsistencia.ATRASADA ||
                it.estado == EstadoAsistencia.EN_REVISION
        }
        .mapNotNull { it.usuarioId }
        .toSet()
    val ausentes = operariosFiltrados.count { it.id !in idsPresentes }
    val nombreFaena = faenas.firstOrNull { it.id == faenaSeleccionadaId }?.nombre
        ?: "Todas las faenas"
    val codigoAdmin = SessionManager.codigo ?: "ADMIN"
    val actualizado = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
    val scope = rememberCoroutineScope()
    var sincronizando by remember { mutableStateOf(false) }
    val sync = remember {
        SyncRepository(
            DatabaseProvider.getUsuarioDao(context),
            DatabaseProvider.getFaenaDao(context),
            DatabaseProvider.getAsistenciaDao(context),
            DatabaseProvider.getAlertaDao(context),
            DatabaseProvider.getTurnoDao(context),
            DatabaseProvider.getHoraExtraDao(context)
        )
    }

    if (mostrarSelector) {
        // El DatePicker trabaja con milisegundos en UTC
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dia
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { mostrarSelector = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            dia = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        mostrarSelector = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelector = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())) {
        AdminHeader("PANEL ADMINISTRADOR", "$codigoAdmin · Actualizado $actualizado")

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(
                onClick = {
                    if (!sincronizando) {
                        scope.launch {
                            sincronizando = true
                            when (val r = sync.descargarTodo()) {
                                is ApiResult.Ok -> Toast.makeText(context, "Datos sincronizados", Toast.LENGTH_SHORT).show()
                                is ApiResult.Error -> Toast.makeText(context, "Sin conexión: ${r.mensaje}", Toast.LENGTH_LONG).show()
                            }
                            sincronizando = false
                        }
                    }
                },
                enabled = !sincronizando
            ) { Text(if (sincronizando) "Sincronizando..." else "Sincronizar") }
        }

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { mostrarSelector = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Filtrar por fecha")
                Spacer(Modifier.width(8.dp))
                Text("Filtrar por fecha")
            }
            TextButton(
                onClick = { dia = LocalDate.now() },
                enabled = dia != LocalDate.now()
            ) { Text("Hoy") }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { dia = dia.minusDays(1) }) { Text("<") }
            Text(textoDia, style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { dia = dia.plusDays(1) }) { Text(">") }
        }

        Spacer(Modifier.height(12.dp))
        Box {
            TextButton(onClick = { mostrarFaenas = true }) {
                Text(
                    "Faena: $nombreFaena (${faenas.size})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            DropdownMenu(
                expanded = mostrarFaenas,
                onDismissRequest = { mostrarFaenas = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Todas las faenas") },
                    onClick = {
                        faenaSeleccionadaId = null
                        mostrarFaenas = false
                    }
                )
                faenas.forEach { f ->
                    DropdownMenuItem(
                        text = { Text(f.nombre) },
                        onClick = {
                            faenaSeleccionadaId = f.id
                            mostrarFaenas = false
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiCard("${asistenciasDelDia.size}", "ASISTENCIAS", Modifier.weight(1f)) { }
            KpiCard("${usuariosFiltrados.size}", "USUARIOS", Modifier.weight(1f)) { }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiCard("$ausentes", "AUSENTES", Modifier.weight(1f)) { onOpenUsuarios() }
            KpiCard("${pendientes.size}", "ALERTAS", Modifier.weight(1f)) { onOpenAlertas() }
        }

        Spacer(Modifier.height(16.dp))
        Text("REQUIERE ATENCIÓN", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(4.dp))
        Card(
            Modifier
                .fillMaxWidth()
                .clickable { onOpenAlertas() }
        ) {
            Column(Modifier.padding(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (pendientes.isEmpty()) "Sin alertas pendientes"
                        else "${pendientes.size} alerta(s) sin revisar",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text("›", color = MaterialTheme.colorScheme.primary)
                }

                pendientes.take(3).forEach { alerta ->
                    HorizontalDivider(
                        Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outline
                    )
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAlerta(alerta.id.toString()) }
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${alerta.codigoOperario} · " +
                                        "${alerta.tipoMarca} ${alerta.hora}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "EN REVISIÓN",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = alerta.motivo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ASISTENCIA POR FAENA", style = MaterialTheme.typography.titleSmall)
            TextButton(onClick = onOpenFaenas) { Text("ADMINISTRAR") }
        }
        Spacer(Modifier.height(4.dp))
        if (faenas.isEmpty()) {
            Text("No hay faenas registradas")
        } else {
            faenas.forEach { f ->
                val usuariosFaena = usuarios.filter {
                    it.faenaId == f.id && it.rol == Rol.OPERARIO && it.activo
                }
                val idsFaena = usuariosFaena.map { it.id }.toSet()
                val presentes = idsPresentes.count { it in idsFaena }
                val total = usuariosFaena.size
                val pct = if (total == 0) 0f else presentes.toFloat() / total
                FaenaRow(f.nombre, "$presentes/$total", pct)
            }
        }

        Spacer(Modifier.height(8.dp))
        CommonButton(text = "VER REPORTE DE HORAS", onClick = onOpenReporte, modifier = Modifier.fillMaxWidth())
    }
}

