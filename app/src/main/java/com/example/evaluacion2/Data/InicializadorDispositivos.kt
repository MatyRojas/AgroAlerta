package com.example.evaluacion2.Data

import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.Actuador
import android.content.Context

object InicializadorDispositivos {
    suspend fun inicializar(context: Context) {
        val db = AppDatabase.getDatabase(context)
        inicializar(db.usuarioDao())
    }

    suspend fun inicializar(dao: DAO) {

        val cuarteles = listOf(
            "A-01",
            "B-04",
            "C-02"
        )

        for (cuartel in cuarteles) {

            val sensores = listOf(
                Sensor(
                    cuartelId = cuartel,
                    nombre = "Temperatura",
                    valor = when (cuartel) {
                        "A-01" -> 8.4
                        "B-04" -> 2.1
                        else -> 12.6
                    },
                    unidad = "°C"
                ),
                Sensor(
                    cuartelId = cuartel,
                    nombre = "Humedad del suelo",
                    valor = 45.0,
                    unidad = "%"
                ),
                Sensor(
                    cuartelId = cuartel,
                    nombre = "Humedad relativa",
                    valor = when (cuartel) {
                        "A-01" -> 72.0
                        "B-04" -> 65.0
                        else -> 58.0
                    },
                    unidad = "%"
                ),
                Sensor(
                    cuartelId = cuartel,
                    nombre = "Radiación solar",
                    valor = 650.0,
                    unidad = "W/m²"
                ),
                Sensor(
                    cuartelId = cuartel,
                    nombre = "Nivel de estanque",
                    valor = 80.0,
                    unidad = "%"
                ),
                Sensor(
                    cuartelId = cuartel,
                    nombre = "Caudal",
                    valor = 25.0,
                    unidad = "L/min"
                )
            )

            for (sensor in sensores) {
                dao.insertarSensorSiNoExiste(sensor)
            }

            val actuadores = listOf(
                Actuador(
                    cuartelId = cuartel,
                    nombre = "Electroválvula",
                    activo = true
                ),
                Actuador(
                    cuartelId = cuartel,
                    nombre = "Bomba de impulsión",
                    activo = true
                ),
                Actuador(
                    cuartelId = cuartel,
                    nombre = "Sistema anti-heladas",
                    activo = false
                )
            )

            for (actuador in actuadores) {
                dao.insertarActuadorSiNoExiste(actuador)
            }
        }
    }
}
