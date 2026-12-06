package com.js.smartvolt.asiste.model.admin

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate


enum class EstadoHorasExtras{ PENDIENTE, APROBADO, RECHAZADO }
@Entity(tableName = "hora_extra",
        foreignKeys = [
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["usuarioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["usuarioId"]),
        Index(value = ["estado"]),
        Index(value = ["fecha"])
    ]
)
data class HoraExtra(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val fecha: LocalDate,
    val horas: Double,
    val motivo: String,
    val estado: EstadoHorasExtras,
    val nota: String,
    val idRemoto: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendiente: Boolean = false,
    @ColumnInfo(defaultValue = "0") val eliminado: Boolean = false

)
