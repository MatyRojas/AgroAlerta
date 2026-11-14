package com.example.evaluacion2.Model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sensores",
    indices = [
        Index(
            value = ["cuartelId", "nombre"],
            unique = true
        )
    ]
)
data class Sensor(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cuartelId: String,
    val nombre: String,
    val valor: Double,
    val unidad: String,
    val estado: String = "FUNCIONANDO",
    val fechaActualizacion: Long = System.currentTimeMillis()
)
