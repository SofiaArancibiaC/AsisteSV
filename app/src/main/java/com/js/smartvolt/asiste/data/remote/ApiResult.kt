package com.js.smartvolt.asiste.data.remote

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Ok<T>(val data: T) : ApiResult<T>

    data class Error(
        val codigo: Int?,          // null si fue error de red
        val mensaje: String,
        val causa: Throwable? = null
    ) : ApiResult<Nothing>
}

suspend fun <T> safeApiCall(block: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Ok(block())
    } catch (e: HttpException) {
        val cuerpo = e.response()?.errorBody()?.string()
        ApiResult.Error(
            codigo = e.code(),
            mensaje = cuerpo ?: "Error HTTP ${e.code()}",
            causa = e
        )
    } catch (e: CancellationException) {
        // Una cancelación de corrutina NO es un error de red: debe propagarse.
        throw e
    } catch (e: IOException) {
        ApiResult.Error(
            codigo = null,
            mensaje = "No se pudo conectar al servidor. Revisa tu conexión.",
            causa = e
        )
    } catch (e: Exception) {
        ApiResult.Error(
            codigo = null,
            mensaje = e.message ?: "Error inesperado",
            causa = e
        )
    }
}
