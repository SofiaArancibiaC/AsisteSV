package com.js.smartvolt.asiste.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.js.smartvolt.asiste.model.Asistencia
import com.js.smartvolt.asiste.ui.view.ResultadoMarca
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.data.local.AsistenciaDAO
import com.js.smartvolt.asiste.model.data.local.BalizaProvider
import com.js.smartvolt.asiste.model.data.local.EstadoBaliza
import com.js.smartvolt.asiste.model.data.local.ResultadoBaliza
import com.js.smartvolt.asiste.data.location.ResultadoUbicacion
import com.js.smartvolt.asiste.data.location.UbicacionProvider
import com.js.smartvolt.asiste.data.remote.repository.SyncRepository

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter

private const val TOLERANCIA_MINUTOS = 10L
private val FORMATO_HORA: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

data class PresenciaUi(
    val cargando: Boolean = false,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val precisionMetros: Float? = null,
    val distanciaMetros: Float? = null,
    val dentroFaena: Boolean = false,
    val simulada: Boolean = false,
    val balizaConfigurada: Boolean = false,
    val balizaDetectada: Boolean = false,
    val balizaRssi: Int? = null,
    val balizaEstado: EstadoBaliza = EstadoBaliza.NO_CONFIGURADA,
    val balizaMensaje: String? = null,
    val aviso: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenciaViewModel(
    private val dao: AsistenciaDAO,
    private val ubicacion: UbicacionProvider,
    private val alertaDao: com.js.smartvolt.asiste.model.data.local.AlertaDao? = null,
    private val baliza: BalizaProvider? = null,
    private val sync: SyncRepository? = null
) : ViewModel() {

    // ---------- Calendario ----------
    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    private val _attendances = MutableStateFlow<Map<LocalDate, Asistencia>>(emptyMap())
    val attendances: StateFlow<Map<LocalDate, Asistencia>> = _attendances.asStateFlow()

    private val _selected = MutableStateFlow<Asistencia?>(null)
    val selected: StateFlow<Asistencia?> = _selected.asStateFlow()

    // ---------- Marca con GPS ----------
    private val _presencia = MutableStateFlow(PresenciaUi())
    val presencia: StateFlow<PresenciaUi> = _presencia.asStateFlow()

    private val _resultado = MutableStateFlow<ResultadoMarca?>(null)
    val resultado: StateFlow<ResultadoMarca?> = _resultado.asStateFlow()

    private val _asistenciaHoy = MutableStateFlow<Asistencia?>(null)
    val asistenciaHoy: StateFlow<Asistencia?> = _asistenciaHoy.asStateFlow()

    private val _usuarioId = MutableStateFlow<Long?>(null)
    private var marcando = false

    init {
        viewModelScope.launch {
            _usuarioId.flatMapLatest { uid ->
                if (uid == null) {
                    flowOf(emptyMap<LocalDate, Asistencia>())
                } else {
                    _month.flatMapLatest { m ->
                        dao.getByRangeUsuario(uid, m.atDay(1), m.atEndOfMonth()).map { list ->
                            list.associateBy { it.fecha }
                        }
                    }
                }
            }.collect { _attendances.value = it }
        }
        viewModelScope.launch {
            _usuarioId.collect { uid ->
                _asistenciaHoy.value = if (uid == null) {
                    null
                } else {
                    dao.getByFechaUsuario(uid, LocalDate.now()).lastOrNull()
                }
            }
        }
    }

    /** Vincula el ViewModel con el usuario autenticado. */
    fun configurarUsuario(usuarioId: Long?) {
        if (_usuarioId.value != usuarioId) {
            _usuarioId.value = usuarioId
            _selected.value = null
            _asistenciaHoy.value = null
        }
    }

    fun setMonth(m: YearMonth) { _month.value = m }
    fun selectDate(date: LocalDate) { _selected.value = _attendances.value[date] }
    fun clearSelection() { _selected.value = null }
    fun limpiarResultado() { _resultado.value = null }

    fun actualizarPresencia(faena: Faena) {
        viewModelScope.launch {
            _presencia.value = _presencia.value.copy(cargando = true, aviso = null)
            _presencia.value = leerPresencia(faena)
        }
    }

    fun marcarEntrada(
        faena: Faena,
        fecha: LocalDate,
        inicioTurno: LocalTime,
        finTurno: LocalTime?,
        sinConexion: Boolean = false,
        codigoOperario: String
    ) {
        if (marcando) return
        marcando = true
        viewModelScope.launch {
            try {
                val usuarioId = _usuarioId.value
                if (usuarioId == null) {
                    _resultado.value = ResultadoMarca.errorSesion()
                    return@launch
                }
                val yaMarcada = dao.getByFechaUsuario(usuarioId, fecha).firstOrNull {
                    it.estado == EstadoAsistencia.CUMPLIDA || it.estado == EstadoAsistencia.ATRASADA
                }
                if (yaMarcada != null) {
                    _resultado.value = ResultadoMarca.aprobada(
                        hora = yaMarcada.registro?.format(FORMATO_HORA) ?: "--:--",
                        sinConexion = sinConexion
                    )
                    return@launch
                }

                _presencia.value = _presencia.value.copy(cargando = true, aviso = null)
                val lectura = leerPresencia(faena)
                _presencia.value = lectura

                val lat = lectura.latitud
                val lng = lectura.longitud
                val registro = LocalTime.now().withSecond(0).withNano(0)

                when {
                    lat == null || lng == null ->
                        _resultado.value = ResultadoMarca.sinUbicacion(
                            lectura.aviso ?: "No se pudo leer tu ubicación."
                        )

                    lectura.simulada -> {
                        val distancia = (lectura.distanciaMetros ?: 0f).toInt()
                        val motivo = buildString {
                            append("Ubicación simulada (mock location) detectada.")
                            if (lectura.dentroFaena) {
                                append(" El GPS simulado indica dentro de la faena.")
                            } else {
                                append(" El GPS simulado indica fuera del radio de la faena ($distancia m).")
                            }
                            lectura.precisionMetros?.let {
                                append(" Precisión reportada: ±${it.toInt()} m.")
                            }
                        }
                        guardarEnRevision(
                            usuarioId, fecha, inicioTurno, finTurno, registro, lat, lng,
                            faena, codigoOperario, motivo
                        )
                        _resultado.value = ResultadoMarca.enRevisionPorFakeGps(lectura.dentroFaena)
                    }

                    !lectura.dentroFaena -> {
                        val distancia = (lectura.distanciaMetros ?: 0f).toInt()
                        val motivo = buildString {
                            append(
                                "Fuera del radio de la faena: $distancia m de distancia " +
                                        "(máximo permitido: ${faena.radioMetros.toInt()} m)."
                            )
                            lectura.precisionMetros?.let {
                                append(" Precisión GPS: ±${it.toInt()} m.")
                            }
                        }
                        guardarEnRevision(
                            usuarioId, fecha, inicioTurno, finTurno, registro, lat, lng,
                            faena, codigoOperario, motivo
                        )
                        _resultado.value = ResultadoMarca.enRevisionFueraDeFaena(
                            distancia, faena.radioMetros.toInt()
                        )
                    }

                    faena.requiereBaliza && !lectura.balizaDetectada -> {
                        when (lectura.balizaEstado) {
                            EstadoBaliza.SIN_PERMISO,
                            EstadoBaliza.BLUETOOTH_APAGADO,
                            EstadoBaliza.NO_SOPORTADO,
                            EstadoBaliza.CONFIGURACION_INVALIDA,
                            EstadoBaliza.ERROR -> {
                                _resultado.value = ResultadoMarca.errorBaliza(
                                    lectura.balizaMensaje
                                        ?: "No se pudo validar la baliza BLE de la faena."
                                )
                                return@launch
                            }

                            else -> {
                                val motivo = when (lectura.balizaEstado) {
                                    EstadoBaliza.FUERA_DE_RANGO ->
                                        "Baliza BLE fuera de rango: RSSI " +
                                                "${lectura.balizaRssi ?: "?"} dBm " +
                                                "(mínimo ${faena.balizaRssiMin} dBm)."

                                    else ->
                                        "No se detectó la baliza BLE configurada para la faena " +
                                                "(UUID ${faena.balizaUuid})."
                                }
                                guardarEnRevision(
                                    usuarioId, fecha, inicioTurno, finTurno, registro, lat, lng,
                                    faena, codigoOperario, motivo
                                )
                                _resultado.value = ResultadoMarca.enRevisionBaliza(
                                    lectura.balizaRssi,
                                    faena.balizaRssiMin
                                )
                            }
                        }
                    }

                    else -> {
                        val atrasada = registro.isAfter(inicioTurno.plusMinutes(TOLERANCIA_MINUTOS))
                        val asistencia = nuevaAsistencia(
                            usuarioId,
                            fecha,
                            if (atrasada) EstadoAsistencia.ATRASADA else EstadoAsistencia.CUMPLIDA,
                            inicioTurno, finTurno, registro, lat, lng
                        )
                        val idLocal = dao.upsert(asistencia)
                        try {
                            sync?.subirAsistencia(asistencia.copy(id = idLocal))
                        } catch (e: Exception) {
                            // Error de conexión o sync: el dato quedará con pendiente=true
                            // y se subirá en la próxima sincronización. No afecta la marca exitosa.
                        }
                        _resultado.value = ResultadoMarca.aprobada(
                            hora = registro.format(FORMATO_HORA),
                            rssi = if (faena.requiereBaliza) lectura.balizaRssi else null,
                            sinConexion = sinConexion,
                            atrasada = atrasada
                        )
                    }
                }
                refrescarHoy(fecha)
            } finally {
                marcando = false
            }
        }
    }

    fun marcarSalida(faena: Faena, fecha: LocalDate, sinConexion: Boolean = false) {
        if (marcando) return
        marcando = true
        viewModelScope.launch {
            try {
                val usuarioId = _usuarioId.value
                if (usuarioId == null) {
                    _resultado.value = ResultadoMarca.errorSesion()
                    return@launch
                }
                val hoy = dao.getByFechaUsuario(usuarioId, fecha).lastOrNull {
                    it.estado == EstadoAsistencia.CUMPLIDA || it.estado == EstadoAsistencia.ATRASADA
                }
                if (hoy == null) {
                    _resultado.value = ResultadoMarca.sinEntrada()
                    return@launch
                }
                if (hoy.registroSalida != null) {
                    _resultado.value = ResultadoMarca.salidaRegistrada(hoy.registroSalida.format(FORMATO_HORA))
                    return@launch
                }

                _presencia.value = _presencia.value.copy(cargando = true, aviso = null)
                val lectura = leerPresencia(faena)
                _presencia.value = lectura

                if (lectura.latitud == null || lectura.longitud == null) {
                    _resultado.value = ResultadoMarca.sinUbicacion(lectura.aviso ?: "No se pudo leer tu ubicación.")
                    return@launch
                }
                if (lectura.simulada) {
                    _resultado.value = ResultadoMarca.salidaRechazadaPorFakeGps(lectura.dentroFaena)
                    return@launch
                }
                if (!lectura.dentroFaena) {
                    _resultado.value = ResultadoMarca.salidaRechazadaFueraDeFaena((lectura.distanciaMetros ?: 0f).toInt())
                    return@launch
                }
                if (faena.requiereBaliza && !lectura.balizaDetectada) {
                    val mensaje = when (lectura.balizaEstado) {
                        EstadoBaliza.SIN_PERMISO,
                        EstadoBaliza.BLUETOOTH_APAGADO,
                        EstadoBaliza.NO_SOPORTADO,
                        EstadoBaliza.CONFIGURACION_INVALIDA,
                        EstadoBaliza.ERROR ->
                            lectura.balizaMensaje
                                ?: "No se pudo validar la baliza BLE de la faena."

                        EstadoBaliza.FUERA_DE_RANGO ->
                            "La baliza BLE está fuera de rango " +
                                    "(${lectura.balizaRssi ?: "?"} dBm; " +
                                    "mínimo ${faena.balizaRssiMin} dBm)."

                        else -> "No se detectó la baliza BLE de la faena."
                    }
                    _resultado.value = ResultadoMarca.salidaRechazadaBaliza(mensaje)
                    return@launch
                }

                val salida = LocalTime.now().withSecond(0).withNano(0)
                val salidaActualizada = hoy.copy(registroSalida = salida, pendiente = true)
                val idLocal = dao.upsert(salidaActualizada)
                try {
                    sync?.subirAsistencia(salidaActualizada.copy(id = idLocal))
                } catch (e: Exception) {
                    // Error de conexión o sync: el dato quedará con pendiente=true
                }
                _resultado.value = ResultadoMarca.salidaRegistrada(
                    hora = salida.format(FORMATO_HORA),
                    rssi = if (faena.requiereBaliza) lectura.balizaRssi else null
                )
                refrescarHoy(fecha)
            } finally {
                marcando = false
            }
        }
    }

    private suspend fun guardarEnRevision(
        usuarioId: Long,
        fecha: LocalDate,
        inicioTurno: LocalTime,
        finTurno: LocalTime?,
        registro: LocalTime,
        lat: Double,
        lng: Double,
        faena: Faena,
        codigoOperario: String,
        motivo: String
    ) {
        val asistencia = nuevaAsistencia(
            usuarioId, fecha, EstadoAsistencia.EN_REVISION,
            inicioTurno, finTurno, registro, lat, lng
        )
        val asistenciaId = dao.upsert(asistencia)
        try {
            sync?.subirAsistencia(asistencia.copy(id = asistenciaId))
        } catch (e: Exception) {
            // Error de conexión o sync: el dato quedará con pendiente=true
        }
        alertaDao?.upsert(com.js.smartvolt.asiste.model.admin.Alerta(
            codigoOperario = codigoOperario,
            tipoMarca = com.js.smartvolt.asiste.model.admin.TipoMarca.ENTRADA,
            hora = registro,
            faenaId = faena.id,
            motivo = motivo,
            estado = "EN_REVISION",
            asistenciaId = asistenciaId,
            pendiente = true
        ))
    }

    private suspend fun refrescarHoy(fecha: LocalDate) {
        val usuarioId = _usuarioId.value ?: return
        _asistenciaHoy.value = dao.getByFechaUsuario(usuarioId, fecha).lastOrNull()
    }

    private fun nuevaAsistencia(
        usuarioId: Long,
        fecha: LocalDate,
        estado: EstadoAsistencia,
        inicioTurno: LocalTime,
        finTurno: LocalTime?,
        registro: LocalTime,
        lat: Double,
        lng: Double
    ) = Asistencia(
        fecha = fecha,
        estado = estado,
        inicioTurno = inicioTurno,
        finTurno = finTurno,
        registro = registro,
        latitud = lat,
        longitud = lng,
        usuarioId = usuarioId,
        pendiente = true
    )

    private suspend fun leerPresencia(faena: Faena): PresenciaUi =
        when (val r = ubicacion.obtener()) {
            is ResultadoUbicacion.Ok -> {
                val distancia = FloatArray(1)
                Location.distanceBetween(
                    r.lectura.latitud, r.lectura.longitud,
                    faena.latitud, faena.longitud,
                    distancia
                )
                val dentro = distancia[0] <= faena.radioMetros
                val avisoGps = if (dentro && r.lectura.precisionMetros > faena.radioMetros) {
                    "Tu GPS tiene baja precisión (±${r.lectura.precisionMetros.toInt()} m). Actívalo en modo preciso."
                } else null

                val lecturaBaliza = baliza?.buscar(faena) ?: ResultadoBaliza(
                    EstadoBaliza.NO_CONFIGURADA,
                    mensaje = "La faena no tiene una baliza BLE configurada."
                )
                val avisoBaliza = when (lecturaBaliza.estado) {
                    EstadoBaliza.SIN_PERMISO ->
                        "Concede el permiso de Dispositivos cercanos para validar la baliza BLE."

                    EstadoBaliza.BLUETOOTH_APAGADO ->
                        "Activa Bluetooth para validar la baliza BLE."

                    EstadoBaliza.NO_SOPORTADO ->
                        "Este teléfono no soporta Bluetooth LE."

                    EstadoBaliza.CONFIGURACION_INVALIDA ->
                        "La baliza BLE configurada no es válida."

                    EstadoBaliza.NO_DETECTADA ->
                        "No se detectó la baliza BLE. Puedes marcar y quedará en revisión."

                    EstadoBaliza.FUERA_DE_RANGO ->
                        "Baliza BLE fuera de rango (${lecturaBaliza.rssi ?: "?"} dBm). " +
                                "Puedes marcar y quedará en revisión."

                    EstadoBaliza.ERROR -> lecturaBaliza.mensaje
                    else -> null
                }

                PresenciaUi(
                    latitud = r.lectura.latitud,
                    longitud = r.lectura.longitud,
                    precisionMetros = r.lectura.precisionMetros,
                    distanciaMetros = distancia[0],
                    dentroFaena = dentro,
                    simulada = r.lectura.simulada,
                    balizaConfigurada = faena.requiereBaliza,
                    balizaDetectada = lecturaBaliza.valida,
                    balizaRssi = lecturaBaliza.rssi,
                    balizaEstado = lecturaBaliza.estado,
                    balizaMensaje = lecturaBaliza.mensaje,
                    aviso = avisoGps ?: avisoBaliza
                )
            }
            ResultadoUbicacion.SinPermiso ->
                PresenciaUi(aviso = "Necesitas el permiso de ubicación precisa para marcar.")
            ResultadoUbicacion.GpsApagado ->
                PresenciaUi(aviso = "Activa el GPS del teléfono e intenta de nuevo.")
            is ResultadoUbicacion.Error ->
                PresenciaUi(aviso = r.mensaje)
        }
}

class AsistenciaViewModelFactory(
    private val dao: AsistenciaDAO,
    private val ubicacion: UbicacionProvider,
    private val alertaDao: com.js.smartvolt.asiste.model.data.local.AlertaDao? = null,
    private val baliza: BalizaProvider? = null,
    private val sync: SyncRepository? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AsistenciaViewModel(dao, ubicacion, alertaDao, baliza, sync) as T
    }
}
