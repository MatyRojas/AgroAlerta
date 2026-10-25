package com.example.evaluacion2.Data.Api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {

    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double = -33.73,
        @Query("longitude") longitud: Double = -70.74,
        @Query("hourly") variables: String =
            "temperature_2m,relative_humidity_2m,soil_moisture_0_to_1cm",
        @Query("timezone") zonaHoraria: String = "auto"
    ): Clima

    companion object {
        fun crear(): ClimaApi {
            return Retrofit.Builder()
                .baseUrl("https://api.open-meteo.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ClimaApi::class.java)
        }
    }
}