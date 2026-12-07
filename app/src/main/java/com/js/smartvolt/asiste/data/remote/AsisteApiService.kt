package com.js.smartvolt.asiste.data.remote
import com.js.smartvolt.asiste.data.remote.dto.*
import retrofit2.http.*

interface AsisteApiService {
// ---------------- Usuarios ----------------
    @GET("api/usuarios")
    suspend fun getUsuarios(): List<UsuarioDto>

    @GET("api/usuarios/{id}")
    suspend fun getUsuario(@Path("id") id: Long): UsuarioDto

    @GET("api/usuarios/correo/{correo}")
    suspend fun getUsuarioPorCorreo(@Path("correo") correo: String): UsuarioDto

    @GET("api/usuarios/codigo/{codigo}")
    suspend fun getUsuarioPorCodigo(@Path("codigo") codigo: String): UsuarioDto

    @GET("api/usuarios/faena/{faenaId}")
    suspend fun getUsuariosPorFaena(@Path("faenaId") faenaId: Long): List<UsuarioDto>

    @GET("api/usuarios/existe/correo")
    suspend fun existeCorreo(@Query("correo") correo: String): Boolean

    @POST("api/usuarios")
    suspend fun crearUsuario(@Body body: UsuarioRequestDto): UsuarioDto

    @PUT("api/usuarios/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Long,@Body body: UsuarioRequestDto): UsuarioDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long)

    // ---------------- Faenas ----------------
    @GET("api/faenas")
    suspend fun getFaenas(): List<FaenaDto>

    @GET("api/faenas/{id}")
    suspend fun getFaena(@Path("id") id: Long): FaenaDto

    @POST("api/faenas")
    suspend fun crearFaena(@Body body: FaenaRequestDto): FaenaDto

    @PUT("api/faenas/{id}")
    suspend fun actualizarFaena(@Path("id") id: Long,@Body body: FaenaRequestDto): FaenaDto

    @DELETE("api/faenas/{id}")
    suspend fun eliminarFaena(@Path("id") id: Long)

    // ---------------- Asistencias ----------------
    @GET("api/asistencias")
    suspend fun getAsistencias(): List<AsistenciaDto>

    @GET("api/asistencias/usuario/{usuarioId}")
    suspend fun getAsistenciasPorUsuario(
        @Path("usuarioId") usuarioId: Long): List<AsistenciaDto>

    @GET("api/asistencias/usuario/{usuarioId}/fecha/rango")
    suspend fun getAsistenciasPorUsuarioYRango(@Path("usuarioId") usuarioId: Long,
                                               @Query("inicio") inicio: String,
                                               @Query("fin") fin: String
                                                ): List<AsistenciaDto>

    @POST("api/asistencias")
    suspend fun crearAsistencia(@Body body: AsistenciaRequestDto): AsistenciaDto

    @PUT("api/asistencias/{id}")
    suspend fun actualizarAsistencia(
        @Path("id") id: Long,
        @Body body: AsistenciaRequestDto
    ): AsistenciaDto

    @DELETE("api/asistencias/{id}")
    suspend fun eliminarAsistencia(@Path("id") id: Long)

    // ---------------- Alertas ----------------
    @GET("api/alertas")
    suspend fun getAlertas(): List<AlertaDto>

    @GET("api/alertas/faena/{faenaId}")
    suspend fun getAlertasPorFaena(@Path("faenaId") faenaId: Long): List<AlertaDto>

    @POST("api/alertas")
    suspend fun crearAlerta(@Body body: AlertaRequestDto): AlertaDto

    @PUT("api/alertas/{id}/estado/{estado}")
    suspend fun actualizarEstadoAlerta(
        @Path("id") id: Long,
        @Path("estado") estado: String): AlertaDto

    @DELETE("api/alertas/{id}")
    suspend fun eliminarAlerta(@Path("id") id: Long)

    // ---------------- Turnos ----------------
    @GET("api/turnos")
    suspend fun getTurnos(): List<TurnoDto>

    @GET("api/turnos/usuario/{usuarioId}")
    suspend fun getTurnosPorUsuario(@Path("usuarioId") usuarioId: Long): List<TurnoDto>

    @POST("api/turnos")
    suspend fun crearTurno(@Body body: TurnoRequestDto): TurnoDto

    @PUT("api/turnos/{id}")
    suspend fun actualizarTurno(
        @Path("id") id: Long,
        @Body body: TurnoRequestDto
    ): TurnoDto

    @DELETE("api/turnos/{id}")
    suspend fun eliminarTurno(@Path("id") id: Long)

    // ---------------- Horas extra ----------------
    @GET("api/hora-extra")
    suspend fun getHorasExtra(): List<HoraExtraDto>

    @GET("api/hora-extra/usuario/{usuarioId}")
    suspend fun getHorasExtraPorUsuario(
        @Path("usuarioId") usuarioId: Long
    ): List<HoraExtraDto>

    @POST("api/hora-extra")
    suspend fun crearHoraExtra(@Body body: HoraExtraRequestDto): HoraExtraDto

    @PUT("api/hora-extra/{id}")
    suspend fun actualizarHoraExtra(
        @Path("id") id: Long,
        @Body body: HoraExtraRequestDto
    ): HoraExtraDto

    @PUT("api/hora-extra/{id}/estado/{estado}")
    suspend fun actualizarEstadoHoraExtra(
        @Path("id") id: Long,
        @Path("estado") estado: String
    ): HoraExtraDto

    @DELETE("api/hora-extra/{id}")
    suspend fun eliminarHoraExtra(@Path("id") id: Long)

}