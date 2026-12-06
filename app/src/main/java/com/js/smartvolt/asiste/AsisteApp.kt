package com.js.smartvolt.asiste

import android.app.Application
import android.content.Context
import android.content.pm.ApplicationInfo
import com.js.smartvolt.asiste.model.data.local.DatabaseProvider
import com.js.smartvolt.asiste.security.PasswordHasher
import com.js.smartvolt.asiste.ui.theme.ThemeManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import org.osmdroid.config.Configuration

class AsisteApp : Application() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Scope ligado al proceso (no a la Activity). Se usa para tareas de
     * sincronización que deben sobrevivir a una rotación o recreación de la UI.
     */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()

        // osmdroid: se inicializa UNA sola vez, antes de dibujar el mapa
        Configuration.getInstance().load(
            this,
            getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue =
            "$packageName (AsisteSV; contacto@serviciosvolt.cl)"

        // Preferencia de tema (claro / oscuro / sistema)
        ThemeManager.init(this)

        // Datos demo solo en compilaciones debug. En release la app arranca vacía
        // y los datos reales se crean desde el panel de administración/backend.
        val esDebug = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        scope.launch {
            if (!esDebug) return@launch
            val dao = DatabaseProvider.getUsuarioDao(this@AsisteApp)
            try {
                val faenaDao = DatabaseProvider.getFaenaDao(this@AsisteApp)
                if (faenaDao.getAll().first().isEmpty()) {
                    faenaDao.upsert(
                        com.js.smartvolt.asiste.model.admin.Faena(
                            nombre = "Ruta 5 Norte",
                            frente = "Frente Norte",
                            latitud = -33.4489,
                            longitud = -70.6693,
                            radioMetros = 100.0,
                            balizaUuid = "E2C56DB5-DFFB-48D2-B060-D0F5A71096E0",
                            balizaMajor = 1,
                            balizaMinor = 1,
                            balizaRssiMin = -75
                        )
                    )
                    faenaDao.upsert(
                        com.js.smartvolt.asiste.model.admin.Faena(
                            nombre = "Puente Maipo",
                            frente = "Frente Puente",
                            latitud = -33.6000,
                            longitud = -70.5500,
                            radioMetros = 150.0
                        )
                    )
                    faenaDao.upsert(
                        com.js.smartvolt.asiste.model.admin.Faena(
                            nombre = "Planta Industrial",
                            frente = "Frente Planta",
                            latitud = -33.5000,
                            longitud = -70.7000,
                            radioMetros = 200.0
                        )
                    )
                } else {
                    // Corrige el seed antiguo que quedó en (0,0) para que el operario
                    // demo pueda marcar en Santiago tras actualizar la app.
                    val demo = faenaDao.getByIdOnce(1)
                    if (demo != null &&
                        demo.nombre == "Ruta 5 Norte" &&
                        demo.latitud == 0.0 &&
                        demo.longitud == 0.0
                    ) {
                        faenaDao.upsert(
                            demo.copy(
                                latitud = -33.4489,
                                longitud = -70.6693,
                                radioMetros = 100.0
                            )
                        )
                    }
                }
                // Cuentas demo (solo debug).
                if (dao.existeCorreo("tecnico@serviciosvolt.cl") == 0) {
                        dao.insertar(com.js.smartvolt.asiste.model.admin.Usuario(
                            correo = "tecnico@serviciosvolt.cl",
                            nombre = "Tecnico Demo",
                            passwordHash = PasswordHasher.hash("123456"),
                            codigo = "OP-014",
                            rol = com.js.smartvolt.asiste.model.admin.Rol.OPERARIO,
                            faenaId = 1L,
                            activo = true,
                            preguntaSeguridad = "¿Cuál es el nombre de tu primera mascota?",
                            respuestaSeguridadHash = PasswordHasher.hash("asiste")
                        ))
                    }
                    if (dao.existeCorreo("capataz@serviciosvolt.cl") == 0) {
                        dao.insertar(com.js.smartvolt.asiste.model.admin.Usuario(
                            correo = "capataz@serviciosvolt.cl",
                            nombre = "Capataz Demo",
                            passwordHash = PasswordHasher.hash("capataz123"),
                            codigo = "CAP-001",
                            rol = com.js.smartvolt.asiste.model.admin.Rol.CAPATAZ,
                            faenaId = 1L,
                            activo = true,
                            preguntaSeguridad = "¿Cuál es el nombre de tu primera mascota?",
                            respuestaSeguridadHash = PasswordHasher.hash("asiste")
                        ))
                    }
                    if (dao.existeCorreo("admin@serviciosvolt.cl") == 0) {
                        dao.insertar(com.js.smartvolt.asiste.model.admin.Usuario(
                            correo = "admin@serviciosvolt.cl",
                            nombre = "Admin Demo",
                            passwordHash = PasswordHasher.hash("admin123"),
                            codigo = "ADMIN-001",
                            rol = com.js.smartvolt.asiste.model.admin.Rol.ADMIN,
                            faenaId = 1L,
                            activo = true,
                            preguntaSeguridad = "¿En qué ciudad naciste?",
                            respuestaSeguridadHash = PasswordHasher.hash("santiago")
                        ))
                    }

                    // Completa la recuperación de cuentas demo creadas antes de esta versión.
                    dao.getByCorreo("tecnico@serviciosvolt.cl")?.let { demo ->
                        if (demo.preguntaSeguridad.isBlank() || demo.respuestaSeguridadHash.isBlank()) {
                            dao.insertar(
                                demo.copy(
                                    preguntaSeguridad = "¿Cuál es el nombre de tu primera mascota?",
                                    respuestaSeguridadHash = PasswordHasher.hash("asiste")
                                )
                            )
                        }
                    }
                    dao.getByCorreo("capataz@serviciosvolt.cl")?.let { demo ->
                        if (demo.preguntaSeguridad.isBlank() || demo.respuestaSeguridadHash.isBlank()) {
                            dao.insertar(
                                demo.copy(
                                    preguntaSeguridad = "¿Cuál es el nombre de tu primera mascota?",
                                    respuestaSeguridadHash = PasswordHasher.hash("asiste")
                                )
                            )
                        }
                    }
                    dao.getByCorreo("admin@serviciosvolt.cl")?.let { demo ->
                        if (demo.preguntaSeguridad.isBlank() || demo.respuestaSeguridadHash.isBlank()) {
                            dao.insertar(
                                demo.copy(
                                    preguntaSeguridad = "¿En qué ciudad naciste?",
                                    respuestaSeguridadHash = PasswordHasher.hash("santiago")
                                )
                            )
                        }
                    }
            } catch (_: Exception) { }
        }
    }
}
