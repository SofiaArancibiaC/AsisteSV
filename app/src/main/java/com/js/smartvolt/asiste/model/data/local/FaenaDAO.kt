package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.js.smartvolt.asiste.model.admin.Faena
import kotlinx.coroutines.flow.Flow

@Dao
interface FaenaDao {
    @Query("SELECT * FROM faena WHERE eliminado = 0")
    fun getAll(): Flow<List<Faena>>

    @Query("SELECT * FROM faena WHERE id = :id AND eliminado = 0")
    fun getById(id: Long): Flow<Faena?>

    @Query("SELECT * FROM faena WHERE id = :id AND eliminado = 0")
    suspend fun getByIdOnce(id: Long): Faena?

    @Query("SELECT * FROM faena WHERE nombre = :nombre AND eliminado = 0 LIMIT 1")
    suspend fun getByNombre(nombre: String): Faena?

    @Query("UPDATE faena SET id = :nuevoId WHERE id = :anteriorId")
    suspend fun cambiarId(anteriorId: Long, nuevoId: Long)

    // @Upsert hace INSERT ... ON CONFLICT DO UPDATE: no borra la fila existente,
    // por lo que no dispara los ON DELETE CASCADE de usuarios/alertas.
    @Upsert
    suspend fun upsert(entity: Faena): Long

    @Delete
    suspend fun delete(entity: Faena)

    @Query("SELECT COUNT(*) FROM usuario WHERE faenaId = :faenaId AND eliminado = 0")
    suspend fun countUsuarios(faenaId: Long): Int

    @Query("SELECT COUNT(*) FROM alerta WHERE faenaId = :faenaId")
    suspend fun countAlertas(faenaId: Long): Int

    // -------------------- Sincronización --------------------
    @Query("SELECT * FROM faena WHERE pendiente = 1")
    suspend fun getPendientes(): List<Faena>

    @Query("SELECT * FROM faena WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun getByIdRemoto(idRemoto: Long): Faena?

    @Query("UPDATE faena SET idRemoto = :idRemoto, pendiente = 0, eliminado = 0 WHERE id = :id")
    suspend fun marcarSincronizado(id: Long, idRemoto: Long)

    @Query("DELETE FROM faena WHERE id = :id")
    suspend fun deleteById(id: Long)
}
