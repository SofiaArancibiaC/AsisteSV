package com.js.smartvolt.asiste.data.remote.repository

import com.js.smartvolt.asiste.data.remote.ApiClient
import com.js.smartvolt.asiste.data.remote.ApiResult
import com.js.smartvolt.asiste.data.remote.safeApiCall
import com.js.smartvolt.asiste.data.remote.dto.*
import com.js.smartvolt.asiste.data.remote.mapper.*
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.admin.Usuario
import com.js.smartvolt.asiste.model.data.local.*

class SyncRepository(
    private val usuarioDao: UsuarioDAO,
    private val faenaDao: FaenaDao,
    private val asistenciaDao: AsistenciaDAO,
    private val alertaDao: AlertaDao,
    private val turnoDao: TurnoDAO,
    private val horaExtraDao: HoraExtraDao
) {
    private val api = ApiClient.service
    /*** Descarga todo desde el backend y lo guarda en Room.
     * El orden importa por las claves foráneas:
     * faenas -> usuarios -> asistencias -> alertas -> turnos -> horas extra.
     */

    suspend fun descargarTodo(): ApiResult<Unit> = safeApiCall {
    // 1. Faenas
    val faenas = api.getFaenas()
        faenas.forEach { faenaDao.upsert(it.toEntity()) }

    // 2. Usuarios
    val usuarios = api.getUsuarios()
        usuarios.forEach { dto ->
            val existente = usuarioDao.getByCorreo(dto.correo)
            // Si había un usuario pendiente con id negativo y el backend ya lo tiene,
            // remapeamos el id antes del upsert para no chocar con el correo único.
            if (existente != null && existente.id < 0 && existente.id != dto.id) {
                val choque = usuarioDao.getByIdOnce(dto.id)
                if (choque == null) usuarioDao.cambiarId(existente.id, dto.id)
            }
            usuarioDao.insertar(
                dto.toEntity(
                    passwordHashLocal = existente?.passwordHash ?: "",
                    respuestaSeguridadHashLocal = existente?.respuestaSeguridadHash ?: ""
                )
            )
        }

    // 2b. Subir los usuarios creados en el teléfono que aún no están en el backend.
    usuarioDao.getPendientesDeSubida().forEach { local ->
        subirUsuarioPendiente(local)
    }

    // 3. Asistencias
    val asistencias = api.getAsistencias()
        asistencias.forEach { asistenciaDao.upsert(it.toEntity()) }

    // 4. Alertas
    val alertas = api.getAlertas()
        alertas.forEach { alertaDao.upsert(it.toEntity()) }

    // 5. Turnos (necesitas un endpoint que devuelva todos o iterar usuarios)
    usuarios.forEach { usuario ->
        api.getTurnosPorUsuario(usuario.id).forEach {
            turnoDao.upsert(it.toEntity())
        }
    }
    // 6. Horas extra
    usuarios.forEach { usuario ->
        api.getHorasExtraPorUsuario(usuario.id).forEach {
            horaExtraDao.upsert(it.toEntity())
        }
    }
    }

    /**
     * Crea el usuario en PostgreSQL. Antes garantiza que su faena exista en el backend.
     * Devuelve Error cuando no hay conexión, para que el llamador pueda guardarlo localmente.
     */
    suspend fun crearUsuarioEnServidor(usuario: Usuario): ApiResult<UsuarioDto> {
        val faenaId = when (val faena = asegurarFaena(usuario.faenaId)) {
            is ApiResult.Error -> return faena
            is ApiResult.Ok -> faena.data
        }
        return safeApiCall { api.crearUsuario(usuario.copy(faenaId = faenaId).toRequest()) }
    }

    /**
     * Sube un usuario que quedó guardado en el teléfono con id negativo.
     * Si el backend ya tiene ese correo, reconcilia con el usuario remoto.
     */
    suspend fun subirUsuarioPendiente(local: Usuario): ApiResult<UsuarioDto> {
        val respuesta = crearUsuarioEnServidor(local)
        if (respuesta is ApiResult.Ok) {
            intentarReconciliarUsuario(local, respuesta.data)
            return respuesta
        }
        if (respuesta is ApiResult.Error && respuesta.codigo == 400) {
            val remoto = safeApiCall { api.getUsuarioPorCorreo(local.correo) }
            if (remoto is ApiResult.Ok) {
                intentarReconciliarUsuario(local, remoto.data)
                return remoto
            }
        }
        return respuesta
    }

    private suspend fun asegurarFaena(faenaId: Long): ApiResult<Long> {
        val local = faenaDao.getByIdOnce(faenaId)
            ?: return ApiResult.Error(null, "La faena seleccionada no existe en el teléfono.")

        // Una sola consulta: el nombre de la faena es único en el backend.
        // Así evitamos encadenar varios timeouts cuando no hay conexión.
        val remotas = when (val r = safeApiCall { api.getFaenas() }) {
            is ApiResult.Error -> return r
            is ApiResult.Ok -> r.data
        }
        val existente = remotas.firstOrNull {
            it.nombre.equals(local.nombre, ignoreCase = true)
        }
        if (existente != null) {
            if (existente.id != local.id) intentarReconciliarFaena(local, existente)
            return ApiResult.Ok(existente.id)
        }

        // No existe en el backend: crearla.
        val creada = safeApiCall { api.crearFaena(local.toRequest()) }
        if (creada is ApiResult.Ok) {
            intentarReconciliarFaena(local, creada.data)
            return ApiResult.Ok(creada.data.id)
        }
        return if (creada is ApiResult.Error) creada
        else ApiResult.Error(null, "No se pudo crear la faena en el servidor.")
    }

    private suspend fun intentarReconciliarFaena(local: Faena, remota: FaenaDto) {
        try {
            if (local.id != remota.id) {
                val existente = faenaDao.getByIdOnce(remota.id)
                if (existente == null || existente.nombre.equals(local.nombre, ignoreCase = true)) {
                    faenaDao.cambiarId(local.id, remota.id)
                } else {
                    return
                }
            }
            faenaDao.upsert(remota.toEntity())
        } catch (_: Exception) {
            // La reconciliación local no debe impedir que el usuario quede en el backend.
        }
    }

    private suspend fun intentarReconciliarUsuario(local: Usuario, remota: UsuarioDto) {
        try {
            if (local.id != remota.id) {
                val existente = usuarioDao.getByIdOnce(remota.id)
                if (existente == null || existente.correo.equals(local.correo, ignoreCase = true)) {
                    usuarioDao.cambiarId(local.id, remota.id)
                } else {
                    return
                }
            }
            usuarioDao.insertar(
                remota.toEntity(
                    passwordHashLocal = local.passwordHash,
                    respuestaSeguridadHashLocal = local.respuestaSeguridadHash
                )
            )
        } catch (_: Exception) {
            // Si falla la parte local, el próximo sync volverá a intentar.
        }
    }

    /**
     * Sube una asistencia local al backend.
     * Si la asistencia ya tiene un id remoto, hace PUT; si no, POST.
     */
    suspend fun subirAsistencia(local: com.js.smartvolt.asiste.model.Asistencia): ApiResult<Long> =
        safeApiCall {
            val remota = api.crearAsistencia(local.toRequest())
            remota.id
        }
}



