package com.js.smartvolt.asiste.model.admin

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "faena",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class Faena(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    @ColumnInfo(defaultValue = "''") val frente: String = "",
    val presentes: Int = 0,
    val total: Int = 0,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val radioMetros: Double = 100.0,
    // Baliza iBeacon de la faena. Si balizaUuid está vacío, solo se valida el GPS.
    @ColumnInfo(defaultValue = "''") val balizaUuid: String = "",
    val balizaMajor: Int? = null,
    val balizaMinor: Int? = null,
    @ColumnInfo(defaultValue = "-75") val balizaRssiMin: Int = -75,
    val idRemoto: Long? = null,
    @ColumnInfo(defaultValue = "0") val pendiente: Boolean = false,
    @ColumnInfo(defaultValue = "0") val eliminado: Boolean = false
) {
    /** La faena exige acercarse a una baliza BLE configurada. */
    val requiereBaliza: Boolean get() = balizaUuid.isNotBlank()
}
