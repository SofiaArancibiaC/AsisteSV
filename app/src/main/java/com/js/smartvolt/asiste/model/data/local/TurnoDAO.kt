package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.js.smartvolt.asiste.model.admin.Turno
import kotlinx.coroutines.flow.Flow

@Dao
interface TurnoDAO {
    @Query("SELECT * FROM turno WHERE usuarioId = :usuarioId AND eliminado = 0")
    fun getByUsuario(usuarioId: Long): Flow<List<Turno>>

    @Query("SELECT * FROM turno WHERE eliminado = 0")
    fun getAll(): Flow<List<Turno>>

    @Query("SELECT * FROM turno WHERE usuarioId = :usuarioId AND dia = :dia AND eliminado = 0")
    fun getByUsuarioYDia(usuarioId: Long, dia: String): Flow<Turno?>

    @Upsert
    suspend fun upsert(entity: Turno): Long

    @Upsert
    suspend fun upsertAll(entities: List<Turno>)

    @Delete
    suspend fun delete(entity: Turno)

    @Query("DELETE FROM turno WHERE usuarioId = :usuarioId")
    suspend fun deleteByUsuario(usuarioId: Long)

    // -------------------- Sincronización --------------------
    @Query("SELECT * FROM turno WHERE pendiente = 1")
    suspend fun getPendientes(): List<Turno>

    @Query("SELECT * FROM turno WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun getByIdRemoto(idRemoto: Long): Turno?

    @Query("UPDATE turno SET idRemoto = :idRemoto, pendiente = 0 WHERE id = :id")
    suspend fun marcarSincronizado(id: Long, idRemoto: Long)

    @Query("DELETE FROM turno WHERE id = :id")
    suspend fun deleteById(id: Long)
}
