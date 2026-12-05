package com.js.smartvolt.asiste.data.remote.dto

data class HoraExtraDto(
    val id: Long,
    val usuarioId: Long,
    val fecha: String,
    val horas: Double,
    val motivo: String,
    val estado: String,
    val nota: String = "")

data class HoraExtraRequestDto(
    val usuarioId: Long,
    val fecha: String,
    val horas: Double,
    val motivo: String,
    val estado: String,
    val nota: String = "")