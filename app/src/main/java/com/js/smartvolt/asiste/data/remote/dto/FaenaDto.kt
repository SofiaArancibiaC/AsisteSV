package com.js.smartvolt.asiste.data.remote.dto

data class FaenaDto(
    val id: Long,
    val nombre: String,
    val frente: String = "",
    val presentes: Int = 0,
    val total: Int = 0,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val radioMetros: Double = 100.0,
    val balizaUuid: String = "",
    val balizaMajor: Int? = null,
    val balizaMinor: Int? = null,
    val balizaRssiMin: Int = -75
)

data class FaenaRequestDto(
    val nombre: String,
    val frente: String = "",
    val latitud: Double,
    val longitud: Double,
    val radioMetros: Double = 100.0,
    val balizaUuid: String = "",
    val balizaMajor: Int? = null,
    val balizaMinor: Int? = null,
    val balizaRssiMin: Int = -75
)
