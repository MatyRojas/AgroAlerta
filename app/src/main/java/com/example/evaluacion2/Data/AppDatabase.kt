package com.example.evaluacion2.Data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.evaluacion2.Model.RegistroClima
import com.example.evaluacion2.Model.Usuarios
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.Actuador
import com.example.evaluacion2.Model.EventoHistorial
@Database(
    entities = [
        Usuarios::class,
        RegistroClima::class,
        Sensor::class,
        Actuador::class,
        EventoHistorial::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): DAO

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `registro_clima` (
                        `id` INTEGER NOT NULL,
                        `temperatura` REAL NOT NULL,
                        `humedadAire` INTEGER NOT NULL,
                        `humedadSuelo` REAL NOT NULL,
                        `fechaConsulta` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE usuarios ADD COLUMN rol TEXT NOT NULL DEFAULT 'USUARIO'"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS sensores (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                cuartelId TEXT NOT NULL,
                nombre TEXT NOT NULL,
                valor REAL NOT NULL,
                unidad TEXT NOT NULL,
                estado TEXT NOT NULL,
                fechaActualizacion INTEGER NOT NULL
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_sensores_cuartelId_nombre
            ON sensores(cuartelId, nombre)
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS actuadores (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                cuartelId TEXT NOT NULL,
                nombre TEXT NOT NULL,
                activo INTEGER NOT NULL,
                fechaActualizacion INTEGER NOT NULL
            )
            """.trimIndent()
                )

                db.execSQL(
                    """
            CREATE UNIQUE INDEX IF NOT EXISTS
            index_actuadores_cuartelId_nombre
            ON actuadores(cuartelId, nombre)
            """.trimIndent()
                )
            }
        }
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE usuarios ADD COLUMN nombre TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS registro_clima_nuevo (
                cuartelId TEXT NOT NULL,
                temperatura REAL NOT NULL,
                humedadAire INTEGER NOT NULL,
                humedadSuelo REAL NOT NULL,
                fechaConsulta INTEGER NOT NULL,
                PRIMARY KEY(cuartelId)
            )
            """.trimIndent()
                )

                // Conserva la lectura anterior asociándola al cuartel A-01.
                db.execSQL(
                    """
            INSERT INTO registro_clima_nuevo
                (cuartelId, temperatura, humedadAire, humedadSuelo, fechaConsulta)
            SELECT 'A-01', temperatura, humedadAire, humedadSuelo, fechaConsulta
            FROM registro_clima
            WHERE id = 1
            """.trimIndent()
                )

                db.execSQL("DROP TABLE registro_clima")
                db.execSQL(
                    "ALTER TABLE registro_clima_nuevo RENAME TO registro_clima"
                )
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS historial (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                cuartelId TEXT NOT NULL,
                dispositivo TEXT NOT NULL,
                tipo TEXT NOT NULL,
                estadoAnterior TEXT NOT NULL,
                estadoNuevo TEXT NOT NULL,
                fecha INTEGER NOT NULL
            )
            """.trimIndent()
                )
            }
        }
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agroalerta_db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
