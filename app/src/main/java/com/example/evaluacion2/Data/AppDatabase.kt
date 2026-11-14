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
@Database(
    entities = [
        Usuarios::class,
        RegistroClima::class,
        Sensor::class,
        Actuador::class
    ],
    version = 5,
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
                        MIGRATION_4_5
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
