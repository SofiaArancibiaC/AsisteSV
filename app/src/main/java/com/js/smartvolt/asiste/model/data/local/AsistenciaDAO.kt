package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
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

    @Upsert
    suspend fun upsert(entity: Asistencia): Long

    @Query("DELETE FROM asistencia WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM asistencia ORDER BY fecha DESC")
    fun getAll(): Flow<List<Asistencia>>

    // -------------------- Sincronización --------------------
    @Query("SELECT * FROM asistencia WHERE pendiente = 1")
    suspend fun getPendientes(): List<Asistencia>

    @Query("SELECT * FROM asistencia WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun getByIdRemoto(idRemoto: Long): Asistencia?

    @Query("UPDATE asistencia SET idRemoto = :idRemoto, pendiente = 0 WHERE id = :id")
    suspend fun marcarSincronizado(id: Long, idRemoto: Long)

    @Query("DELETE FROM asistencia WHERE id = :id")
    suspend fun deleteById(id: Long)
}
