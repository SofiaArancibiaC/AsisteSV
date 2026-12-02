package com.js.smartvolt.asiste.model.data.local

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanRecord
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import com.js.smartvolt.asiste.model.admin.Faena
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.ByteBuffer
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

/** Estado del escaneo de la baliza BLE de la faena. */
enum class EstadoBaliza {
    NO_CONFIGURADA,
    DETECTADA,
    SIMULADA,
    FUERA_DE_RANGO,
    NO_DETECTADA,
    SIN_PERMISO,
    BLUETOOTH_APAGADO,
    NO_SOPORTADO,
    CONFIGURACION_INVALIDA,
    ERROR
}

data class ResultadoBaliza(
    val estado: EstadoBaliza,
    val rssi: Int? = null,
    val mensaje: String = ""
) {
    /** La marca puede continuar: baliza real detectada o simulada en desarrollo. */
    val valida: Boolean get() = estado == EstadoBaliza.DETECTADA || estado == EstadoBaliza.SIMULADA
}

/**
 * Escanea iBeacons (Apple manufacturer ID 0x004C) y los compara con la
 * configuración de la faena. Si la faena no tiene UUID, retorna NO_CONFIGURADA
 * y el marcaje sigue funcionando solo con GPS.
 */
class BalizaProvider(context: Context) {

    private val appContext = context.applicationContext

    @SuppressLint("MissingPermission")
    suspend fun buscar(faena: Faena, timeoutMs: Long = 3_500): ResultadoBaliza {
        if (!faena.requiereBaliza) {
            return ResultadoBaliza(
                EstadoBaliza.NO_CONFIGURADA,
                mensaje = "La faena no tiene una baliza BLE configurada."
            )
        }

        // Solo en builds debug. En release nunca se salta la validación real.
        if (BalizaSimulacion.activa(appContext)) {
            return ResultadoBaliza(
                EstadoBaliza.SIMULADA,
                rssi = -50,
                mensaje = "Baliza BLE simulada (modo desarrollo)."
            )
        }

        if (!tienePermiso()) {
            return ResultadoBaliza(
                EstadoBaliza.SIN_PERMISO,
                mensaje = "Falta el permiso de Dispositivos cercanos para escanear la baliza BLE."
            )
        }

        val adapter = (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
            ?: return ResultadoBaliza(
                EstadoBaliza.NO_SOPORTADO,
                mensaje = "Este dispositivo no soporta Bluetooth."
            )

        val encendido = try {
            adapter.isEnabled
        } catch (_: SecurityException) {
            false
        }
        if (!encendido) {
            return ResultadoBaliza(
                EstadoBaliza.BLUETOOTH_APAGADO,
                mensaje = "Activa Bluetooth para validar la baliza BLE."
            )
        }

        val config = ConfiguracionBaliza.desde(faena)
            ?: return ResultadoBaliza(
                EstadoBaliza.CONFIGURACION_INVALIDA,
                mensaje = "El UUID de la baliza configurada no es válido."
            )

        return escanear(adapter, config, timeoutMs)
    }

    private fun tienePermiso(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // SCAN para escanear y CONNECT para consultar el estado del adaptador.
            return tienePermiso(Manifest.permission.BLUETOOTH_SCAN) &&
                    tienePermiso(Manifest.permission.BLUETOOTH_CONNECT)
        }
        return tienePermiso(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun tienePermiso(permiso: String): Boolean =
        ContextCompat.checkSelfPermission(appContext, permiso) ==
                PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private suspend fun escanear(
        adapter: BluetoothAdapter,
        config: ConfiguracionBaliza,
        timeoutMs: Long
    ): ResultadoBaliza = suspendCancellableCoroutine { continuacion ->
        val scanner = adapter.bluetoothLeScanner
        if (scanner == null) {
            if (continuacion.isActive) {
                continuacion.resume(
                    ResultadoBaliza(
                        EstadoBaliza.NO_SOPORTADO,
                        mensaje = "No se pudo abrir el escáner Bluetooth LE."
                    )
                )
            }
            return@suspendCancellableCoroutine
        }

        val handler = Handler(Looper.getMainLooper())
        val terminado = AtomicBoolean(false)
        var mejorRssi: Int? = null
        var finalizar: (ResultadoBaliza) -> Unit = {}

        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val beacon = interpretar(result.scanRecord) ?: return
                if (!config.coincide(beacon)) return

                if (result.rssi >= config.rssiMin) {
                    finalizar(
                        ResultadoBaliza(
                            EstadoBaliza.DETECTADA,
                            rssi = result.rssi,
                            mensaje = "Baliza detectada (${result.rssi} dBm)."
                        )
                    )
                } else if (mejorRssi == null || result.rssi > mejorRssi!!) {
                    mejorRssi = result.rssi
                }
            }

            override fun onScanFailed(errorCode: Int) {
                finalizar(
                    ResultadoBaliza(
                        EstadoBaliza.ERROR,
                        mensaje = "El escaneo Bluetooth falló (código $errorCode)."
                    )
                )
            }
        }

        val timeout = Runnable {
            val rssi = mejorRssi
            if (rssi != null) {
                finalizar(
                    ResultadoBaliza(
                        EstadoBaliza.FUERA_DE_RANGO,
                        rssi = rssi,
                        mensaje = "Baliza fuera de rango: $rssi dBm (mínimo ${config.rssiMin} dBm)."
                    )
                )
            } else {
                finalizar(
                    ResultadoBaliza(
                        EstadoBaliza.NO_DETECTADA,
                        mensaje = "No se detectó la baliza BLE de la faena."
                    )
                )
            }
        }

        finalizar = { resultado ->
            if (terminado.compareAndSet(false, true)) {
                runCatching { scanner.stopScan(callback) }
                handler.removeCallbacks(timeout)
                if (continuacion.isActive) continuacion.resume(resultado)
            }
        }

        try {
            scanner.startScan(
                null,
                ScanSettings.Builder()
                    .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                    .build(),
                callback
            )
            handler.postDelayed(timeout, timeoutMs)
        } catch (e: SecurityException) {
            finalizar(
                ResultadoBaliza(
                    EstadoBaliza.SIN_PERMISO,
                    mensaje = "Falta el permiso para escanear Bluetooth."
                )
            )
        } catch (e: Exception) {
            finalizar(
                ResultadoBaliza(
                    EstadoBaliza.ERROR,
                    mensaje = "No se pudo iniciar el escaneo BLE: ${e.message ?: "error desconocido"}."
                )
            )
        }

        continuacion.invokeOnCancellation {
            if (terminado.compareAndSet(false, true)) {
                runCatching { scanner.stopScan(callback) }
                handler.removeCallbacks(timeout)
            }
        }
    }
}

