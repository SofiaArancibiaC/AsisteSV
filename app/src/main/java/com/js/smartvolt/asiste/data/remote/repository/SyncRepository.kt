package com.js.smartvolt.asiste.data.remote.repository

import com.js.smartvolt.asiste.data.remote.ApiClient
import com.js.smartvolt.asiste.data.remote.ApiResult
import com.js.smartvolt.asiste.data.remote.safeApiCall
import com.js.smartvolt.asiste.data.remote.mapper.*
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
            usuarioDao.insertar(
                dto.toEntity(
                    passwordHashLocal = existente?.passwordHash ?: "",
                    respuestaSeguridadHashLocal = existente?.respuestaSeguridadHash ?: ""
                )
            )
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
     * Sube una asistencia local al backend.
     * Si la asistencia ya tiene un id remoto, hace PUT; si no, POST.
     */
    suspend fun subirAsistencia(local: com.js.smartvolt.asiste.model.Asistencia): ApiResult<Long> =
        safeApiCall {
            val remota = api.crearAsistencia(local.toRequest())
            remota.id
        }
}



