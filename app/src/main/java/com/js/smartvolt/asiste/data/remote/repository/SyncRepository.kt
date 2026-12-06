package com.js.smartvolt.asiste.data.remote.repository

import com.js.smartvolt.asiste.data.remote.ApiClient
import com.js.smartvolt.asiste.data.remote.ApiResult
import com.js.smartvolt.asiste.data.remote.safeApiCall
import com.js.smartvolt.asiste.data.remote.dto.*
import com.js.smartvolt.asiste.data.remote.mapper.*
import com.js.smartvolt.asiste.model.Asistencia
import com.js.smartvolt.asiste.model.admin.Alerta
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.admin.HoraExtra
import com.js.smartvolt.asiste.model.admin.Turno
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

    /**
     * Sincronización completa:
     * 1. Sube los cambios locales pendientes respetando el orden de las FKs.
     * 2. Descarga el estado del backend, sin pisar filas locales pendientes.
     */
    suspend fun sincronizar(): ApiResult<Unit> {
        subirFaenasPendientes().let { if (it is ApiResult.Error) return it }
        subirUsuariosPendientes().let { if (it is ApiResult.Error) return it }
        subirAsistenciasPendientes().let { if (it is ApiResult.Error) return it }
        subirAlertasPendientes().let { if (it is ApiResult.Error) return it }
        subirTurnosPendientes().let { if (it is ApiResult.Error) return it }
        subirHorasExtraPendientes().let { if (it is ApiResult.Error) return it }
        return descargarTodo()
    }

    // ------------------------------------------------------------------
    // Subida de cambios locales pendientes
    // ------------------------------------------------------------------

    private suspend fun subirFaenasPendientes(): ApiResult<Unit> {
        for (local in faenaDao.getPendientes()) {
            if (local.eliminado) {
                val idRemoto = local.idRemoto
                if (idRemoto != null) {
                    val r = safeApiCall { api.eliminarFaena(idRemoto) }
                    if (r is ApiResult.Error && r.codigo != 404) return r
                }
                faenaDao.deleteById(local.id)
                continue
            }

            val request = local.toRequest()
            if (local.idRemoto == null) {
                when (val r = safeApiCall { api.crearFaena(request) }) {
                    is ApiResult.Ok -> faenaDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 400) {
                            // El nombre ya existe en el backend: adoptar ese id.
                            val remotas = when (val res = safeApiCall { api.getFaenas() }) {
                                is ApiResult.Ok -> res
                                is ApiResult.Error -> return res
                            }
                            val match = remotas.data.firstOrNull {
                                it.nombre.equals(local.nombre, ignoreCase = true)
                            } ?: return r
                            faenaDao.marcarSincronizado(local.id, match.id)
                        } else {
                            return r
                        }
                    }
                }
            } else {
                when (val r = safeApiCall { api.actualizarFaena(local.idRemoto, request) }) {
                    is ApiResult.Ok -> faenaDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 404) {
                            when (val c = safeApiCall { api.crearFaena(request) }) {
                                is ApiResult.Ok -> faenaDao.marcarSincronizado(local.id, c.data.id)
                                is ApiResult.Error -> return c
                            }
                        } else {
                            return r
                        }
                    }
                }
            }
        }
        return ApiResult.Ok(Unit)
    }

    private suspend fun subirUsuariosPendientes(): ApiResult<Unit> {
        for (local in usuarioDao.getPendientesDeSubida()) {
            if (local.eliminado) {
                val idRemoto = local.idRemoto
                if (idRemoto != null) {
                    val r = safeApiCall { api.eliminarUsuario(idRemoto) }
                    if (r is ApiResult.Error && r.codigo != 404) return r
                }
                usuarioDao.deleteById(local.id)
                continue
            }

            // Primero garantizamos que su faena tenga id remoto.
            val faenaRemota = faenaRemotaId(local.faenaId) ?: continue
            val request = local.toRequest(faenaRemota)

            if (local.idRemoto == null) {
                when (val r = safeApiCall { api.crearUsuario(request) }) {
                    is ApiResult.Ok -> usuarioDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 400) {
                            val remoto = safeApiCall { api.getUsuarioPorCorreo(local.correo) }
                            if (remoto is ApiResult.Ok) {
                                usuarioDao.marcarSincronizado(local.id, remoto.data.id)
                            } else {
                                return r
                            }
                        } else {
                            return r
                        }
                    }
                }
            } else {
                when (val r = safeApiCall { api.actualizarUsuario(local.idRemoto, request) }) {
                    is ApiResult.Ok -> usuarioDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 404) {
                            when (val c = safeApiCall { api.crearUsuario(request) }) {
                                is ApiResult.Ok -> usuarioDao.marcarSincronizado(local.id, c.data.id)
                                is ApiResult.Error -> return c
                            }
                        } else {
                            return r
                        }
                    }
                }
            }
        }
        return ApiResult.Ok(Unit)
    }

    private suspend fun subirAsistenciasPendientes(): ApiResult<Unit> {
        for (local in asistenciaDao.getPendientes()) {
            val usuarioRemoto = usuarioRemotoId(local.usuarioId) ?: continue
            val request = local.toRequest(usuarioRemoto)

            if (local.idRemoto == null) {
                when (val r = safeApiCall { api.crearAsistencia(request) }) {
                    is ApiResult.Ok -> asistenciaDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> return r
                }
            } else {
                when (val r = safeApiCall { api.actualizarAsistencia(local.idRemoto, request) }) {
                    is ApiResult.Ok -> asistenciaDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 404) {
                            when (val c = safeApiCall { api.crearAsistencia(request) }) {
                                is ApiResult.Ok -> asistenciaDao.marcarSincronizado(local.id, c.data.id)
                                is ApiResult.Error -> return c
                            }
                        } else {
                            return r
                        }
                    }
                }
            }
        }
        return ApiResult.Ok(Unit)
    }

    private suspend fun subirAlertasPendientes(): ApiResult<Unit> {
        for (local in alertaDao.getPendientes()) {
            val faenaRemota = faenaRemotaId(local.faenaId) ?: continue
            val asistenciaRemota = local.asistenciaId?.let {
                asistenciaDao.getById(it)?.idRemoto
            }
            // Si la alerta apunta a una asistencia local que aún no se pudo subir,
            // esperamos a la próxima sincronización para no perder el vínculo.
            if (local.asistenciaId != null && asistenciaRemota == null) continue

            if (local.idRemoto == null) {
                val request = local.toRequest(faenaRemota, asistenciaRemota)
                when (val r = safeApiCall { api.crearAlerta(request) }) {
                    is ApiResult.Ok -> alertaDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> return r
                }
            } else {
                when (val r = safeApiCall {
                    api.actualizarEstadoAlerta(local.idRemoto, local.estado)
                }) {
                    is ApiResult.Ok -> alertaDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 404) {
                            val request = local.toRequest(faenaRemota, asistenciaRemota)
                            when (val c = safeApiCall { api.crearAlerta(request) }) {
                                is ApiResult.Ok -> alertaDao.marcarSincronizado(local.id, c.data.id)
                                is ApiResult.Error -> return c
                            }
                        } else {
                            return r
                        }
                    }
                }
            }
        }
        return ApiResult.Ok(Unit)
    }

    private suspend fun subirTurnosPendientes(): ApiResult<Unit> {
        for (local in turnoDao.getPendientes()) {
            if (local.eliminado) {
                val idRemoto = local.idRemoto
                if (idRemoto != null) {
                    val r = safeApiCall { api.eliminarTurno(idRemoto) }
                    if (r is ApiResult.Error && r.codigo != 404) return r
                }
                turnoDao.deleteById(local.id)
                continue
            }

            val usuarioRemoto = usuarioRemotoId(local.usuarioId) ?: continue
            val request = local.toRequest(usuarioRemoto)

            if (local.idRemoto == null) {
                when (val r = safeApiCall { api.crearTurno(request) }) {
                    is ApiResult.Ok -> turnoDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 400) {
                            // Ya existe un turno para ese usuario y día: adoptarlo.
                            val remotas = when (val res = safeApiCall { api.getTurnosPorUsuario(usuarioRemoto) }) {
                                is ApiResult.Ok -> res
                                is ApiResult.Error -> return res
                            }
                            val match = remotas.data.firstOrNull { it.dia == local.dia.toString() }
                                ?: return r
                            turnoDao.marcarSincronizado(local.id, match.id)
                        } else {
                            return r
                        }
                    }
                }
            } else {
                when (val r = safeApiCall { api.actualizarTurno(local.idRemoto, request) }) {
                    is ApiResult.Ok -> turnoDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 404) {
                            when (val c = safeApiCall { api.crearTurno(request) }) {
                                is ApiResult.Ok -> turnoDao.marcarSincronizado(local.id, c.data.id)
                                is ApiResult.Error -> return c
                            }
                        } else {
                            return r
                        }
                    }
                }
            }
        }
        return ApiResult.Ok(Unit)
    }

    private suspend fun subirHorasExtraPendientes(): ApiResult<Unit> {
        for (local in horaExtraDao.getPendientes()) {
            if (local.eliminado) {
                val idRemoto = local.idRemoto
                if (idRemoto != null) {
                    val r = safeApiCall { api.eliminarHoraExtra(idRemoto) }
                    if (r is ApiResult.Error && r.codigo != 404) return r
                }
                horaExtraDao.deleteById(local.id)
                continue
            }

            val usuarioRemoto = usuarioRemotoId(local.usuarioId) ?: continue
            val request = local.toRequest(usuarioRemoto)

            if (local.idRemoto == null) {
                when (val r = safeApiCall { api.crearHoraExtra(request) }) {
                    is ApiResult.Ok -> horaExtraDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> return r
                }
            } else {
                when (val r = safeApiCall { api.actualizarHoraExtra(local.idRemoto, request) }) {
                    is ApiResult.Ok -> horaExtraDao.marcarSincronizado(local.id, r.data.id)
                    is ApiResult.Error -> {
                        if (r.codigo == 404) {
                            when (val c = safeApiCall { api.crearHoraExtra(request) }) {
                                is ApiResult.Ok -> horaExtraDao.marcarSincronizado(local.id, c.data.id)
                                is ApiResult.Error -> return c
                            }
                        } else {
                            return r
                        }
                    }
                }
            }
        }
        return ApiResult.Ok(Unit)
    }

    // ------------------------------------------------------------------
    // Descarga desde el backend
    // ------------------------------------------------------------------

    /**
     * Descarga todo desde el backend y lo guarda en Room sin duplicar filas.
     * Las filas locales con cambios pendientes no se sobrescriben.
     */
    suspend fun descargarTodo(): ApiResult<Unit> = safeApiCall {
        // 1. Faenas
        api.getFaenas().forEach { dto ->
            val local = faenaDao.getByIdRemoto(dto.id) ?: faenaDao.getByNombre(dto.nombre)
            if (local?.pendiente == true) return@forEach
            faenaDao.upsert(dto.toEntity(idLocal = local?.id ?: 0))
        }

        // 2. Usuarios
        api.getUsuarios().forEach { dto ->
            val local = usuarioDao.getByIdRemoto(dto.id) ?: usuarioDao.getByCorreo(dto.correo)
            if (local?.pendiente == true) return@forEach
            usuarioDao.insertar(
                dto.toEntity(
                    passwordHashLocal = local?.passwordHash ?: "",
                    respuestaSeguridadHashLocal = local?.respuestaSeguridadHash ?: "",
                    idLocal = local?.id ?: 0
                )
            )
        }

        // 3. Asistencias
        api.getAsistencias().forEach { dto ->
            val local = asistenciaDao.getByIdRemoto(dto.id)
            if (local?.pendiente == true) return@forEach
            val usuarioLocal = dto.usuarioId?.let { usuarioDao.getByIdRemoto(it)?.id }
            if (dto.usuarioId != null && usuarioLocal == null) return@forEach
            asistenciaDao.upsert(
                dto.toEntity(idLocal = local?.id ?: 0, usuarioIdLocal = usuarioLocal)
            )
        }

        // 4. Alertas
        api.getAlertas().forEach { dto ->
            val local = alertaDao.getByIdRemoto(dto.id)
            if (local?.pendiente == true) return@forEach
            val faenaLocal = faenaDao.getByIdRemoto(dto.faenaId)?.id ?: return@forEach
            val asistenciaLocal = dto.asistenciaId?.let {
                asistenciaDao.getByIdRemoto(it)?.id
            }
            alertaDao.upsert(
                dto.toEntity(
                    idLocal = local?.id ?: 0,
                    faenaIdLocal = faenaLocal,
                    asistenciaIdLocal = asistenciaLocal
                )
            )
        }

        // 5. Turnos
        api.getTurnos().forEach { dto ->
            val local = turnoDao.getByIdRemoto(dto.id)
            if (local?.pendiente == true) return@forEach
            val usuarioLocal = usuarioDao.getByIdRemoto(dto.usuarioId)?.id ?: return@forEach
            turnoDao.upsert(
                dto.toEntity(idLocal = local?.id ?: 0, usuarioIdLocal = usuarioLocal)
            )
        }

        // 6. Horas extra
        api.getHorasExtra().forEach { dto ->
            val local = horaExtraDao.getByIdRemoto(dto.id)
            if (local?.pendiente == true) return@forEach
            val usuarioLocal = usuarioDao.getByIdRemoto(dto.usuarioId)?.id ?: return@forEach
            horaExtraDao.upsert(
                dto.toEntity(idLocal = local?.id ?: 0, usuarioIdLocal = usuarioLocal)
            )
        }
    }

    // ------------------------------------------------------------------
    // Compatibilidad con el alta de usuarios desde la UI
    // ------------------------------------------------------------------

    /**
     * Crea el usuario en PostgreSQL. Antes garantiza que su faena exista en el backend.
     * Devuelve Error cuando no hay conexión, para que el llamador pueda guardarlo localmente.
     */
    suspend fun crearUsuarioEnServidor(usuario: Usuario): ApiResult<UsuarioDto> {
        val faenaId = when (val faena = asegurarFaena(usuario.faenaId)) {
            is ApiResult.Error -> return faena
            is ApiResult.Ok -> faena.data
        }
        return safeApiCall { api.crearUsuario(usuario.toRequest(faenaId)) }
    }

    /**
     * Sube un usuario pendiente (creación o edición) y actualiza su idRemoto.
     */
    suspend fun subirUsuarioPendiente(local: Usuario): ApiResult<UsuarioDto> {
        val faenaId = when (val faena = asegurarFaena(local.faenaId)) {
            is ApiResult.Error -> return faena
            is ApiResult.Ok -> faena.data
        }
        val request = local.toRequest(faenaId)
        val respuesta = if (local.idRemoto == null) {
            safeApiCall { api.crearUsuario(request) }
        } else {
            safeApiCall { api.actualizarUsuario(local.idRemoto, request) }
        }

        if (respuesta is ApiResult.Ok) {
            usuarioDao.marcarSincronizado(local.id, respuesta.data.id)
            return respuesta
        }
        if (respuesta is ApiResult.Error && respuesta.codigo == 400) {
            val remoto = safeApiCall { api.getUsuarioPorCorreo(local.correo) }
            if (remoto is ApiResult.Ok) {
                usuarioDao.marcarSincronizado(local.id, remoto.data.id)
                return remoto
            }
        }
        return respuesta
    }

    private suspend fun asegurarFaena(faenaId: Long): ApiResult<Long> {
        val local = faenaDao.getByIdOnce(faenaId)
            ?: return ApiResult.Error(null, "La faena seleccionada no existe en el teléfono.")

        local.idRemoto?.let { return ApiResult.Ok(it) }

        // El nombre de la faena es único en el backend.
        val remotas = when (val r = safeApiCall { api.getFaenas() }) {
            is ApiResult.Error -> return r
            is ApiResult.Ok -> r.data
        }
        val existente = remotas.firstOrNull {
            it.nombre.equals(local.nombre, ignoreCase = true)
        }
        if (existente != null) {
            faenaDao.marcarSincronizado(local.id, existente.id)
            return ApiResult.Ok(existente.id)
        }

        val creada = safeApiCall { api.crearFaena(local.toRequest()) }
        if (creada is ApiResult.Ok) {
            faenaDao.marcarSincronizado(local.id, creada.data.id)
            return ApiResult.Ok(creada.data.id)
        }
        return if (creada is ApiResult.Error) creada
        else ApiResult.Error(null, "No se pudo crear la faena en el servidor.")
    }

    /**
     * Sube una asistencia local al backend (POST si es nueva, PUT si ya existe).
     */
    suspend fun subirAsistencia(local: Asistencia): ApiResult<Long> = safeApiCall {
        val usuarioRemoto = usuarioRemotoId(local.usuarioId)
            ?: throw IllegalStateException("La asistencia no tiene un usuario remoto válido.")
        val request = local.toRequest(usuarioRemoto)
        val remota = if (local.idRemoto == null) {
            api.crearAsistencia(request)
        } else {
            api.actualizarAsistencia(local.idRemoto, request)
        }
        asistenciaDao.marcarSincronizado(local.id, remota.id)
        remota.id
    }

    // ------------------------------------------------------------------
    // Resolución de claves foráneas local -> remoto
    // ------------------------------------------------------------------

    private suspend fun faenaRemotaId(localFaenaId: Long?): Long? =
        localFaenaId?.let { faenaDao.getByIdOnce(it)?.idRemoto }

    private suspend fun usuarioRemotoId(localUsuarioId: Long?): Long? =
        localUsuarioId?.let { usuarioDao.getByIdOnce(it)?.idRemoto }
}
