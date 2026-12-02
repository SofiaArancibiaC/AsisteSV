package com.js.smartvolt.asiste.ui.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.js.smartvolt.asiste.ui.theme.AsisteSVTheme
import com.js.smartvolt.asiste.ui.theme.DegradadoMarca
import com.js.smartvolt.asiste.ui.theme.FondoArriba
import com.js.smartvolt.asiste.ui.theme.LocalEstadoColors
import com.js.smartvolt.asiste.ui.theme.degradadoFondo
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val LOCALE_ES: Locale = Locale.forLanguageTag("es-CL")

data class ValidacionPresencia(
    val gpsDentroFaena: Boolean,
    val balizaDetectada: Boolean,
    val rssiDbm: Int? = null,
    val balizaEstadoTexto: String? = null,
)

@Composable
fun InicioView(
    codigoOperario: String,
    nombreFaena: String,
    fecha: LocalDate,
    inicioTurno: LocalTime?,
    finTurno: LocalTime?,
    turnoAsignado: Boolean = true,
    frente: String,
    validacion: ValidacionPresencia,
    sinConexion: Boolean,
    onMarcarEntrada: () -> Unit,
    onMarcarSalida: () -> Unit = {},
    entradaHecha: Boolean = false,
    salidaHecha: Boolean = false,
    horaEntrada: String? = null,
    horaSalida: String? = null,
    onVerCalendario: () -> Unit = {},
    aviso: String? = null,
    cargando: Boolean = false,
    mapa: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme

    var confirmarSalida by remember { mutableStateOf(false) }
    var accionCargando by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(cargando) {
        if (!cargando) accionCargando = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.degradadoFondo)
            .navigationBarsPadding()
    ) {
        // ---------- Cabecera ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Text(
                text = "ASISTENCIA OBRA",
                style = MaterialTheme.typography.titleLarge,
                color = cs.onBackground
            )
            Text(
                text = "$codigoOperario · $nombreFaena",
                style = MaterialTheme.typography.bodyMedium,
                color = cs.onSurfaceVariant
            )
        }

        // Línea de marca
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(DegradadoMarca)
        )

        // ---------- Contenido ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaTurno(
                fecha = fecha,
                inicio = inicioTurno,
                fin = finTurno,
                frente = frente
            )

            TarjetaValidacion(validacion)

            // Aviso de GPS / permisos
            if (aviso != null) {
                Text(
                    text = aviso,
                    style = MaterialTheme.typography.bodySmall,
                    color = cs.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (sinConexion) {
                Etiqueta(
                    texto = "Sin conexión · se guardará en el teléfono",
                    fondo = cs.surfaceVariant,
                    contenido = cs.onSurfaceVariant
                )
            }

            TextButton(
                onClick = onVerCalendario,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "VER CALENDARIO",
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onBackground
                )
            }

            // El mapa ocupa el espacio libre; si no hay mapa, queda el espacio vacío de antes
            if (mapa != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                ) {
                    mapa()
                }
            } else {
                Spacer(Modifier.weight(1f))
            }

            // Botones de entrada y salida
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BotonMarca(
                    titulo = "ENTRADA",
                    detalle = when {
                        !turnoAsignado -> "Sin turno asignado"
                        entradaHecha -> "Registrada ${horaEntrada ?: ""}".trim()
                        else -> "Marcar ingreso"
                    },
                    habilitado = turnoAsignado && !entradaHecha && !salidaHecha,
                    cargando = accionCargando == "entrada" && cargando,
                    destacado = !entradaHecha,
                    onClick = {
                        accionCargando = "entrada"
                        onMarcarEntrada()
                    },
                    modifier = Modifier.weight(1f)
                )

                BotonMarca(
                    titulo = "SALIDA",
                    detalle = when {
                        salidaHecha -> "Registrada ${horaSalida ?: ""}".trim()
                        entradaHecha -> "Marcar egreso"
                        else -> "Requiere entrada"
                    },
                    habilitado = entradaHecha && !salidaHecha,
                    cargando = accionCargando == "salida" && cargando,
                    destacado = entradaHecha && !salidaHecha,
                    onClick = { confirmarSalida = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (confirmarSalida) {
        AlertDialog(
            onDismissRequest = { confirmarSalida = false },
            title = { Text("Confirmar salida") },
            text = {
                Text(
                    "¿Registrar tu salida ahora? Se cerrará tu jornada de hoy " +
                            "y no podrás deshacerlo desde la app."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarSalida = false
                        accionCargando = "salida"
                        onMarcarSalida()
                    }
                ) {
                    Text("Sí, marcar salida")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarSalida = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// ============================================================
// Componentes privados
// ============================================================

@Composable
private fun BotonMarca(
    titulo: String,
    detalle: String,
    habilitado: Boolean,
    cargando: Boolean,
    destacado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    val fondo: androidx.compose.ui.graphics.Brush = when {
        !habilitado || cargando -> SolidColor(cs.surfaceVariant)
        destacado -> DegradadoMarca
        else -> SolidColor(cs.primaryContainer)
    }
    val colorTexto = when {
        !habilitado || cargando -> cs.onSurfaceVariant
        destacado -> FondoArriba
        else -> cs.onPrimaryContainer
    }

    Box(
        modifier = modifier
            .height(76.dp)
            .clip(MaterialTheme.shapes.large)
            .background(fondo)
            .clickable(enabled = habilitado && !cargando) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                color = colorTexto
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (cargando) "LEYENDO GPS..." else detalle,
                style = MaterialTheme.typography.labelSmall,
                color = colorTexto.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun TarjetaTurno(
    fecha: LocalDate,
    inicio: LocalTime?,
    fin: LocalTime?,
    frente: String
) {
    val cs = MaterialTheme.colorScheme
    val hora = DateTimeFormatter.ofPattern("HH:mm")
    val prefijo = if (fecha == LocalDate.now()) "HOY · " else ""
    val fechaTexto = prefijo + fecha
        .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", LOCALE_ES))
        .uppercase(LOCALE_ES)

    TarjetaConBorde {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = fechaTexto,
                style = MaterialTheme.typography.labelMedium,
                color = cs.onSurfaceVariant
            )
            Text(
                text = if (inicio == null) {
                    "SIN TURNO ASIGNADO"
                } else {
                    "${inicio.format(hora)} – ${fin?.format(hora) ?: "--:--"}"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = cs.onSurface
            )
            Etiqueta(
                texto = "TURNO PROGRAMADO · $frente",
                fondo = cs.primaryContainer,
                contenido = cs.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun TarjetaValidacion(v: ValidacionPresencia) {
    val cs = MaterialTheme.colorScheme
    val baliza = (v.balizaEstadoTexto ?: if (v.balizaDetectada) {
        "✓ ${v.rssiDbm ?: "--"} dBm"
    } else {
        "✕ NO DETECTADA"
    }) to v.balizaDetectada

    TarjetaConBorde {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "VALIDACIÓN DE PRESENCIA",
                style = MaterialTheme.typography.titleMedium,
                color = cs.onSurface
            )

            FilaValidacion(
                etiqueta = "GPS dentro de la faena",
                resultado = if (v.gpsDentroFaena) "✓ SÍ" else "✕ NO",
                correcto = v.gpsDentroFaena
            )
            HorizontalDivider(color = cs.outline)
            FilaValidacion(
                etiqueta = "Baliza BLE de la faena",
                resultado = baliza.first,
                correcto = baliza.second
            )
            HorizontalDivider(color = cs.outline)
        }
    }
}

@Composable
private fun FilaValidacion(etiqueta: String, resultado: String, correcto: Boolean) {
    val estados = LocalEstadoColors.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Etiqueta(
            texto = resultado,
            fondo = if (correcto) estados.cumplida else estados.falta,
            contenido = estados.sobreEstado
        )
    }
}


@Composable
private fun TarjetaConBorde(contenido: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.5.dp, cs.outline),
        colors = CardDefaults.outlinedCardColors(
            containerColor = cs.surface,
            contentColor = cs.onSurface
        )
    ) {
        contenido()
    }
}


@Composable
private fun Etiqueta(texto: String, fondo: Color, contenido: Color) {
    Surface(
        color = fondo,
        contentColor = contenido,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = texto,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

// ============================================================
// Previews
// ============================================================

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun InicioScreenPreview() {
    AsisteSVTheme(darkTheme = true) {
        InicioView(
            codigoOperario = "OP-014",
            nombreFaena = "Faena Ruta 5 Norte",
            fecha = LocalDate.now(),
            inicioTurno = LocalTime.of(8, 0),
            finTurno = LocalTime.of(18, 0),
            frente = "Frente 2",
            validacion = ValidacionPresencia(
                gpsDentroFaena = true,
                balizaDetectada = true,
                rssiDbm = -62,
            ),
            sinConexion = true,
            onMarcarEntrada = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun InicioScreenClaroPreview() {
    AsisteSVTheme(darkTheme = false) {
        InicioView(
            codigoOperario = "OP-014",
            nombreFaena = "Faena Ruta 5 Norte",
            fecha = LocalDate.now(),
            inicioTurno = LocalTime.of(8, 0),
            finTurno = LocalTime.of(18, 0),
            frente = "Frente 2",
            validacion = ValidacionPresencia(
                gpsDentroFaena = true,
                balizaDetectada = false,
            ),
            sinConexion = true,
            onMarcarEntrada = {}
        )
    }
}
