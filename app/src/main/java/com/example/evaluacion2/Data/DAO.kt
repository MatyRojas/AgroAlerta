package com.example.evaluacion2.Data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.evaluacion2.Model.RegistroClima
import com.example.evaluacion2.Model.Usuarios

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
}
