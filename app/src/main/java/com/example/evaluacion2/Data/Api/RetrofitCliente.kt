package com.example.evaluacion2.Data.Api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitCliente {

    private const val BASE_URL = "http://10.0.2.2/agroalerta_api/"

    //Red movil celu = 10.122.64.246
    //Para que funcione el emulador = 10.0.2.2

    val instancia: AgroAlertaApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AgroAlertaApi::class.java)
    }
}
