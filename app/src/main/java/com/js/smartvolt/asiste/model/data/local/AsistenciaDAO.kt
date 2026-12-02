package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.js.smartvolt.asiste.model.Asistencia
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface AsistenciaDAO {
    @Query("SELECT * FROM asistencia WHERE fecha BETWEEN :start AND :end")
    fun getByRange(start: LocalDate, end: LocalDate): Flow<List<Asistencia>>

    @Query("SELECT * FROM asistencia WHERE usuarioId = :usuarioId AND fecha BETWEEN :start AND :end ORDER BY fecha ASC, id ASC")
    fun getByRangeUsuario(usuarioId: Long, start: LocalDate, end: LocalDate): Flow<List<Asistencia>>

    @Query("SELECT * FROM asistencia WHERE fecha = :fecha ORDER BY id ASC")
    suspend fun getByFecha(fecha: LocalDate): List<Asistencia>

    @Query("SELECT * FROM asistencia WHERE usuarioId = :usuarioId AND fecha = :fecha ORDER BY id ASC")
    suspend fun getByFechaUsuario(usuarioId: Long, fecha: LocalDate): List<Asistencia>

    @Query("SELECT * FROM asistencia WHERE id = :id")
    suspend fun getById(id: Long): Asistencia?

    @Query("SELECT * FROM asistencia WHERE usuarioId = :usuarioId")
    fun getByUsuario(usuarioId: Long): Flow<List<Asistencia>>

    @Query("SELECT * FROM asistencia WHERE usuarioId = :usuarioId ORDER BY fecha DESC, id DESC")
    fun getAllByUsuario(usuarioId: Long): Flow<List<Asistencia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: Asistencia): Long

    @Query("DELETE FROM asistencia WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM asistencia ORDER BY fecha DESC")
    fun getAll(): Flow<List<Asistencia>>

}
