package com.js.smartvolt.asiste.ui.view.admin

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.js.smartvolt.asiste.data.remote.ApiResult
import com.js.smartvolt.asiste.data.remote.mapper.toEntity
import com.js.smartvolt.asiste.data.remote.repository.SyncRepository
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.RecuperarUsuario
import com.js.smartvolt.asiste.model.admin.Rol
import com.js.smartvolt.asiste.model.admin.HoraExtra
import com.js.smartvolt.asiste.model.admin.EstadoHorasExtras
import com.js.smartvolt.asiste.model.admin.Turno
import com.js.smartvolt.asiste.model.admin.Usuario
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.security.LoginAttemptStore
import com.js.smartvolt.asiste.security.PasswordHasher
import com.js.smartvolt.asiste.session.BiometricSessionManager
import com.js.smartvolt.asiste.session.DeviceBindingStore
import com.js.smartvolt.asiste.session.SessionManager
import com.js.smartvolt.asiste.ui.components.*
import com.js.smartvolt.asiste.ui.theme.Medidas
import com.js.smartvolt.asiste.ui.theme.colorsCampo
import com.js.smartvolt.asiste.ui.theme.estados
import com.js.smartvolt.asiste.ui.theme.inicial
import com.js.smartvolt.asiste.ui.theme.tenue
import com.js.smartvolt.asiste.viewmodel.FaenaViewModel
import com.js.smartvolt.asiste.viewmodel.FaenaViewModelFactory
import com.js.smartvolt.asiste.viewmodel.UsuarioViewModel
import com.js.smartvolt.asiste.viewmodel.UsuarioViewModelFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

// ---------------------------------------------------------------
// Componentes compartidos
// ---------------------------------------------------------------
@Composable
private fun Avatar(texto: String, size: androidx.compose.ui.unit.Dp = Medidas.AvatarS) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto.inicial(),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            style = if (size > Medidas.AvatarS) MaterialTheme.typography.headlineMedium
            else MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
internal fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(Medidas.BordeCard, MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(Medidas.PaddingCard), content = content)
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(Medidas.EspacioXS))
}

