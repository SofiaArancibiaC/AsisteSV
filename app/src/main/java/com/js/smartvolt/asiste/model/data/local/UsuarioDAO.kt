package com.js.smartvolt.asiste.model.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.js.smartvolt.asiste.model.admin.Usuario
import com.js.smartvolt.asiste.model.admin.Rol
import com.js.smartvolt.asiste.model.admin.UsuarioConFaena
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDAO {
    @Query("SELECT * FROM usuario WHERE correo = :correo AND passwordHash = :hash AND eliminado = 0 LIMIT 1")
    suspend fun login(correo: String, hash: String): Usuario?

    @Query("SELECT * FROM usuario WHERE correo = :correo AND eliminado = 0 LIMIT 1")
    suspend fun getByCorreo(correo: String): Usuario?

    @Query("UPDATE usuario SET passwordHash = :hash WHERE id = :id")
    suspend fun actualizarPassword(id: Long, hash: String)

    @Query("UPDATE usuario SET preguntaSeguridad = :pregunta, respuestaSeguridadHash = :respuestaHash WHERE id = :id")
    suspend fun actualizarRecuperacion(id: Long, pregunta: String, respuestaHash: String)

    @Query("SELECT * FROM usuario WHERE eliminado = 0")
    fun getAll(): Flow<List<Usuario>>

    @Query("SELECT * FROM usuario WHERE id = :id AND eliminado = 0")
    fun getById(id: Long): Flow<Usuario?>

    @Query("SELECT * FROM usuario WHERE codigo = :codigo AND eliminado = 0 LIMIT 1")
    suspend fun getByCodigo(codigo: String): Usuario?

    @Query("SELECT * FROM usuario WHERE id = :id AND eliminado = 0 LIMIT 1")
    suspend fun getByIdOnce(id: Long): Usuario?

    // Filas con cambios locales (creadas, editadas o eliminadas) pendientes de subir.
    @Query("SELECT * FROM usuario WHERE pendiente = 1")
    suspend fun getPendientesDeSubida(): List<Usuario>

    // Cambia el id temporal por el que asigna PostgreSQL (compatibilidad).
    @Query("UPDATE usuario SET id = :nuevoId WHERE id = :anteriorId")
    suspend fun cambiarId(anteriorId: Long, nuevoId: Long)

    @Query("SELECT COUNT(*) FROM usuario WHERE correo = :correo AND eliminado = 0")
    suspend fun existeCorreo(correo: String): Int

    @Query("SELECT * FROM usuario WHERE activo = :activo AND eliminado = 0")
    fun getByEstado(activo: Boolean): Flow<List<Usuario>>

    @Query("SELECT * FROM usuario WHERE rol = :rol AND eliminado = 0")
    fun getByRol(rol: Rol): Flow<List<Usuario>>

    // Upsert no destructivo: conserva la fila y evita que el ON DELETE SET NULL
    // de asistencia deje registros huérfanos al sincronizar.
    @Upsert
    suspend fun insertar(usuario: Usuario)

    @Query("UPDATE usuario SET activo = :activo, pendiente = 1 WHERE codigo = :codigo")
    suspend fun setActivo(codigo: String, activo: Boolean)

    @Delete
    suspend fun delete(entity: Usuario)

    @Transaction
    @Query("SELECT * FROM usuario WHERE eliminado = 0")
    fun getUsuariosConFaena(): Flow<List<UsuarioConFaena>>

    // -------------------- Sincronización --------------------
    @Query("SELECT * FROM usuario WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun getByIdRemoto(idRemoto: Long): Usuario?

    @Query("UPDATE usuario SET idRemoto = :idRemoto, pendiente = 0, eliminado = 0 WHERE id = :id")
    suspend fun marcarSincronizado(id: Long, idRemoto: Long)

    @Query("DELETE FROM usuario WHERE id = :id")
    suspend fun deleteById(id: Long)
}
