package com.js.smartvolt.asiste.data.remote.mapper

import com.js.smartvolt.asiste.data.remote.dto.*
import com.js.smartvolt.asiste.model.Asistencia
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.admin.*
import java.time.LocalDate
import java.time.LocalTime

// ---------------------------------------------------------------------------
// Backend -> Room
// `idLocal` permite conservar el id local estable de una fila ya existente,
// mientras `idRemoto` guarda el id de PostgreSQL. Así las claves foráneas de
// Room nunca cambian y no dependemos de ON UPDATE CASCADE.
// ---------------------------------------------------------------------------

fun FaenaDto.toEntity(idLocal: Long = 0): Faena = Faena(
    id = idLocal,
    idRemoto = id,
    nombre = nombre,
    frente = frente,
    presentes = presentes,
    total = total,
    latitud = latitud,
    longitud = longitud,
    radioMetros = radioMetros,
    balizaUuid = balizaUuid,
    balizaMajor = balizaMajor,
    balizaMinor = balizaMinor,
    balizaRssiMin = balizaRssiMin
)

fun UsuarioDto.toEntity(
    passwordHashLocal: String = "",
    respuestaSeguridadHashLocal: String = "",
    idLocal: Long = 0
): Usuario = Usuario(
    id = idLocal,
    idRemoto = id,
    correo = correo,
    nombre = nombre,
    passwordHash = passwordHashLocal,
    codigo = codigo,
    rol = Rol.valueOf(rol),
    faenaId = faenaId,
    activo = activo,
    preguntaSeguridad = preguntaSeguridad,
    respuestaSeguridadHash = respuestaSeguridadHashLocal
)

fun AsistenciaDto.toEntity(
    idLocal: Long = 0,
    usuarioIdLocal: Long? = usuarioId
): Asistencia = Asistencia(
    id = idLocal,
    idRemoto = id,
    fecha = LocalDate.parse(fecha),
    estado = EstadoAsistencia.valueOf(estado),
    inicioTurno = LocalTime.parse(inicioTurno),
    finTurno = finTurno?.let(LocalTime::parse),
    registroSalida = registroSalida?.let(LocalTime::parse),
    latitud = latitud,
    longitud = longitud,
    registro = registro?.let(LocalTime::parse),
    usuarioId = usuarioIdLocal
)

fun AlertaDto.toEntity(
    idLocal: Long = 0,
    faenaIdLocal: Long = faenaId,
    asistenciaIdLocal: Long? = asistenciaId
): Alerta = Alerta(
    id = idLocal,
    idRemoto = id,
    codigoOperario = codigoOperario,
    tipoMarca = TipoMarca.valueOf(tipoMarca),
    hora = LocalTime.parse(hora),
    faenaId = faenaIdLocal,
    motivo = motivo,
    estado = estado,
    asistenciaId = asistenciaIdLocal
)

fun TurnoDto.toEntity(
    idLocal: Long = 0,
    usuarioIdLocal: Long = usuarioId
): Turno = Turno(
    id = idLocal,
    idRemoto = id,
    usuarioId = usuarioIdLocal,
    dia = LocalDate.parse(dia),
    activo = activo,
    horario = LocalTime.parse(horario),
    horarioFin = horarioFin?.let(LocalTime::parse)
)

fun HoraExtraDto.toEntity(
    idLocal: Long = 0,
    usuarioIdLocal: Long = usuarioId
): HoraExtra = HoraExtra(
    id = idLocal,
    idRemoto = id,
    usuarioId = usuarioIdLocal,
    fecha = LocalDate.parse(fecha),
    horas = horas,
    motivo = motivo,
    estado = EstadoHorasExtras.valueOf(estado),
    nota = nota
)

// ---------------------------------------------------------------------------
// Room -> Backend
// Los ids de las claves foráneas deben ser los ids de PostgreSQL (idRemoto).
// ---------------------------------------------------------------------------

fun Faena.toRequest(): FaenaRequestDto = FaenaRequestDto(
    nombre = nombre,
    frente = frente,
    latitud = latitud,
    longitud = longitud,
    radioMetros = radioMetros,
    balizaUuid = balizaUuid,
    balizaMajor = balizaMajor,
    balizaMinor = balizaMinor,
    balizaRssiMin = balizaRssiMin
)

fun Usuario.toRequest(faenaIdRemoto: Long = faenaId): UsuarioRequestDto = UsuarioRequestDto(
    correo = correo,
    nombre = nombre,
    passwordHash = passwordHash,
    codigo = codigo,
    rol = rol.name,
    faenaId = faenaIdRemoto,
    activo = activo,
    preguntaSeguridad = preguntaSeguridad,
    respuestaSeguridadHash = respuestaSeguridadHash
)

fun Asistencia.toRequest(usuarioIdRemoto: Long? = usuarioId): AsistenciaRequestDto =
    AsistenciaRequestDto(
        fecha = fecha.toString(),                 // "2026-12-04"
        estado = estado.name,
        inicioTurno = inicioTurno.toString(),     // "08:00"
        finTurno = finTurno?.toString(),
        registro = registro?.toString(),
        registroSalida = registroSalida?.toString(),
        latitud = latitud,
        longitud = longitud,
        usuarioId = usuarioIdRemoto
    )

fun Alerta.toRequest(
    faenaIdRemoto: Long = faenaId,
    asistenciaIdRemoto: Long? = asistenciaId
): AlertaRequestDto = AlertaRequestDto(
    codigoOperario = codigoOperario,
    tipoMarca = tipoMarca.name,
    hora = hora.toString(),
    faenaId = faenaIdRemoto,
    motivo = motivo,
    estado = estado,
    asistenciaId = asistenciaIdRemoto
)

fun Turno.toRequest(usuarioIdRemoto: Long = usuarioId): TurnoRequestDto = TurnoRequestDto(
    usuarioId = usuarioIdRemoto,
    dia = dia.toString(),
    activo = activo,
    horario = horario.toString(),
    horarioFin = horarioFin?.toString()
)

fun HoraExtra.toRequest(usuarioIdRemoto: Long = usuarioId): HoraExtraRequestDto =
    HoraExtraRequestDto(
        usuarioId = usuarioIdRemoto,
        fecha = fecha.toString(),
        horas = horas,
        motivo = motivo,
        estado = estado.name,
        nota = nota
    )