@Composable
private fun BadgeEstado(texto: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(color.tenue())
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = texto,
            color = color,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun BotonPrincipal(texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(Medidas.AlturaBoton),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

/** Campo que se ve como input pero abre un diálogo (fecha, hora). */
@Composable
private fun CampoSelector(etiqueta: String, valor: String, onClick: () -> Unit) {
    Column {
        EtiquetaCampo(etiqueta)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable(onClick = onClick),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(Medidas.BordeCard, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }
}

// ---------------------------------------------------------------
// Lista de usuarios
// ---------------------------------------------------------------
@Composable
fun AdminUsuariosView(onNew: () -> Unit, onOpenPerfil: (String) -> Unit) {
    val context = LocalContext.current
    val dao = DatabaseProvider.getUsuarioDao(context)
    val vm: UsuarioViewModel = viewModel(factory = UsuarioViewModelFactory(dao))
    val usuarios by vm.usuarios.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("USUARIOS")

        Spacer(Modifier.height(Medidas.EspacioS))

        BadgeEstado("Total: ${usuarios.size} usuarios", MaterialTheme.colorScheme.primary)

        Spacer(Modifier.height(Medidas.EspacioM))

        if (usuarios.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Aún no hay usuarios registrados",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(usuarios) { u ->
                    Panel(onClick = { onOpenPerfil(u.codigo ?: u.correo) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Avatar(u.nombre.ifBlank { u.correo })
                            Spacer(Modifier.width(Medidas.EspacioM))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = u.nombre.ifBlank { u.correo },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = u.correo,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowRight,
                                contentDescription = "Ver perfil",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioM))

        BotonPrincipal("NUEVO USUARIO", onClick = onNew)
    }
}

// ---------------------------------------------------------------
// Perfil de usuario
// ---------------------------------------------------------------
@Composable
private fun AccionCard(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    onClick: () -> Unit
) {
    Panel(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(Medidas.AvatarS)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primary.tenue()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(Medidas.EspacioM))
            Column(Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = descripcion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AdminPerfilUsuarioView(codigo: String, onBack: () -> Unit, onTurnos: () -> Unit, onHorasExtra: () -> Unit) {
    val context = LocalContext.current
    val dao = DatabaseProvider.getUsuarioDao(context)
    val scope = rememberCoroutineScope()
    var usuario by remember(codigo) { mutableStateOf<Usuario?>(null) }
    var mostrarResetEquipo by remember { mutableStateOf(false) }
    var mostrarResetClave by remember { mutableStateOf(false) }

    LaunchedEffect(codigo) {
        usuario = dao.getByCodigo(codigo)
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("PERFIL USUARIO", codigo, onBack)

        Spacer(Modifier.height(Medidas.EspacioL))

        Panel {
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Avatar(usuario?.nombre?.ifBlank { codigo } ?: codigo, Medidas.AvatarL)
                Spacer(Modifier.height(Medidas.EspacioM))
                Text(
                    text = usuario?.nombre?.ifBlank { codigo } ?: codigo,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = codigo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                usuario?.let { u ->
                    Spacer(Modifier.height(Medidas.EspacioS))
                    Text(
                        text = u.correo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${u.rol.name} · ${if (u.activo) "Activo" else "Inactivo"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (u.activo) MaterialTheme.estados.cumplida
                        else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        AccionCard(
            titulo = "Asignar turnos",
            descripcion = "Define días y horarios del operario",
            icono = Icons.Filled.List,
            onClick = onTurnos
        )
        Spacer(Modifier.height(10.dp))
        AccionCard(
            titulo = "Horas extra",
            descripcion = "Registra y revisa horas extra",
            icono = Icons.Filled.Add,
            onClick = onHorasExtra
        )
        Spacer(Modifier.height(10.dp))
        AccionCard(
            titulo = "Restablecer contraseña",
            descripcion = "Asigna una clave temporal si el usuario la olvidó",
            icono = Icons.Filled.Lock,
            onClick = { mostrarResetClave = true }
        )
        Spacer(Modifier.height(10.dp))
        AccionCard(
            titulo = "Restablecer dispositivo",
            descripcion = "Libera la cuenta para vincular otro equipo",
            icono = Icons.Filled.Refresh,
            onClick = { mostrarResetEquipo = true }
        )

        Spacer(Modifier.height(Medidas.EspacioM))
        Text(
            "El usuario también puede configurar una pregunta de seguridad desde " +
                    "Configuración > Seguridad para recuperar su clave sin intervención del administrador.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }

    if (mostrarResetEquipo) {
        AlertDialog(
            onDismissRequest = { mostrarResetEquipo = false },
            title = { Text("Restablecer dispositivo") },
            text = {
                Text(
                    "La cuenta $codigo quedará libre para vincularse al próximo equipo " +
                            "donde inicie sesión. Úsalo solo si el trabajador cambió de teléfono " +
                            "o perdió el equipo."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        DeviceBindingStore.desvincular(context, codigo)
                        if (SessionManager.usuario?.codigo == codigo) {
                            BiometricSessionManager.limpiar(context)
                        }
                        mostrarResetEquipo = false
                        Toast.makeText(
                            context,
                            "Vínculo de dispositivo restablecido para $codigo.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                ) {
                    Text("RESTABLECER")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarResetEquipo = false }) {
                    Text("CANCELAR")
                }
            }
        )
    }

    if (mostrarResetClave) {
        var nueva by remember { mutableStateOf("") }
        var confirmar by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        var guardando by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!guardando) mostrarResetClave = false },
            title = { Text("Restablecer contraseña") },
            text = {
                Column {
                    Text(
                        "Asigna una contraseña temporal para $codigo. " +
                                "Comunícala por un canal seguro y pide al usuario que la cambie " +
                                "desde Configuración > Seguridad al iniciar sesión.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(Medidas.EspacioM))
                    OutlinedTextField(
                        value = nueva,
                        onValueChange = { nueva = it; error = null },
                        label = { Text("Nueva contraseña temporal") },
                        singleLine = true,
                        enabled = !guardando,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Medidas.EspacioS))
                    OutlinedTextField(
                        value = confirmar,
                        onValueChange = { confirmar = it; error = null },
                        label = { Text("Confirmar contraseña") },
                        singleLine = true,
                        enabled = !guardando,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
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
                        if (nueva.length < 8) {
                            error = "La contraseña debe tener al menos 8 caracteres."
                        } else if (nueva != confirmar) {
                            error = "Las contraseñas no coinciden."
                        } else {
                            scope.launch {
                                guardando = true
                                val cuenta = dao.getByCodigo(codigo)
                                if (cuenta == null) {
                                    error = "No se encontró la cuenta."
                                    guardando = false
                                    return@launch
                                }
                                val hash = withContext(Dispatchers.Default) {
                                    PasswordHasher.hash(nueva)
                                }
                                dao.actualizarPassword(cuenta.id, hash)
                                LoginAttemptStore.limpiar(context, cuenta.correo)
                                if (SessionManager.usuario?.codigo == cuenta.codigo) {
                                    BiometricSessionManager.limpiar(context)
                                }
                                guardando = false
                                mostrarResetClave = false
                                Toast.makeText(
                                    context,
                                    "Contraseña restablecida para $codigo.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                ) {
                    Text(if (guardando) "GUARDANDO..." else "RESTABLECER")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { mostrarResetClave = false },
                    enabled = !guardando
                ) {
                    Text("CANCELAR")
                }
            }
        )
    }
}

// ---------------------------------------------------------------
// Nuevo usuario
// ---------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminNuevoUsuarioView(onBack: () -> Unit) {
    val context = LocalContext.current
    val dao = DatabaseProvider.getUsuarioDao(context)
    val faenaDao = DatabaseProvider.getFaenaDao(context)
    val faenaVm: FaenaViewModel = viewModel(factory = FaenaViewModelFactory(faenaDao))
    val faenas by faenaVm.faenas.collectAsState()
    val scope = rememberCoroutineScope()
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

    var correo by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var errorGuardar by remember { mutableStateOf<String?>(null) }
    var guardando by remember { mutableStateOf(false) }
    var selectedFaenaId by remember { mutableStateOf(0L) }
    var expanded by remember { mutableStateOf(false) }
    var selectedRol by remember { mutableStateOf(Rol.OPERARIO) }
    var expandRol by remember { mutableStateOf(false) }

    LaunchedEffect(faenas) {
        if (selectedFaenaId == 0L && faenas.isNotEmpty()) selectedFaenaId = faenas.first().id
    }

    val correoValido = android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()
    val correoInvalido = correo.isNotBlank() && !correoValido
    val claveValida = clave.length >= 8
    val clavesCoinciden = clave == confirmarClave
    val formularioValido = correoValido && nombre.isNotBlank() && selectedFaenaId != 0L &&
            claveValida && clavesCoinciden
    val nombreFaenaSeleccionada = faenas.firstOrNull { it.id == selectedFaenaId }?.nombre
    val selectedName = nombreFaenaSeleccionada ?: "Seleccionar"

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("NUEVO USUARIO", onBack = onBack)

        Spacer(Modifier.height(Medidas.EspacioL))

        Panel {
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                isError = correoInvalido,
                supportingText = if (correoInvalido) {
                    { Text("Correo inválido") }
                } else null,
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = colorsCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(Medidas.EspacioM))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = colorsCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(Medidas.EspacioM))

            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Faena asignada") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    shape = MaterialTheme.shapes.medium,
                    colors = colorsCampo(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    faenas.forEach { f ->
                        DropdownMenuItem(
                            text = { Text(f.nombre) },
                            onClick = { selectedFaenaId = f.id; expanded = false }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioM))

        ExposedDropdownMenuBox(expanded = expandRol, onExpandedChange = { expandRol = !expandRol }) {
            OutlinedTextField(
                value = selectedRol.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Rol") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandRol) },
                shape = MaterialTheme.shapes.medium,
                colors = colorsCampo(),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expandRol, onDismissRequest = { expandRol = false }) {
                Rol.values().forEach { r ->
                    DropdownMenuItem(
                        text = { Text(r.name) },
                        onClick = { selectedRol = r; expandRol = false }
                    )
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioM))

        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Contraseña inicial") },
            isError = clave.isNotBlank() && !claveValida,
            supportingText = if (clave.isNotBlank() && !claveValida) {
                { Text("Mínimo 8 caracteres") }
            } else {
                { Text("Mínimo 8 caracteres. El usuario podrá cambiarla después.") }
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = MaterialTheme.shapes.medium,
            colors = colorsCampo(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(Medidas.EspacioM))

        OutlinedTextField(
            value = confirmarClave,
            onValueChange = { confirmarClave = it },
            label = { Text("Confirmar contraseña") },
            isError = confirmarClave.isNotBlank() && !clavesCoinciden,
            supportingText = if (confirmarClave.isNotBlank() && !clavesCoinciden) {
                { Text("Las contraseñas no coinciden") }
            } else null,
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = MaterialTheme.shapes.medium,
            colors = colorsCampo(),
            modifier = Modifier.fillMaxWidth()
        )

        errorGuardar?.let {
            Spacer(Modifier.height(Medidas.EspacioS))
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        BotonPrincipal(
            texto = if (guardando) "GUARDANDO..." else "GUARDAR",
            enabled = formularioValido && !guardando
        ) {
            if (formularioValido && !guardando) {
                val correoNormalizado = correo.trim().lowercase()
                val prefijo = when (selectedRol) {
                    Rol.ADMIN -> "ADMIN"
                    Rol.CAPATAZ -> "CAP"
                    Rol.OPERARIO -> "OP"
                }
                scope.launch {
                    guardando = true
                    try {
                        errorGuardar = null
                        if (dao.existeCorreo(correoNormalizado) > 0) {
                            errorGuardar = "Ya existe un usuario con ese correo."
                            return@launch
                        }
                        var codigo: String
                        do {
                            codigo = "$prefijo-" + UUID.randomUUID().toString()
                                .replace("-", "")
                                .take(6)
                                .uppercase()
                        } while (dao.getByCodigo(codigo) != null)
                        val hash = withContext(Dispatchers.Default) { PasswordHasher.hash(clave) }
                        val nuevo = Usuario(
                            correo = correoNormalizado,
                            nombre = nombre.trim(),
                            passwordHash = hash,
                            codigo = codigo,
                            rol = selectedRol,
                            faenaId = selectedFaenaId,
                            activo = true
                        )

                        when (val envio = sync.crearUsuarioEnServidor(nuevo)) {
                            is ApiResult.Ok -> {
                                dao.insertar(envio.data.toEntity(passwordHashLocal = hash))
                                Toast.makeText(
                                    context,
                                    "Usuario guardado en el servidor.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                onBack()
                            }

                            is ApiResult.Error -> {
                                if (envio.codigo == null) {
                                    // Sin conexión: queda guardado en el teléfono con id negativo
                                    // y se sube en la próxima sincronización.
                                    // La faena pudo haber cambiado de id al subirse al backend.
                                    val faenaLocal = nombreFaenaSeleccionada
                                        ?.let { faenaDao.getByNombre(it) }
                                        ?: faenaDao.getByIdOnce(selectedFaenaId)
                                    dao.insertar(
                                        nuevo.copy(
                                            id = -System.currentTimeMillis(),
                                            faenaId = faenaLocal?.id ?: selectedFaenaId,
                                            pendiente = true
                                        )
                                    )
                                    Toast.makeText(
                                        context,
                                        "Guardado en el teléfono. Se enviará al servidor al recuperar la conexión.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    onBack()
                                } else {
                                    // El servidor respondió con un error (400, 500, etc.).
                                    // No se guarda en Room para no ocultar el problema.
                                    errorGuardar =
                                        "El servidor rechazó el usuario (${envio.codigo}): ${envio.mensaje}"
                                }
                            }
                        }
                    } catch (e: Exception) {
                        errorGuardar =
                            "No se pudo guardar el usuario: ${e.message ?: "error desconocido"}"
                    } finally {
                        guardando = false
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// Asignar turnos
// ---------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTurnosView(codigo: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val usuarioDao = DatabaseProvider.getUsuarioDao(context)
    val turnoDao = DatabaseProvider.getTurnoDao(context)
    val operarios by usuarioDao.getByRol(Rol.OPERARIO).collectAsState(initial = emptyList())

    var selectedUsuarioId by remember { mutableStateOf(0L) }
    var selectedUsuarioCodigo by remember { mutableStateOf(codigo) }
    var dia by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    var horario by remember { mutableStateOf("08:00") }
    var horarioFin by remember { mutableStateOf("14:00") }
    var activo by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showTimePickerFin by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()
    val timePickerFinState = rememberTimePickerState()

    LaunchedEffect(operarios) {
        if (selectedUsuarioId == 0L && operarios.isNotEmpty()) {
            val match = operarios.firstOrNull { it.codigo == codigo } ?: operarios.first()
            selectedUsuarioId = match.id
            selectedUsuarioCodigo = match.codigo
        }
    }

    val turnos by (if (selectedUsuarioId != 0L) turnoDao.getByUsuario(selectedUsuarioId) else flowOf(emptyList()))
        .collectAsState(initial = emptyList())

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("ASIGNAR TURNOS", selectedUsuarioCodigo, onBack)

        Spacer(Modifier.height(Medidas.EspacioL))

        Panel {
            OutlinedTextField(
                value = selectedUsuarioCodigo,
                onValueChange = {},
                readOnly = true,
                label = { Text("Operario") },
                shape = MaterialTheme.shapes.medium,
                colors = colorsCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(Medidas.EspacioM))

            Row(horizontalArrangement = Arrangement.spacedBy(Medidas.EspacioM)) {
                Box(Modifier.weight(1f)) {
                    CampoSelector(
                        etiqueta = "DÍA",
                        valor = if (dia.isBlank()) "Seleccionar día" else dia,
                        onClick = { showDatePicker = true }
                    )
                }
                Box(Modifier.weight(1f)) {
                    CampoSelector(
                        etiqueta = "INICIO",
                        valor = horario,
                        onClick = { showTimePicker = true }
                    )
                }
            }

            Spacer(Modifier.height(Medidas.EspacioS))

            CampoSelector(
                etiqueta = "TÉRMINO",
                valor = horarioFin,
                onClick = { showTimePickerFin = true }
            )

            val finValido = runCatching {
                java.time.LocalTime.parse(horarioFin) != java.time.LocalTime.parse(horario)
            }.getOrDefault(false)
            if (!finValido) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "La hora de término debe ser distinta a la de inicio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(Medidas.EspacioM))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Turno activo",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(checked = activo, onCheckedChange = { activo = it })
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        val finValido = runCatching {
            java.time.LocalTime.parse(horarioFin) != java.time.LocalTime.parse(horario)
        }.getOrDefault(false)
        BotonPrincipal(
            "GUARDAR TURNO",
            enabled = selectedUsuarioId != 0L && finValido
        ) {
            if (selectedUsuarioId != 0L && finValido) {
                scope.launch {
                    turnoDao.upsert(
                        Turno(
                            usuarioId = selectedUsuarioId,
                            dia = java.time.LocalDate.parse(dia),
                            activo = activo,
                            horario = java.time.LocalTime.parse(horario),
                            horarioFin = java.time.LocalTime.parse(horarioFin),
                            pendiente = true
                        )
                    )
                    val sync = SyncRepository(
                        DatabaseProvider.getUsuarioDao(context),
                        DatabaseProvider.getFaenaDao(context),
                        DatabaseProvider.getAsistenciaDao(context),
                        DatabaseProvider.getAlertaDao(context),
                        DatabaseProvider.getTurnoDao(context),
                        DatabaseProvider.getHoraExtraDao(context)
                    )
                    sync.sincronizar()
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        Text(
            text = "TURNOS ASIGNADOS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Medidas.EspacioS))

        if (turnos.isEmpty()) {
            Text(
                text = "Este operario aún no tiene turnos",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = Medidas.EspacioM),
                textAlign = TextAlign.Center
            )
        } else {
            turnos.sortedBy { it.dia }.forEach { t ->
                val colorTurno = if (t.activo) MaterialTheme.estados.cumplida else MaterialTheme.estados.enRevision
                Panel(Modifier.padding(bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${t.dia}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${t.horario} – ${t.horarioFin ?: "--:--"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BadgeEstado(if (t.activo) "Activo" else "Inactivo", colorTurno)
                        IconButton(onClick = {
                            scope.launch {
                                if (t.idRemoto == null) {
                                    turnoDao.delete(t)
                                } else {
                                    turnoDao.upsert(t.copy(eliminado = true, pendiente = true))
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar turno",
                                tint = MaterialTheme.estados.rechazada
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        dia = java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneId.of("UTC"))
                            .toLocalDate()
                            .toString()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    horario = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancelar") }
            },
            text = { TimePicker(state = timePickerState) }
        )
    }

    if (showTimePickerFin) {
        AlertDialog(
            onDismissRequest = { showTimePickerFin = false },
            confirmButton = {
                TextButton(onClick = {
                    horarioFin = "%02d:%02d".format(timePickerFinState.hour, timePickerFinState.minute)
                    showTimePickerFin = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerFin = false }) { Text("Cancelar") }
            },
            text = { TimePicker(state = timePickerFinState) }
        )
    }
}

// ---------------------------------------------------------------
// Horas extra
// ---------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHorasExtraView(codigo: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val usuarioDao = DatabaseProvider.getUsuarioDao(context)
    val horaExtraDao = DatabaseProvider.getHoraExtraDao(context)
    val operarios by usuarioDao.getByRol(Rol.OPERARIO).collectAsState(initial = emptyList())

    var selectedUsuarioId by remember { mutableStateOf(0L) }
    var selectedUsuarioCodigo by remember { mutableStateOf(codigo) }
    var fecha by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    var horas by remember { mutableStateOf("1.0") }
    var motivo by remember { mutableStateOf("") }
    var nota by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf(EstadoHorasExtras.PENDIENTE) }
    var expandEstado by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    LaunchedEffect(operarios) {
        if (selectedUsuarioId == 0L && operarios.isNotEmpty()) {
            val match = operarios.firstOrNull { it.codigo == codigo } ?: operarios.first()
            selectedUsuarioId = match.id
            selectedUsuarioCodigo = match.codigo
        }
    }

    val horasExtra by (if (selectedUsuarioId != 0L) horaExtraDao.getByUsuario(selectedUsuarioId) else flowOf(emptyList()))
        .collectAsState(initial = emptyList())

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("HORAS EXTRA", selectedUsuarioCodigo, onBack)

        Spacer(Modifier.height(Medidas.EspacioL))

        Panel {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = selectedUsuarioCodigo,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Operario") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    shape = MaterialTheme.shapes.medium,
                    colors = colorsCampo(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    operarios.forEach { u ->
                        DropdownMenuItem(
                            text = { Text(u.codigo) },
                            onClick = {
                                selectedUsuarioId = u.id
                                selectedUsuarioCodigo = u.codigo
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(Medidas.EspacioM))

            Row(horizontalArrangement = Arrangement.spacedBy(Medidas.EspacioM)) {
                Box(Modifier.weight(1f)) {
                    CampoSelector(
                        etiqueta = "FECHA",
                        valor = if (fecha.isBlank()) "Seleccionar fecha" else fecha,
                        onClick = { showDatePicker = true }
                    )
                }
                Box(Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = horas,
                        onValueChange = { horas = it },
                        label = { Text("HORAS") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = colorsCampo(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(Medidas.EspacioM))

            OutlinedTextField(
                value = motivo,
                onValueChange = { motivo = it },
                label = { Text("Motivo") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = colorsCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(Medidas.EspacioM))

            ExposedDropdownMenuBox(expanded = expandEstado, onExpandedChange = { expandEstado = !expandEstado }) {
                OutlinedTextField(
                    value = estado.name,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("ESTADO") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandEstado) },
                    shape = MaterialTheme.shapes.medium,
                    colors = colorsCampo(),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expandEstado, onDismissRequest = { expandEstado = false }) {
                    EstadoHorasExtras.values().forEach { e ->
                        DropdownMenuItem(
                            text = { Text(e.name) },
                            onClick = { estado = e; expandEstado = false }
                        )
                    }
                }
            }

            Spacer(Modifier.height(Medidas.EspacioM))

            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it },
                label = { Text("Nota") },
                shape = MaterialTheme.shapes.medium,
                colors = colorsCampo(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        BotonPrincipal("GUARDAR HORA EXTRA", enabled = selectedUsuarioId != 0L && horas.toDoubleOrNull() != null) {
            if (selectedUsuarioId != 0L) {
                scope.launch {
                    horaExtraDao.upsert(
                        HoraExtra(
                            usuarioId = selectedUsuarioId,
                            fecha = java.time.LocalDate.parse(fecha),
                            horas = horas.toDoubleOrNull() ?: 0.0,
                            motivo = motivo,
                            estado = estado,
                            nota = nota,
                            pendiente = true
                        )
                    )
                    val sync = SyncRepository(
                        DatabaseProvider.getUsuarioDao(context),
                        DatabaseProvider.getFaenaDao(context),
                        DatabaseProvider.getAsistenciaDao(context),
                        DatabaseProvider.getAlertaDao(context),
                        DatabaseProvider.getTurnoDao(context),
                        DatabaseProvider.getHoraExtraDao(context)
                    )
                    sync.sincronizar()
                }
                motivo = ""
                nota = ""
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        Text(
            text = "HORAS EXTRA REGISTRADAS",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(Medidas.EspacioS))

        if (horasExtra.isEmpty()) {
            Text(
                text = "Este operario aún no tiene horas extra",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(vertical = Medidas.EspacioM),
                textAlign = TextAlign.Center
            )
        } else {
            horasExtra.sortedByDescending { it.fecha }.forEach { h ->
                val colorEstado = when (h.estado) {
                    EstadoHorasExtras.APROBADO -> MaterialTheme.estados.cumplida
                    EstadoHorasExtras.RECHAZADO -> MaterialTheme.estados.rechazada
                    else -> MaterialTheme.estados.enRevision
                }
                Panel(Modifier.padding(bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${h.fecha} · ${h.horas} h",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = h.motivo.ifBlank { "Sin motivo" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (h.nota.isNotBlank()) {
                                Text(
                                    text = h.nota,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (h.estado == EstadoHorasExtras.PENDIENTE) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = {
                                    scope.launch {
                                        horaExtraDao.upsert(h.copy(estado = EstadoHorasExtras.APROBADO, pendiente = true))
                                    }
                                }) { Text("Aprobar") }
                                TextButton(onClick = {
                                    scope.launch {
                                        horaExtraDao.upsert(h.copy(estado = EstadoHorasExtras.RECHAZADO, pendiente = true))
                                    }
                                }) { Text("Rechazar") }
                            }
                        } else {
                            BadgeEstado(h.estado.name, colorEstado)
                        }
                        IconButton(onClick = {
                            scope.launch {
                                if (h.idRemoto == null) {
                                    horaExtraDao.delete(h)
                                } else {
                                    horaExtraDao.upsert(h.copy(eliminado = true, pendiente = true))
                                }
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Eliminar hora extra",
                                tint = MaterialTheme.estados.rechazada
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        fecha = java.time.Instant.ofEpochMilli(it)
                            .atZone(java.time.ZoneId.of("UTC"))
                            .toLocalDate()
                            .toString()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }
}

private val FORMATO_FECHA_DETALLE =
    DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.forLanguageTag("es-CL"))

private fun etiquetaAsistencia(estado: EstadoAsistencia): String = when (estado) {
    EstadoAsistencia.CUMPLIDA -> "Cumplida"
    EstadoAsistencia.ATRASADA -> "Atrasada"
    EstadoAsistencia.FALTA -> "Falta"
    EstadoAsistencia.EN_REVISION -> "En revisión"
    EstadoAsistencia.RECHAZADA -> "Rechazada"
}

@Composable
private fun colorAsistencia(estado: EstadoAsistencia): Color = when (estado) {
    EstadoAsistencia.CUMPLIDA -> MaterialTheme.estados.cumplida
    EstadoAsistencia.ATRASADA -> MaterialTheme.estados.atrasada
    EstadoAsistencia.FALTA -> MaterialTheme.estados.falta
    EstadoAsistencia.EN_REVISION -> MaterialTheme.estados.enRevision
    EstadoAsistencia.RECHAZADA -> MaterialTheme.estados.rechazada
}

@Composable
private fun ResumenAsistencia(
    etiqueta: String,
    valor: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Panel(modifier = modifier) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = color
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AdminDetalleOperarioView(codigo: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val usuarioDao = remember { DatabaseProvider.getUsuarioDao(context) }
    val asistenciaDao = remember { DatabaseProvider.getAsistenciaDao(context) }
    val faenaDao = remember { DatabaseProvider.getFaenaDao(context) }

    var usuario by remember(codigo) { mutableStateOf<Usuario?>(null) }
    var nombreFaena by remember(codigo) { mutableStateOf("") }
    var cargando by remember(codigo) { mutableStateOf(true) }

    LaunchedEffect(codigo) {
        val encontrado = usuarioDao.getByCodigo(codigo)
        usuario = encontrado
        nombreFaena = encontrado?.let { faenaDao.getByIdOnce(it.faenaId)?.nombre }.orEmpty()
        cargando = false
    }

    val asistencias by remember(usuario?.id) {
        usuario?.let { asistenciaDao.getAllByUsuario(it.id) } ?: flowOf(emptyList())
    }.collectAsState(initial = emptyList())

    val cumplidas = asistencias.count { it.estado == EstadoAsistencia.CUMPLIDA }
    val atrasadas = asistencias.count { it.estado == EstadoAsistencia.ATRASADA }
    val faltas = asistencias.count { it.estado == EstadoAsistencia.FALTA }
    val conRevision = asistencias.count {
        it.estado == EstadoAsistencia.EN_REVISION || it.estado == EstadoAsistencia.RECHAZADA
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = Medidas.PaddingPantalla,
            vertical = Medidas.EspacioM
        ),
        verticalArrangement = Arrangement.spacedBy(Medidas.EspacioM)
    ) {
        item {
            AdminHeader("DETALLE OPERARIO", codigo, onBack)
        }

        if (cargando) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(Medidas.EspacioL),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        } else if (usuario == null) {
            item {
                Panel {
                    Text(
                        text = "No existe un operario con el código $codigo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            val u = usuario!!
            item {
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(u.nombre.ifBlank { codigo }, Medidas.AvatarL)
                        Spacer(Modifier.width(Medidas.EspacioM))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = u.nombre.ifBlank { codigo },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${u.codigo} · ${u.correo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${u.rol.name} · ${nombreFaena.ifBlank { "Sin faena asignada" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BadgeEstado(
                            if (u.activo) "Activo" else "Inactivo",
                            if (u.activo) MaterialTheme.estados.cumplida else MaterialTheme.estados.falta
                        )
                    }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Medidas.EspacioS)
                ) {
                    ResumenAsistencia(
                        "CUMPLIDAS",
                        cumplidas,
                        MaterialTheme.estados.cumplida,
                        Modifier.weight(1f)
                    )
                    ResumenAsistencia(
                        "ATRASADAS",
                        atrasadas,
                        MaterialTheme.estados.atrasada,
                        Modifier.weight(1f)
                    )
                    ResumenAsistencia(
                        "FALTAS",
                        faltas,
                        MaterialTheme.estados.falta,
                        Modifier.weight(1f)
                    )
                    ResumenAsistencia(
                        "REVISIÓN",
                        conRevision,
                        MaterialTheme.estados.enRevision,
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Text(
                    text = "DÍA A DÍA",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (asistencias.isEmpty()) {
                item {
                    Panel {
                        Text(
                            text = "Este operario aún no tiene marcas registradas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(asistencias, key = { it.id }) { asistencia ->
                    val color = colorAsistencia(asistencia.estado)
                    Panel {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = asistencia.fecha.format(FORMATO_FECHA_DETALLE)
                                        .replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Entrada ${asistencia.registro ?: "--:--"} · " +
                                            "Salida ${asistencia.registroSalida ?: asistencia.finTurno ?: "--:--"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Turno ${asistencia.inicioTurno} – " +
                                            "${asistencia.finTurno ?: "--:--"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            BadgeEstado(etiquetaAsistencia(asistencia.estado), color)
                        }
                    }
                }
            }
        }
    }
}
