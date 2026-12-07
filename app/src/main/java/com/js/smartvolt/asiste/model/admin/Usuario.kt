package com.js.smartvolt.asiste.model.admin

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class Rol { OPERARIO, CAPATAZ, ADMIN }

@Entity(
    tableName = "usuario",
    foreignKeys = [
        ForeignKey(
            entity = Faena::class,
            parentColumns = ["id"],
            childColumns = ["faenaId"],
            onDelete = ForeignKey.CASCADE,   // si se borra la faena, se borran sus usuarios
            onUpdate = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["faenaId"]),
        Index(value = ["correo"], unique = true),
        Index(value = ["codigo"], unique = true)
    ]
)
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val correo: String,
    val nombre: String,
    val passwordHash: String,
    val codigo: String,
    val rol: Rol,
    val faenaId: Long,
    val activo: Boolean = true,
    @ColumnInfo(defaultValue = "''")
    val preguntaSeguridad: String = "",
    @ColumnInfo(defaultValue = "''")
    val respuestaSeguridadHash: String = "",
    // Id que la fila tiene en PostgreSQL (null si aún no se ha subido).
    val idRemoto: Long? = null,
    // Hay cambios locales pendientes de enviar al backend.
    @ColumnInfo(defaultValue = "0") val pendiente: Boolean = false,
    // Borrado local pendiente de propagar al backend.
    @ColumnInfo(defaultValue = "0") val eliminado: Boolean = false
)
