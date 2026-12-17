package com.example.evaluacion2.Data.Api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class RespuestaCuarteles(
    val success: Boolean,
    val cuarteles: List<CuartelApi>
)

data class CuartelApi(
    val id: String,
    val nombre: String
)

// SENSORES
data class RespuestaSensores(
    val success: Boolean,
    val total: Int,
    val sensores: List<SensorApi>
)

data class SensorApi(
    val id: Int,
    val cuartelId: String,
    val nombre: String,
    val valor: Double,
    val unidad: String,
    val estado: String,
    val fechaActualizacion: Long
)

// ACTUADORES
data class RespuestaActuadores(
    val success: Boolean,
    val total: Int,
    val actuadores: List<ActuadorApi>
)

data class ActuadorApi(
    val id: Int,
    val cuartelId: String,
    val nombre: String,
    val activo: Int,
    val fechaActualizacion: Long
)

// HISTORIAL
data class RespuestaHistorial(
    val success: Boolean,
    val total: Int,
    val eventos: List<EventoApi>
)

data class EventoApi(
    val id: Int,
    val cuartelId: String,
    val dispositivo: String,
    val tipo: String,
    val estadoAnterior: String,
    val estadoNuevo: String,
    val fecha: Long
)

// RESPUESTA DE ACTUALIZACIONES
data class RespuestaActualizacion(
    val success: Boolean,
    val mensaje: String,
    val id: Int,
    val activo: Int? = null,
    val estado: String? = null
)

// DATOS PARA ENVIAR AL SERVIDOR
data class ActualizarSensorRequest(
    val id: Int,
    val estado: String
)

data class ActualizarActuadorRequest(
    val id: Int,
    val activo: Int
)

// REGISTRO DE USUARIOS
data class RegistroUsuarioRequest(
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String
)

data class RespuestaRegistroUsuario(
    val success: Boolean,
    val mensaje: String,
    val id: String? = null
)

// LOGIN

data class LoginUsuarioRequest(
    val email: String,
    val password: String
)

data class UsuarioLoginApi(
    val id: Int,
    val nombre: String,
    val email: String,
    val rol: String
)

data class RespuestaLoginUsuario(
    val success: Boolean,
    val mensaje: String,
    val usuario: UsuarioLoginApi? = null
)


interface AgroAlertaApi {

    @GET("cuarteles.php")
    suspend fun obtenerCuarteles(): RespuestaCuarteles

    @GET("sensores.php")
    suspend fun obtenerSensores(
        @Query("cuartelId") cuartelId: String? = null
    ): RespuestaSensores

    @GET("actuadores.php")
    suspend fun obtenerActuadores(
        @Query("cuartelId") cuartelId: String? = null
    ): RespuestaActuadores

    @GET("historial.php")
    suspend fun obtenerHistorial(
        @Query("cuartelId") cuartelId: String? = null
    ): RespuestaHistorial

    @POST("actualizar_sensor.php")
    suspend fun actualizarSensor(
        @Body datos: ActualizarSensorRequest
    ): RespuestaActualizacion

    @POST("actualizar_actuador.php")
    suspend fun actualizarActuador(
        @Body datos: ActualizarActuadorRequest
    ): RespuestaActualizacion

    // REGISTRAR USUARIO
    @POST("registrar_usuario.php")
    suspend fun registrarUsuario(
        @Body datos: RegistroUsuarioRequest
    ): RespuestaRegistroUsuario

    //  INGRESAR
    @POST("login.php")
    suspend fun iniciarSesion(
        @Body datos: LoginUsuarioRequest
    ): RespuestaLoginUsuario

}
