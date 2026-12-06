package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.js.smartvolt.asiste.model.admin.Alerta
import com.js.smartvolt.asiste.model.admin.AlertaConFaena
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertaDao {
    @Query("SELECT * FROM alerta ORDER BY id DESC")
    fun getAll(): Flow<List<Alerta>>

    @Query("SELECT * FROM alerta WHERE estado = :estado")
    fun getByEstado(estado: String): Flow<List<Alerta>>

    @Query("SELECT * FROM alerta WHERE faenaId = :faenaId")
    fun getByFaena(faenaId: Long): Flow<List<Alerta>>

    @Upsert
    suspend fun upsert(entity: Alerta): Long

    @Delete
    suspend fun delete(entity: Alerta)

    @Transaction
    @Query("SELECT * FROM alerta ORDER BY id DESC")
    fun getAlertasConFaena(): Flow<List<AlertaConFaena>>

    // -------------------- Sincronización --------------------
    @Query("SELECT * FROM alerta WHERE pendiente = 1")
    suspend fun getPendientes(): List<Alerta>

    @Query("SELECT * FROM alerta WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun getByIdRemoto(idRemoto: Long): Alerta?

    @Query("UPDATE alerta SET idRemoto = :idRemoto, pendiente = 0 WHERE id = :id")
    suspend fun marcarSincronizado(id: Long, idRemoto: Long)

    @Query("DELETE FROM alerta WHERE id = :id")
    suspend fun deleteById(id: Long)
}