/** Preferencia local para simular la baliza en builds de desarrollo. */
object BalizaSimulacion {
    private const val PREFS = "asiste_baliza"
    private const val CLAVE_SIMULAR = "simular"

    fun activa(context: Context): Boolean =
        esDebug(context) &&
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getBoolean(CLAVE_SIMULAR, true)

    fun esDebug(context: Context): Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    fun configurar(context: Context, activa: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(CLAVE_SIMULAR, activa)
            .apply()
    }
}

private data class ConfiguracionBaliza(
    val uuid: UUID,
    val major: Int?,
    val minor: Int?,
    val rssiMin: Int
) {
    fun coincide(beacon: IBeaconData): Boolean =
        beacon.uuid == uuid &&
                (major == null || beacon.major == major) &&
                (minor == null || beacon.minor == minor)

    companion object {
        fun desde(faena: Faena): ConfiguracionBaliza? {
            val uuid = normalizarUuidBaliza(faena.balizaUuid)
                ?.let { runCatching { UUID.fromString(it) }.getOrNull() }
                ?: return null
            return ConfiguracionBaliza(
                uuid = uuid,
                major = faena.balizaMajor,
                minor = faena.balizaMinor,
                rssiMin = faena.balizaRssiMin
            )
        }
    }
}

private data class IBeaconData(
    val uuid: UUID,
    val major: Int,
    val minor: Int
)

private const val APPLE_MANUFACTURER_ID = 0x004C
private const val IBEACON_TYPE = 0x02
private const val IBEACON_LENGTH = 0x15

/** Parsea el advertisement de un iBeacon. Devuelve null si no es iBeacon. */
private fun interpretar(record: ScanRecord?): IBeaconData? {
    val data = record?.manufacturerSpecificData?.get(APPLE_MANUFACTURER_ID) ?: return null
    if (data.size < 23) return null
    if ((data[0].toInt() and 0xFF) != IBEACON_TYPE) return null
    if ((data[1].toInt() and 0xFF) != IBEACON_LENGTH) return null

    val uuid = UUID(
        ByteBuffer.wrap(data, 2, 8).long,
        ByteBuffer.wrap(data, 10, 8).long
    )
    val major = ((data[18].toInt() and 0xFF) shl 8) or (data[19].toInt() and 0xFF)
    val minor = ((data[20].toInt() and 0xFF) shl 8) or (data[21].toInt() and 0xFF)
    return IBeaconData(uuid, major, minor)
}

/**
 * Normaliza un UUID de baliza (con o sin guiones) a su forma canónica.
 * Devuelve null si el texto no es un UUID válido.
 */
fun normalizarUuidBaliza(valor: String): String? {
    val limpio = valor.trim()
    if (limpio.isEmpty()) return null

    runCatching { UUID.fromString(limpio) }.getOrNull()?.let { return it.toString() }

    val hex = limpio.replace("-", "")
    if (hex.length != 32) return null
    val conGuiones = buildString {
        append(hex.substring(0, 8)); append('-')
        append(hex.substring(8, 12)); append('-')
        append(hex.substring(12, 16)); append('-')
        append(hex.substring(16, 20)); append('-')
        append(hex.substring(20, 32))
    }
    return runCatching { UUID.fromString(conGuiones) }.getOrNull()?.toString()
}
