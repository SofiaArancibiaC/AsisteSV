package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.js.smartvolt.asiste.model.admin.HoraExtra
import kotlinx.coroutines.flow.Flow

@Dao
interface HoraExtraDao {
    @Query("SELECT * FROM hora_extra WHERE usuarioId = :usuarioId AND eliminado = 0 ORDER BY fecha DESC")
    fun getByUsuario(usuarioId: Long): Flow<List<HoraExtra>>

    @Query("SELECT * FROM hora_extra WHERE usuarioId = :usuarioId AND fecha = :fecha AND eliminado = 0")
    fun getByUsuarioYFecha(usuarioId: Long, fecha: String): Flow<HoraExtra?>

    @Query("SELECT * FROM hora_extra WHERE estado = :estado AND eliminado = 0")
    fun getByEstado(estado: String): Flow<List<HoraExtra>>

    @Upsert
    suspend fun upsert(entity: HoraExtra): Long

    @Delete
    suspend fun delete(entity: HoraExtra)

    // -------------------- Sincronización --------------------
    @Query("SELECT * FROM hora_extra WHERE pendiente = 1")
    suspend fun getPendientes(): List<HoraExtra>

    @Query("SELECT * FROM hora_extra WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun getByIdRemoto(idRemoto: Long): HoraExtra?

    @Query("UPDATE hora_extra SET idRemoto = :idRemoto, pendiente = 0 WHERE id = :id")
    suspend fun marcarSincronizado(id: Long, idRemoto: Long)

    @Query("DELETE FROM hora_extra WHERE id = :id")
    suspend fun deleteById(id: Long)
}
