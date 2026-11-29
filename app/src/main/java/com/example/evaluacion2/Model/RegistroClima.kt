package com.example.evaluacion2.Model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registro_clima")
data class RegistroClima(
    @PrimaryKey
    val cuartelId: String,
    val temperatura: Double,
    val humedadAire: Int,
    val humedadSuelo: Double,
    val fechaConsulta: Long
)