package com.js.smartvolt.asiste.model.admin

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.js.smartvolt.asiste.model.Asistencia
import java.time.LocalTime


enum class TipoMarca { ENTRADA, SALIDA}

@Entity(
    tableName = "alerta",
    foreignKeys = [
        ForeignKey(
            entity = Faena::class,
            parentColumns = ["id"],
            childColumns = ["faenaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Asistencia::class,
            parentColumns = ["id"],
            childColumns = ["asistenciaId"],
            onDelete = ForeignKey.SET_NULL,
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["faenaId"]),
        Index(value = ["estado"]),
        Index(value = ["asistenciaId"])
    ]
)
data class Alerta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigoOperario: String,
    val tipoMarca: TipoMarca,
    val hora: LocalTime,
    val faenaId: Long,
    val motivo: String,           // detalle del motivo de la revisión
    val estado: String,           // "EN_REVISION", "VALIDADA" o "RECHAZADA"
    val asistenciaId: Long? = null, // vínculo con la marca que originó la alerta
    val idRemoto: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendiente: Boolean = false
)
