package com.js.smartvolt.asiste.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.js.smartvolt.asiste.model.admin.Usuario
import java.time.LocalDate
import java.time.LocalTime

enum class EstadoAsistencia{ CUMPLIDA, ATRASADA, FALTA, EN_REVISION, RECHAZADA}

@Entity(
    tableName = "asistencia",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["usuarioId"]),
        Index(value = ["fecha"])
    ]
)
data class Asistencia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fecha: LocalDate,
    val estado: EstadoAsistencia,
    val inicioTurno: LocalTime,
    val finTurno: LocalTime? = null,
    val registroSalida: LocalTime? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val registro: LocalTime? = null,
    val usuarioId: Long? = null,
    val idRemoto: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendiente: Boolean = false
)
