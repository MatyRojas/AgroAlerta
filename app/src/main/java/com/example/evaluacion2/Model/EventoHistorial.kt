package com.example.evaluacion2.Model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "historial")
data class EventoHistorial(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val cuartelId: String,
    val dispositivo: String,
    val tipo: String,
    val estadoAnterior: String,
    val estadoNuevo: String,
    val fecha: Long = System.currentTimeMillis()
)