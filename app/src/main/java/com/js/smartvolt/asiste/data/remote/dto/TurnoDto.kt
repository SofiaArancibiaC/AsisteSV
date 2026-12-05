package com.js.smartvolt.asiste.data.remote.dto

data class TurnoDto(
    val id: Long,
    val usuarioId: Long,
    val dia: String,
    val activo: Boolean,
    val horario: String,
    val horarioFin: String? = null)

data class TurnoRequestDto(
    val usuarioId: Long,
    val dia: String,
    val activo: Boolean,
    val horario: String,
    val horarioFin: String? = null)