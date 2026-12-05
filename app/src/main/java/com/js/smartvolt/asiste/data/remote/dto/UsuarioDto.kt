package com.js.smartvolt.asiste.data.remote.dto

data class UsuarioDto(
    val id: Long,
    val correo: String,
    val nombre: String,
    val codigo: String,
    val rol: String,
    val faenaId: Long,
    val activo: Boolean,
    val preguntaSeguridad: String = "")

data class UsuarioRequestDto(
    val correo: String,
    val nombre: String,
    val passwordHash: String,
    val codigo: String,
    val rol: String,
    val faenaId: Long,
    val activo: Boolean = true,
    val preguntaSeguridad: String = "",
    val respuestaSeguridadHash: String = "")