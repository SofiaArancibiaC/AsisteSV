package com.js.smartvolt.asiste.model.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseProvider {
    @Volatile
    private var db: AppDatabase? = null

    private val MIGRACION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE alerta ADD COLUMN asistenciaId INTEGER")
        }
    }

    private val MIGRACION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE faena ADD COLUMN balizaUuid TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE faena ADD COLUMN balizaMajor INTEGER")
            db.execSQL("ALTER TABLE faena ADD COLUMN balizaMinor INTEGER")
            db.execSQL("ALTER TABLE faena ADD COLUMN balizaRssiMin INTEGER NOT NULL DEFAULT -75")
        }
    }

    private val MIGRACION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE turno ADD COLUMN horarioFin TEXT")
            db.execSQL("ALTER TABLE faena ADD COLUMN frente TEXT NOT NULL DEFAULT ''")
        }
    }

    // 9 -> 10 y 10 -> 11 se generan automáticamente con @AutoMigration
    // a partir de los schemas exportados en app/schemas.

    /**
     * Agrega los campos de sincronización (idRemoto/pendiente/eliminado).
     * Las filas ya sincronizadas conservan su id remoto conocido; los usuarios
     * que se crearon solo en el teléfono (id negativo) quedan pendientes.
     */
    private val MIGRACION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE usuario ADD COLUMN idRemoto INTEGER")
            db.execSQL("ALTER TABLE usuario ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE usuario ADD COLUMN eliminado INTEGER NOT NULL DEFAULT 0")

            db.execSQL("ALTER TABLE faena ADD COLUMN idRemoto INTEGER")
            db.execSQL("ALTER TABLE faena ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE faena ADD COLUMN eliminado INTEGER NOT NULL DEFAULT 0")

            db.execSQL("ALTER TABLE turno ADD COLUMN idRemoto INTEGER")
            db.execSQL("ALTER TABLE turno ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE turno ADD COLUMN eliminado INTEGER NOT NULL DEFAULT 0")

            db.execSQL("ALTER TABLE hora_extra ADD COLUMN idRemoto INTEGER")
            db.execSQL("ALTER TABLE hora_extra ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE hora_extra ADD COLUMN eliminado INTEGER NOT NULL DEFAULT 0")

            db.execSQL("ALTER TABLE asistencia ADD COLUMN idRemoto INTEGER")
            db.execSQL("ALTER TABLE asistencia ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 0")

            db.execSQL("ALTER TABLE alerta ADD COLUMN idRemoto INTEGER")
            db.execSQL("ALTER TABLE alerta ADD COLUMN pendiente INTEGER NOT NULL DEFAULT 0")

            // Las filas existentes se consideran ya sincronizadas.
            db.execSQL("UPDATE faena SET idRemoto = id")
            db.execSQL("UPDATE asistencia SET idRemoto = id")
            db.execSQL("UPDATE alerta SET idRemoto = id")
            db.execSQL("UPDATE turno SET idRemoto = id")
            db.execSQL("UPDATE hora_extra SET idRemoto = id")

            // Los usuarios con id positivo son los descargados/sembrados;
            // los de id negativo se crearon solo en el teléfono y deben subirse.
            db.execSQL("UPDATE usuario SET idRemoto = id WHERE id >= 0")
            db.execSQL("UPDATE usuario SET pendiente = 1 WHERE id < 0")
        }
    }

    private fun database(context: Context): AppDatabase {
        if (db == null) {
            db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "asiste.db"
            )
                .addMigrations(MIGRACION_6_7, MIGRACION_7_8, MIGRACION_8_9, MIGRACION_11_12)
                .fallbackToDestructiveMigration(true)
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .build()
        }
        return db!!
    }

    fun getAsistenciaDao(context: Context): AsistenciaDAO = database(context).asistenciaDao()

    fun getUsuarioDao(context: Context): UsuarioDAO =
        database(context).usuarioDao()

    fun getFaenaDao(context: Context): FaenaDao =
        database(context).faenaDao()

    fun getHoraExtraDao(context: Context): HoraExtraDao =
        database(context).horaExtraDao()

    fun getTurnoDao(context: Context): TurnoDAO =
        database(context).turnoDao()
    fun getAlertaDao(context: Context): AlertaDao =
        database(context).alertaDao()
    // Compatibilidad: por defecto devuelve el DAO de asistencia
    fun getDao(context: Context): AsistenciaDAO = getAsistenciaDao(context)
}
