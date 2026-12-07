package com.js.smartvolt.asiste.model.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.js.smartvolt.asiste.model.Asistencia
import com.js.smartvolt.asiste.model.RecuperarUsuario
import com.js.smartvolt.asiste.model.admin.Alerta
import com.js.smartvolt.asiste.model.admin.Faena
import com.js.smartvolt.asiste.model.admin.HoraExtra
import com.js.smartvolt.asiste.model.admin.Turno
import com.js.smartvolt.asiste.model.admin.Usuario

@Database(
    entities = [
        Asistencia::class,
        Usuario::class,
        Alerta::class,
        Turno::class,
        HoraExtra::class,
        Faena::class,
        RecuperarUsuario::class
    ],
    version = 12,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 9, to = 10),
        AutoMigration(from = 10, to = 11)
    ]
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun asistenciaDao(): AsistenciaDAO
    abstract fun usuarioDao(): UsuarioDAO
    abstract fun faenaDao(): FaenaDao
    abstract fun horaExtraDao(): HoraExtraDao
    abstract fun turnoDao(): TurnoDAO
    abstract fun alertaDao(): AlertaDao
}
