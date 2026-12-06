package com.js.smartvolt.asiste.data.remote.dto

data class AsistenciaDto(
    val id: Long,
    val fecha: String,
    val estado: String,
    val inicioTurno: String,
    val finTurno: String? = null,
    val registroSalida: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val registro: String? = null,
    val usuarioId: Long? = null)

data class AsistenciaRequestDto(
    val fecha: String,
    val estado: String,
    val inicioTurno: String,
    val finTurno: String? = null,
    val registro: String? = null,
    val registroSalida: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val usuarioId: Long? = null)