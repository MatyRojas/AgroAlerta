package com.example.evaluacion2.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.evaluacion2.Model.RegistroClima
import com.example.evaluacion2.Model.Usuarios
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.Actuador
import kotlinx.coroutines.flow.Flow

@Dao
interface DAO {

    @Insert
    suspend fun registrarUsuario(usuario: Usuarios)

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun buscarPorEmail(email: String): Usuarios?

    @Query(
        "SELECT * FROM usuarios " +
                "WHERE email = :email AND password = :password LIMIT 1"
    )
    suspend fun login(email: String, password: String): Usuarios?

    // Caché meteorológica
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarRegistroClima(registro: RegistroClima)

    @Query("SELECT * FROM registro_clima WHERE id = 1 LIMIT 1")
    suspend fun obtenerUltimoRegistroClima(): RegistroClima?

    // Sensores

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarSensor(sensor: Sensor)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarSensorSiNoExiste(sensor: Sensor): Long

    @Query("SELECT * FROM sensores WHERE cuartelId = :cuartelId ORDER BY nombre")
    fun observarSensores(cuartelId: String): Flow<List<Sensor>>

    @Query("""
    UPDATE sensores
    SET estado = :estado,
        fechaActualizacion = :fecha
    WHERE id = :id
""")
    suspend fun actualizarEstadoSensor(
        id: Int,
        estado: String,
        fecha: Long
    )

// Actuadores

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarActuador(actuador: Actuador)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarActuadorSiNoExiste(actuador: Actuador): Long

    @Query("SELECT * FROM actuadores WHERE cuartelId = :cuartelId ORDER BY nombre")
    fun observarActuadores(cuartelId: String): Flow<List<Actuador>>

    @Query("""
    UPDATE actuadores
    SET activo = :activo,
        fechaActualizacion = :fecha
    WHERE id = :id
""")
    suspend fun actualizarEstadoActuador(
        id: Int,
        activo: Boolean,
        fecha: Long
    )
}
