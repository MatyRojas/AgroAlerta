package com.example.evaluacion2.Model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "usuarios")
data class Usuarios(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val email: String,
    val password: String,
    val rol: String = "USUARIO",
    @ColumnInfo(defaultValue = "''")
    val nombre: String = ""
)
