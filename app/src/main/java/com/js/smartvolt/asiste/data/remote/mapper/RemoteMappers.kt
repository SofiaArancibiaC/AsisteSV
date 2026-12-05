package com.js.smartvolt.asiste.data.remote.mapper

import com.js.smartvolt.asiste.data.remote.dto.*
import com.js.smartvolt.asiste.model.Asistencia
import com.js.smartvolt.asiste.model.EstadoAsistencia
import com.js.smartvolt.asiste.model.admin.*
import java.time.LocalDate
import java.time.LocalTime

fun FaenaDto.toEntity(): Faena = Faena(
    id = id,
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

fun UsuarioDto.toEntity(
    passwordHashLocal: String = "",
    respuestaSeguridadHashLocal: String = ""
): Usuario = Usuario(
    id = id,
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

fun Usuario.toRequest(): UsuarioRequestDto = UsuarioRequestDto(
    correo = correo,
    nombre = nombre,
    passwordHash = passwordHash,
    codigo = codigo,
    rol = rol.name,
    faenaId = faenaId,
    activo = activo,
    preguntaSeguridad = preguntaSeguridad,
    respuestaSeguridadHash = respuestaSeguridadHash
)

fun AsistenciaDto.toEntity(): Asistencia = Asistencia(
    id = id,
    fecha = LocalDate.parse(fecha),
    estado = EstadoAsistencia.valueOf(estado),
    inicioTurno = LocalTime.parse(inicioTurno),
    finTurno = finTurno?.let(LocalTime::parse),
    registroSalida = registroSalida?.let(LocalTime::parse),
    latitud = latitud,
    longitud = longitud,
    registro = registro?.let(LocalTime::parse),
    usuarioId = usuarioId
)

fun Asistencia.toRequest(): AsistenciaRequestDto = AsistenciaRequestDto(
    fecha = fecha.toString(),                 // "2026-12-04"
    estado = estado.name,
    inicioTurno = inicioTurno.toString(),     // "08:00"
    finTurno = finTurno?.toString(),
    latitud = latitud,
    longitud = longitud,
    usuarioId = usuarioId
)

fun AlertaDto.toEntity(): Alerta = Alerta(
    id = id,
    codigoOperario = codigoOperario,
    tipoMarca = TipoMarca.valueOf(tipoMarca),
    hora = LocalTime.parse(hora),
    faenaId = faenaId,
    motivo = motivo,
    estado = estado,
    asistenciaId = asistenciaId
)

fun Alerta.toRequest(): AlertaRequestDto = AlertaRequestDto(
    codigoOperario = codigoOperario,
    tipoMarca = tipoMarca.name,
    hora = hora.toString(),
    faenaId = faenaId,
    motivo = motivo,
    estado = estado,
    asistenciaId = asistenciaId
)

fun TurnoDto.toEntity(): Turno = Turno(
    id = id,
    usuarioId = usuarioId,
    dia = LocalDate.parse(dia),
    activo = activo,
    horario = LocalTime.parse(horario),
    horarioFin = horarioFin?.let(LocalTime::parse)
)

fun Turno.toRequest(): TurnoRequestDto = TurnoRequestDto(
    usuarioId = usuarioId,
    dia = dia.toString(),
    activo = activo,
    horario = horario.toString(),
    horarioFin = horarioFin?.toString()
)

fun HoraExtraDto.toEntity(): HoraExtra = HoraExtra(
    id = id,
    usuarioId = usuarioId,
    fecha = LocalDate.parse(fecha),
    horas = horas,
    motivo = motivo,
    estado = EstadoHorasExtras.valueOf(estado),
    nota = nota
)

fun HoraExtra.toRequest(): HoraExtraRequestDto = HoraExtraRequestDto(
    usuarioId = usuarioId,
    fecha = fecha.toString(),
    horas = horas,
    motivo = motivo,
    estado = estado.name,
    nota = nota
)
