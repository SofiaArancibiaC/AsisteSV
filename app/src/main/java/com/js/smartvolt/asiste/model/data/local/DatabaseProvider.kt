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

    private val MIGRACION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE usuario ADD COLUMN preguntaSeguridad TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE usuario ADD COLUMN respuestaSeguridadHash TEXT NOT NULL DEFAULT ''")
        }
    }

    private fun database(context: Context): AppDatabase {
        if (db == null) {
            db = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "asiste.db"
            )
                .addMigrations(MIGRACION_6_7, MIGRACION_7_8, MIGRACION_8_9, MIGRACION_9_10)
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
