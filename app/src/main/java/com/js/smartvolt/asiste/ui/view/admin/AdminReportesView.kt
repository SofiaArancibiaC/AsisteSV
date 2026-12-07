package com.js.smartvolt.asiste.ui.view.admin

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.admin.Rol
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.ui.components.*
import com.js.smartvolt.asiste.ui.theme.Medidas
import com.js.smartvolt.asiste.ui.theme.estados
import com.js.smartvolt.asiste.ui.theme.tenue
import java.io.ByteArrayOutputStream
import java.time.YearMonth

// ---------------------------------------------------------------
// Modelo de la fila del reporte
// ---------------------------------------------------------------
private data class ResumenOperario(
    val codigo: String,
    val horas: Double,
    val extras: Double,
    val atrasos: Int,
    val faltas: Int,
    val registros: Int
)

internal fun Double.formatoHoras(): String =
    if (this % 1.0 == 0.0) toInt().toString() else "%.1f".format(this)

// ---------------------------------------------------------------
// Pantalla
// ---------------------------------------------------------------
@Composable
fun AdminReportesView(onOpenOperario: (String) -> Unit) {
    val context = LocalContext.current
    val usuarioDao = DatabaseProvider.getUsuarioDao(context)
    val asistenciaDao = DatabaseProvider.getAsistenciaDao(context)
    val horaExtraDao = DatabaseProvider.getHoraExtraDao(context)
    val faenaDao = DatabaseProvider.getFaenaDao(context)
    val faenas by faenaDao.getAll().collectAsState(initial = emptyList())
    val usuarios by usuarioDao.getByRol(Rol.OPERARIO).collectAsState(initial = emptyList())

    var faenaSeleccionada by remember { mutableStateOf<Long?>(null) } // null = todas
    var mesSeleccionado by remember { mutableStateOf(java.time.YearMonth.now()) }
    var expandFaena by remember { mutableStateOf(false) }
    var expandMes by remember { mutableStateOf(false) }
    var pdfPendiente by remember { mutableStateOf<ByteArray?>(null) }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val bytes = pdfPendiente
        pdfPendiente = null
        if (uri == null || bytes == null) return@rememberLauncherForActivityResult

        runCatching {
            context.contentResolver.openOutputStream(uri)?.use { salida ->
                salida.write(bytes)
            } ?: error("No se pudo abrir el archivo de destino")
        }.onSuccess {
            Toast.makeText(context, "Reporte PDF guardado.", Toast.LENGTH_LONG).show()
        }.onFailure { e ->
            Toast.makeText(
                context,
                "No se pudo guardar el PDF: ${e.message ?: "error desconocido"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val usuariosFiltrados = if (faenaSeleccionada == null) usuarios else usuarios.filter { it.faenaId == faenaSeleccionada }

    val resumenes = usuariosFiltrados.map { u ->
        key(u.id) {
            val asistencias by asistenciaDao.getByUsuario(u.id).collectAsState(initial = emptyList())
            val horasExtra by horaExtraDao.getByUsuario(u.id).collectAsState(initial = emptyList())

            val asistMes = asistencias.filter { java.time.YearMonth.from(it.fecha) == mesSeleccionado }
            val extrasMes = horasExtra.filter { java.time.YearMonth.from(it.fecha) == mesSeleccionado && it.estado.name == "APROBADO" }

            val cumplidas = asistMes.count { it.estado == EstadoAsistencia.CUMPLIDA }
            val atrasos = asistMes.count { it.estado == EstadoAsistencia.ATRASADA }
            val faltas = asistMes.count { it.estado == EstadoAsistencia.FALTA }
            val extras = extrasMes.sumOf { it.horas.toDouble() }
            val horasTrabajadas = asistMes
                .filter {
                    it.estado == EstadoAsistencia.CUMPLIDA ||
                        it.estado == EstadoAsistencia.ATRASADA
                }
                .sumOf { a ->
                    val inicio = a.registro ?: a.inicioTurno
                    val fin = a.registroSalida ?: a.finTurno
                    val bruto = if (fin == null) 0L
                    else java.time.Duration.between(inicio, fin).toMinutes()
                    val minutos = if (bruto < 0) bruto + 24 * 60 else bruto
                    minutos / 60.0
                }

            ResumenOperario(
                codigo = u.codigo,
                horas = horasTrabajadas,
                extras = extras,
                atrasos = atrasos,
                faltas = faltas,
                registros = cumplidas + atrasos + faltas
            )
        }
    }
    // Un resumen por operario (cada uno lee sus propios datos)
    val totalHoras = resumenes.sumOf { it.horas }
    val totalExtras = resumenes.sumOf { it.extras }
    val totalAtrasos = resumenes.sumOf { it.atrasos }
    val totalFaltas = resumenes.sumOf { it.faltas }
    val totalRegistros = resumenes.sumOf { it.registros }
    val ausentismo = if (totalRegistros == 0) 0f else totalFaltas.toFloat() / totalRegistros

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Medidas.PaddingPantalla, vertical = Medidas.EspacioM)
    ) {
        AdminHeader("REPORTE DE HORAS", "Remuneraciones y ausentismo")

        Spacer(Modifier.height(Medidas.EspacioM))

        Row(horizontalArrangement = Arrangement.spacedBy(Medidas.EspacioS)) {
            Box {
                SelectorChip(if (faenaSeleccionada == null) "Todas las faenas" else faenas.firstOrNull { it.id == faenaSeleccionada }?.nombre ?: "Faena", onClick = { expandFaena = true })
                DropdownMenu(expanded = expandFaena, onDismissRequest = { expandFaena = false }) {
                    DropdownMenuItem(text = { Text("Todas las faenas") }, onClick = { faenaSeleccionada = null; expandFaena = false })
                    faenas.forEach { f ->
                        DropdownMenuItem(text = { Text(f.nombre) }, onClick = { faenaSeleccionada = f.id; expandFaena = false })
                    }
                }
                // click area
            }
            Box {
                SelectorChip(mesSeleccionado.toString(), onClick = { expandMes = true })
                DropdownMenu(expanded = expandMes, onDismissRequest = { expandMes = false }) {
                    (0..5).map { mesSeleccionado.minusMonths(it.toLong()) }.forEach { m ->
                        DropdownMenuItem(text = { Text(m.toString()) }, onClick = { mesSeleccionado = m; expandMes = false })
                    }
                }
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        // Resumen general
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Medidas.EspacioS)
        ) {
            StatTile("HORAS", totalHoras.formatoHoras(), MaterialTheme.estados.cumplida, Modifier.weight(1f))
            StatTile("EXTRA", totalExtras.formatoHoras(), MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            StatTile("ATRASOS", totalAtrasos.toString(), MaterialTheme.estados.atrasada, Modifier.weight(1f))
            StatTile("FALTAS", totalFaltas.toString(), MaterialTheme.estados.falta, Modifier.weight(1f))
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        // Tabla por operario
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(Medidas.BordeCard, MaterialTheme.colorScheme.outline)
        ) {
            Column(Modifier.padding(vertical = Medidas.EspacioS)) {
                FilaEncabezado()
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                if (resumenes.isEmpty()) {
                    Text(
                        text = "No hay operarios registrados",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(Medidas.PaddingCard),
                        textAlign = TextAlign.Center
                    )
                } else {
                    resumenes.forEachIndexed { index, r ->
                        FilaOperario(r, onClick = { onOpenOperario(r.codigo) })
                        if (index < resumenes.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = Medidas.PaddingCard),
                                color = MaterialTheme.colorScheme.outline.tenue(0.5f)
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                FilaTotal(totalHoras, totalExtras, totalAtrasos, totalFaltas)
            }
        }

        Spacer(Modifier.height(Medidas.EspacioL))

        // Ausentismo
        AusentismoCard(ausentismo)

        Spacer(Modifier.height(Medidas.EspacioL))

        Button(
            onClick = {
                val nombreFaena = faenaSeleccionada
                    ?.let { id -> faenas.firstOrNull { it.id == id }?.nombre }
                    ?: "Todas las faenas"
                val bytes = runCatching {
                    generarReportePdf(
                        nombreFaena = nombreFaena,
                        mes = mesSeleccionado,
                        resumenes = resumenes,
                        totalHoras = totalHoras,
                        totalExtras = totalExtras,
                        totalAtrasos = totalAtrasos,
                        totalFaltas = totalFaltas,
                        ausentismo = ausentismo
                    )
                }.getOrElse { e ->
                    Toast.makeText(
                        context,
                        "No se pudo generar el PDF: ${e.message ?: "error desconocido"}",
                        Toast.LENGTH_LONG
                    ).show()
                    null
                }
                if (bytes != null) {
                    pdfPendiente = bytes
                    pdfLauncher.launch(
                        "reporte_${mesSeleccionado}_${nombreFaena.slugArchivo()}.pdf"
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(Medidas.AlturaBoton),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("EXPORTAR REPORTE PDF", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ---------------------------------------------------------------
// Componentes
// ---------------------------------------------------------------
@Composable
internal fun SelectorChip(texto: String, onClick: () -> Unit = {}) {
    AssistChip(
        onClick = onClick,        label = { Text(texto) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.surface,
            labelColor = MaterialTheme.colorScheme.onSurface,
            trailingIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        border = AssistChipDefaults.assistChipBorder(
            enabled = true,
            borderColor = MaterialTheme.colorScheme.outline
        )
    )
}

@Composable
internal fun StatTile(
    etiqueta: String,
    valor: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = color.tenue()),
        border = BorderStroke(Medidas.BordeCard, color.tenue(0.4f))
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = Medidas.EspacioM, horizontal = Medidas.EspacioS),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                color = color,
                maxLines = 1
            )
            Spacer(Modifier.height(Medidas.EspacioXS))
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FilaEncabezado() {
    val estilo = MaterialTheme.typography.labelSmall
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Medidas.PaddingCard, vertical = Medidas.EspacioS)
    ) {
        Text("OPERARIO", Modifier.weight(1.4f), style = estilo, color = color)
        Text("HORAS", Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
        Text("EXTRA", Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
        Text("ATRASOS", Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
        Text("FALTAS", Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
    }
}

@Composable
private fun FilaOperario(r: ResumenOperario, onClick: () -> Unit) {
    val apagado = MaterialTheme.colorScheme.onSurfaceVariant
    val estilo = MaterialTheme.typography.bodyMedium

    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Medidas.PaddingCard, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = r.codigo,
            modifier = Modifier.weight(1.4f),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = r.horas.formatoHoras(),
            modifier = Modifier.weight(1f),
            style = estilo,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
        Text(
            text = r.extras.formatoHoras(),
            modifier = Modifier.weight(1f),
            style = estilo,
            color = if (r.extras > 0) MaterialTheme.colorScheme.primary else apagado,
            textAlign = TextAlign.End
        )
        Text(
            text = r.atrasos.toString(),
            modifier = Modifier.weight(1f),
            style = estilo,
            fontWeight = if (r.atrasos > 0) FontWeight.Bold else FontWeight.Normal,
            color = if (r.atrasos > 0) MaterialTheme.estados.atrasada else apagado,
            textAlign = TextAlign.End
        )
        Text(
            text = r.faltas.toString(),
            modifier = Modifier.weight(1f),
            style = estilo,
            fontWeight = if (r.faltas > 0) FontWeight.Bold else FontWeight.Normal,
            color = if (r.faltas > 0) MaterialTheme.estados.falta else apagado,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun FilaTotal(horas: Double, extras: Double, atrasos: Int, faltas: Int) {
    val estilo = MaterialTheme.typography.labelLarge
    val color = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = Medidas.PaddingCard, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("TOTAL", Modifier.weight(1.4f), style = estilo, color = color)
        Text(horas.formatoHoras(), Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
        Text(extras.formatoHoras(), Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
        Text(atrasos.toString(), Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
        Text(faltas.toString(), Modifier.weight(1f), style = estilo, color = color, textAlign = TextAlign.End)
    }
}

@Composable
internal fun AusentismoCard(ausentismo: Float) {
    val color = MaterialTheme.estados.falta

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(Medidas.BordeCard, MaterialTheme.colorScheme.outline)
    ) {
        Column(Modifier.padding(Medidas.PaddingCard)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AUSENTISMO DEL PERÍODO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "%.1f%%".format(ausentismo * 100),
                    style = MaterialTheme.typography.titleLarge,
                    color = color
                )
            }
            Spacer(Modifier.height(Medidas.EspacioM))
            LinearProgressIndicator(
                progress = { ausentismo },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = color,
                trackColor = MaterialTheme.colorScheme.outline,
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

private fun String.slugArchivo(): String =
    lowercase()
        .replace(Regex("[^a-z0-9]+"), "_")
        .trim('_')
        .ifBlank { "faena" }

/**
 * Genera un PDF A4 con el resumen del período. No depende de librerías externas:
 * usa PdfDocument del propio Android y escribe el archivo desde el selector del sistema.
 */
private fun generarReportePdf(
    nombreFaena: String,
    mes: YearMonth,
    resumenes: List<ResumenOperario>,
    totalHoras: Double,
    totalExtras: Double,
    totalAtrasos: Int,
    totalFaltas: Int,
    ausentismo: Float
): ByteArray {
    val documento = PdfDocument()
    val ancho = 595
    val alto = 842
    val margen = 40f

    val azul = android.graphics.Color.rgb(15, 39, 66)
    val amarillo = android.graphics.Color.rgb(255, 193, 7)
    val gris = android.graphics.Color.rgb(95, 105, 120)
    val grisClaro = android.graphics.Color.rgb(238, 241, 245)
    val blanco = android.graphics.Color.WHITE
    val verde = android.graphics.Color.rgb(46, 125, 50)
    val rojo = android.graphics.Color.rgb(198, 40, 40)

    fun pincel(
        tamano: Float,
        color: Int,
        negrita: Boolean = false,
        alineacion: Paint.Align = Paint.Align.LEFT
    ): Paint = Paint().apply {
        isAntiAlias = true
        textSize = tamano
        this.color = color
        textAlign = alineacion
        typeface = Typeface.create(
            "sans-serif",
            if (negrita) Typeface.BOLD else Typeface.NORMAL
        )
    }

    var pagina: PdfDocument.Page? = null
    var canvas: Canvas? = null
    var y = 0f
    var numeroPagina = 0

    fun texto(
        valor: String,
        x: Float,
        yTexto: Float,
        tamano: Float,
        color: Int,
        negrita: Boolean = false,
        alineacion: Paint.Align = Paint.Align.LEFT
    ) {
        canvas?.drawText(valor, x, yTexto, pincel(tamano, color, negrita, alineacion))
    }

    fun cerrarPagina() {
        val actual = pagina ?: return
        actual.canvas.drawText(
            "AsisteSV · Reporte generado el " +
                    java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")),
            margen,
            alto - 22f,
            pincel(8f, gris)
        )
        documento.finishPage(actual)
        pagina = null
        canvas = null
    }

    fun empezarPagina() {
        numeroPagina += 1
        val nueva = documento.startPage(
            PdfDocument.PageInfo.Builder(ancho, alto, numeroPagina).create()
        )
        pagina = nueva
        canvas = nueva.canvas
        nueva.canvas.drawColor(blanco)
        nueva.canvas.drawRect(0f, 0f, ancho.toFloat(), 64f, pincel(1f, azul).apply {
            style = Paint.Style.FILL
        })
        texto("ASISTESV", margen, 29f, 18f, blanco, true)
        texto("Reporte de horas y asistencia", margen, 47f, 9.5f, amarillo)
        texto("Página $numeroPagina", ancho - margen, 35f, 9f, blanco, false, Paint.Align.RIGHT)
        y = 88f
    }

    fun nuevaPagina() {
        cerrarPagina()
        empezarPagina()
    }

    fun asegurarEspacio(espacio: Float) {
        if (y + espacio > alto - 50f) nuevaPagina()
    }

    fun encabezadoTabla() {
        val c = canvas ?: return
        c.drawRect(margen, y, ancho - margen, y + 24f, pincel(1f, grisClaro).apply {
            style = Paint.Style.FILL
        })
        texto("OPERARIO", margen + 10f, y + 16f, 8.5f, azul, true)
        texto("HORAS", 300f, y + 16f, 8.5f, azul, true, Paint.Align.RIGHT)
        texto("EXTRA", 365f, y + 16f, 8.5f, azul, true, Paint.Align.RIGHT)
        texto("ATRASOS", 438f, y + 16f, 8.5f, azul, true, Paint.Align.RIGHT)
        texto("FALTAS", ancho - margen - 10f, y + 16f, 8.5f, azul, true, Paint.Align.RIGHT)
        y += 24f
    }

    fun fila(
        codigo: String,
        horas: String,
        extras: String,
        atrasos: String,
        faltas: String,
        destacada: Boolean = false
    ) {
        asegurarEspacio(22f)
        if (y == 88f) encabezadoTabla()
        val colorTexto = if (destacada) azul else android.graphics.Color.rgb(35, 39, 45)
        val tamano = if (destacada) 9.5f else 8.8f
        texto(codigo, margen + 10f, y + 15f, tamano, colorTexto, destacada)
        texto(horas, 300f, y + 15f, tamano, colorTexto, destacada, Paint.Align.RIGHT)
        texto(extras, 365f, y + 15f, tamano, colorTexto, destacada, Paint.Align.RIGHT)
        texto(atrasos, 438f, y + 15f, tamano, colorTexto, destacada, Paint.Align.RIGHT)
        texto(faltas, ancho - margen - 10f, y + 15f, tamano, colorTexto, destacada, Paint.Align.RIGHT)
        y += 20f
        canvas?.drawLine(
            margen,
            y,
            ancho - margen,
            y,
            pincel(0.5f, grisClaro)
        )
    }

    empezarPagina()

    texto("REPORTE DE HORAS", margen, y + 12f, 20f, azul, true)
    y += 20f
    texto("Período: $mes", margen, y + 10f, 10f, gris)
    texto("Faena: $nombreFaena", margen, y + 24f, 10f, gris)
    y += 38f

    val anchoTile = (ancho - 2 * margen - 3 * 8f) / 4f
    val tiles = listOf(
        Triple("HORAS", totalHoras.formatoHoras(), azul),
        Triple("EXTRA", totalExtras.formatoHoras(), android.graphics.Color.rgb(230, 145, 0)),
        Triple("ATRASOS", totalAtrasos.toString(), android.graphics.Color.rgb(239, 108, 0)),
        Triple("FALTAS", totalFaltas.toString(), rojo)
    )
    tiles.forEachIndexed { indice, (etiqueta, valor, color) ->
        val x = margen + indice * (anchoTile + 8f)
        canvas?.drawRoundRect(
            RectF(x, y, x + anchoTile, y + 48f),
            6f,
            6f,
            pincel(1f, grisClaro).apply { style = Paint.Style.FILL }
        )
        texto(valor, x + 9f, y + 23f, 15f, color, true)
        texto(etiqueta, x + 9f, y + 38f, 7.5f, gris)
    }
    y += 62f

    texto(
        "Ausentismo del período: ${"%.1f".format(ausentismo * 100)}%",
        margen,
        y,
        10f,
        if (ausentismo > 0.05f) rojo else verde,
        true
    )
    y += 24f

    encabezadoTabla()

    if (resumenes.isEmpty()) {
        asegurarEspacio(30f)
        texto(
            "No hay operarios para los filtros seleccionados.",
            margen + 10f,
            y + 18f,
            10f,
            gris
        )
        y += 34f
    } else {
        resumenes.forEach { r ->
            fila(
                codigo = r.codigo,
                horas = r.horas.formatoHoras(),
                extras = r.extras.formatoHoras(),
                atrasos = r.atrasos.toString(),
                faltas = r.faltas.toString()
            )
        }
    }

    if (y + 30f > alto - 50f) {
        nuevaPagina()
        encabezadoTabla()
    }
    canvas?.drawLine(margen, y, ancho - margen, y, pincel(1.2f, azul))
    fila(
        codigo = "TOTAL",
        horas = totalHoras.formatoHoras(),
        extras = totalExtras.formatoHoras(),
        atrasos = totalAtrasos.toString(),
        faltas = totalFaltas.toString(),
        destacada = true
    )

    cerrarPagina()

    return try {
        val salida = ByteArrayOutputStream()
        documento.writeTo(salida)
        salida.toByteArray()
    } finally {
        documento.close()
    }
}
