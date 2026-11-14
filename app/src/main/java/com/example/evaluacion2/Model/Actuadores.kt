package com.example.evaluacion2.Model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "actuadores",
    indices = [
        Index(
            value = ["cuartelId", "nombre"],
            unique = true
        )
    ]
)
data class Actuador(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cuartelId: String,
    val nombre: String,
    val activo: Boolean = false,
    val fechaActualizacion: Long = System.currentTimeMillis()
)