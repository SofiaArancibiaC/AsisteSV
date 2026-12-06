package com.js.smartvolt.asiste.ui.view.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.js.smartvolt.asiste.data.remote.repository.SyncRepository
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.model.data.local.normalizarUuidBaliza
import com.js.smartvolt.asiste.ui.components.AdminHeader
import com.js.smartvolt.asiste.ui.components.CommonButton
import com.js.smartvolt.asiste.ui.theme.Medidas
import com.js.smartvolt.asiste.ui.theme.colorsCampo
import com.js.smartvolt.asiste.viewmodel.FaenaViewModel
import com.js.smartvolt.asiste.viewmodel.FaenaViewModelFactory
import kotlinx.coroutines.launch
import java.util.Locale

// ---------------------------------------------------------------
// Lista de faenas
// ---------------------------------------------------------------
@Composable
fun AdminFaenasView(
    onBack: () -> Unit,
    onNew: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val context = LocalContext.current
    val faenaDao = remember { DatabaseProvider.getFaenaDao(context) }
    val usuarioDao = remember { DatabaseProvider.getUsuarioDao(context) }
    val faenaVm: FaenaViewModel = viewModel(factory = FaenaViewModelFactory(faenaDao))
    val faenas by faenaVm.faenas.collectAsState()
    val usuarios by usuarioDao.getAll().collectAsState(initial = emptyList())

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("FAENAS", "Administra ubicaciones, radios y balizas", onBack)

        Spacer(Modifier.height(Medidas.EspacioS))

        Text(
            text = "${faenas.size} faena(s) registrada(s)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(Medidas.EspacioM))

        if (faenas.isEmpty()) {
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aún no hay faenas registradas",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(faenas, key = { it.id }) { faena ->
                    FaenaAdminCard(
                        faena = faena,
                        usuarios = usuarios.count { it.faenaId == faena.id },
                        onClick = { onEdit(faena.id) }
                    )
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioM))

        CommonButton(
            text = "NUEVA FAENA",
            onClick = onNew,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FaenaAdminCard(faena: Faena, usuarios: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(Medidas.PaddingCard)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = faena.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID ${faena.id} · $usuarios usuario(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = "Editar faena",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${formatoCoordenada(faena.latitud)}, " +
                            "${formatoCoordenada(faena.longitud)} · " +
                            "radio ${faena.radioMetros.toInt()} m",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = if (faena.requiereBaliza) {
                    "Baliza BLE configurada · RSSI mínimo ${faena.balizaRssiMin} dBm"
                } else {
                    "Validación solo por GPS"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (faena.requiereBaliza) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

// ---------------------------------------------------------------
// Crear / editar faena
// ---------------------------------------------------------------
@Composable
fun AdminFaenaFormView(id: Long?, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val faenaDao = remember { DatabaseProvider.getFaenaDao(context) }

    var cargando by remember(id) { mutableStateOf(id != null) }
    var noEncontrada by remember(id) { mutableStateOf(false) }
    var original by remember(id) { mutableStateOf<Faena?>(null) }

    var nombre by remember(id) { mutableStateOf("") }
    var frente by remember(id) { mutableStateOf("") }
    var latitud by remember(id) { mutableStateOf("") }
    var longitud by remember(id) { mutableStateOf("") }
    var radio by remember(id) { mutableStateOf("100") }
    var balizaUuid by remember(id) { mutableStateOf("") }
    var major by remember(id) { mutableStateOf("") }
    var minor by remember(id) { mutableStateOf("") }
    var rssi by remember(id) { mutableStateOf("-75") }

    var usuariosAsignados by remember(id) { mutableStateOf(0) }
    var alertasVinculadas by remember(id) { mutableStateOf(0) }
    var mostrarEliminar by remember(id) { mutableStateOf(false) }
    var mensajeBloqueo by remember(id) { mutableStateOf<String?>(null) }

    LaunchedEffect(id) {
        if (id == null) {
            cargando = false
            return@LaunchedEffect
        }
        val cargada = faenaDao.getByIdOnce(id)
        if (cargada == null) {
            noEncontrada = true
            cargando = false
            return@LaunchedEffect
        }
        original = cargada
        nombre = cargada.nombre
        frente = cargada.frente
        latitud = cargada.latitud.toString()
        longitud = cargada.longitud.toString()
        radio = cargada.radioMetros.toString()
        balizaUuid = cargada.balizaUuid
        major = cargada.balizaMajor?.toString().orEmpty()
        minor = cargada.balizaMinor?.toString().orEmpty()
        rssi = cargada.balizaRssiMin.toString()
        usuariosAsignados = faenaDao.countUsuarios(id)
        alertasVinculadas = faenaDao.countAlertas(id)
        cargando = false
    }

    if (cargando) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    if (noEncontrada) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
        ) {
            AdminHeader("FAENA NO ENCONTRADA", onBack = onBack)
            Spacer(Modifier.height(Medidas.EspacioL))
            Text("La faena que intentas editar ya no existe.")
        }
        return
    }

    val latValor = parsearDecimal(latitud)
    val lngValor = parsearDecimal(longitud)
    val radioValor = parsearDecimal(radio)
    val uuidTexto = balizaUuid.trim()
    val uuidNormalizado = if (uuidTexto.isEmpty()) null else normalizarUuidBaliza(uuidTexto)
    val majorTexto = major.trim()
    val minorTexto = minor.trim()
    val majorValor = if (majorTexto.isEmpty()) null else majorTexto.toIntOrNull()
    val minorValor = if (minorTexto.isEmpty()) null else minorTexto.toIntOrNull()
    val rssiTexto = rssi.trim()
    val rssiValor = if (rssiTexto.isEmpty()) -75 else rssiTexto.toIntOrNull()

    val latOk = latValor != null && latValor in -90.0..90.0
    val lngOk = lngValor != null && lngValor in -180.0..180.0
    val radioOk = radioValor != null && radioValor > 0.0
    val uuidOk = uuidTexto.isEmpty() || uuidNormalizado != null
    val majorOk = majorTexto.isEmpty() || (majorValor != null && majorValor in 0..65535)
    val minorOk = minorTexto.isEmpty() || (minorValor != null && minorValor in 0..65535)
    val rssiOk = rssiValor != null && rssiValor in -100..0
    val formularioValido = nombre.isNotBlank() && latOk && lngOk && radioOk &&
            uuidOk && majorOk && minorOk && rssiOk

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader(
            title = if (id == null) "NUEVA FAENA" else "EDITAR FAENA",
            subtitle = original?.let { "ID ${it.id}" } ?: "Define ubicación, radio y baliza",
            onBack = onBack
        )

        Spacer(Modifier.height(Medidas.EspacioL))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Medidas.PaddingCard)) {
                Text("DATOS DE LA FAENA", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = nombre,
                    onValorChange = { nombre = it },
                    etiqueta = "Nombre de la faena",
                    ayuda = "Obligatorio",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = frente,
                    onValorChange = { frente = it },
                    etiqueta = "Frente de trabajo",
                    ayuda = "Ej: Frente Norte. Si se deja vacío se muestra el nombre de la faena.",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = latitud,
                    onValorChange = { latitud = it },
                    etiqueta = "Latitud",
                    error = if (!latOk) "Ingresa una latitud entre -90 y 90." else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = longitud,
                    onValorChange = { longitud = it },
                    etiqueta = "Longitud",
                    error = if (!lngOk) "Ingresa una longitud entre -180 y 180." else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = radio,
                    onValorChange = { radio = it },
                    etiqueta = "Radio permitido (metros)",
                    keyboardType = KeyboardType.Number,
                    error = if (!radioOk) "El radio debe ser mayor que 0." else null,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(Medidas.EspacioM))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(Medidas.PaddingCard)) {
                Text("BALIZA BLE (OPCIONAL)", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Si dejas el UUID vacío, la faena valida solo por GPS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = balizaUuid,
                    onValorChange = { balizaUuid = it },
                    etiqueta = "UUID iBeacon",
                    error = if (!uuidOk) "UUID inválido. Ej: E2C56DB5-DFFB-48D2-B060-D0F5A71096E0" else null,
                    ayuda = if (uuidTexto.isEmpty()) "Sin baliza: solo GPS" else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(Medidas.EspacioM))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CampoTexto(
                        valor = major,
                        onValorChange = { major = it },
                        etiqueta = "Major",
                        keyboardType = KeyboardType.Number,
                        error = if (!majorOk) "0 a 65535" else null,
                        modifier = Modifier.weight(1f)
                    )
                    CampoTexto(
                        valor = minor,
                        onValorChange = { minor = it },
                        etiqueta = "Minor",
                        keyboardType = KeyboardType.Number,
                        error = if (!minorOk) "0 a 65535" else null,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(Medidas.EspacioM))

                CampoTexto(
                    valor = rssi,
                    onValorChange = { rssi = it },
                    etiqueta = "RSSI mínimo (dBm)",
                    error = if (!rssiOk) "Debe estar entre -100 y 0 dBm." else null,
                    ayuda = "Ej: -75. Mientras más negativo, más lejos se acepta.",
                    modifier = Modifier.fillMaxWidth()
                )

                if (uuidTexto.isEmpty() && (majorTexto.isNotEmpty() || minorTexto.isNotEmpty())) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Major y minor se ignoran porque no hay UUID configurado.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        CommonButton(
            text = "GUARDAR",
            enabled = formularioValido,
            onClick = {
                if (formularioValido) {
                    val faena = Faena(
                        id = id ?: 0,
                        nombre = nombre.trim(),
                        frente = frente.trim(),
                        presentes = original?.presentes ?: 0,
                        total = original?.total ?: 0,
                        latitud = latValor!!,
                        longitud = lngValor!!,
                        radioMetros = radioValor!!,
                        balizaUuid = uuidNormalizado.orEmpty().uppercase(Locale.ROOT),
                        balizaMajor = if (uuidNormalizado == null) null else majorValor,
                        balizaMinor = if (uuidNormalizado == null) null else minorValor,
                        balizaRssiMin = rssiValor ?: -75,
                        idRemoto = original?.idRemoto,
                        pendiente = true,
                        eliminado = false
                    )
                    scope.launch {
                        faenaDao.upsert(faena)
                        val sync = SyncRepository(
                            DatabaseProvider.getUsuarioDao(context),
                            DatabaseProvider.getFaenaDao(context),
                            DatabaseProvider.getAsistenciaDao(context),
                            DatabaseProvider.getAlertaDao(context),
                            DatabaseProvider.getTurnoDao(context),
                            DatabaseProvider.getHoraExtraDao(context)
                        )
                        sync.sincronizar()
                        onBack()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (id != null && original != null) {
            Spacer(Modifier.height(Medidas.EspacioS))
            TextButton(
                onClick = {
                    val bloqueo = when {
                        usuariosAsignados > 0 ->
                            "No se puede eliminar: tiene $usuariosAsignados usuario(s) asignado(s). " +
                                    "Reasígnalos a otra faena primero."
                        alertasVinculadas > 0 ->
                            "No se puede eliminar: tiene $alertasVinculadas alerta(s) asociadas. " +
                                    "Conserva el historial de revisión."
                        else -> null
                    }
                    if (bloqueo != null) mensajeBloqueo = bloqueo else mostrarEliminar = true
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("ELIMINAR FAENA")
            }
        }
    }

    if (mostrarEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarEliminar = false },
            title = { Text("Eliminar faena") },
            text = {
                Text("¿Seguro que quieres eliminar \"$nombre\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarEliminar = false
                        val faena = original
                        if (faena != null) {
                            scope.launch {
                                val usuarios = faenaDao.countUsuarios(faena.id)
                                val alertas = faenaDao.countAlertas(faena.id)
                                if (usuarios > 0 || alertas > 0) {
                                    mensajeBloqueo =
                                        "No se puede eliminar: tiene $usuarios usuario(s) y " +
                                                "$alertas alerta(s) asociadas."
                                } else {
                                    if (faena.idRemoto == null) {
                                        faenaDao.delete(faena)
                                    } else {
                                        faenaDao.upsert(faena.copy(eliminado = true, pendiente = true))
                                    }
                                    onBack()
                                }
                            }
                        }
                    }
                ) {
                    Text("ELIMINAR", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEliminar = false }) { Text("CANCELAR") }
            }
        )
    }

    mensajeBloqueo?.let { mensaje ->
        AlertDialog(
            onDismissRequest = { mensajeBloqueo = null },
            title = { Text("No se puede eliminar") },
            text = { Text(mensaje) },
            confirmButton = {
                TextButton(onClick = { mensajeBloqueo = null }) { Text("ENTENDIDO") }
            }
        )
    }
}

@Composable
private fun CampoTexto(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    error: String? = null,
    ayuda: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error) }
        } else if (ayuda != null) {
            { Text(ayuda) }
        } else null,
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        colors = colorsCampo(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier
    )
}

private fun parsearDecimal(texto: String): Double? =
    texto.trim().replace(',', '.').toDoubleOrNull()

private fun formatoCoordenada(valor: Double): String =
    String.format(Locale.forLanguageTag("es-CL"), "%.5f", valor)
