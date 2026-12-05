package com.js.smartvolt.asiste.data.remote.dto

data class AlertaDto(
    val id: Long,
    val codigoOperario: String,
    val tipoMarca: String,
    val hora: String,
    val faenaId: Long,
    val motivo: String,
    val estado: String,
    val asistenciaId: Long? = null)

data class AlertaRequestDto(
    val codigoOperario: String,
    val tipoMarca: String,
    val hora: String,
    val faenaId: Long,
    val motivo: String,
    val estado: String,
    val asistenciaId: Long? = null)