 package com.example.evaluacion2.Data.Api

data class Clima(
    val hourly: DatosHorarios
)

data class DatosHorarios(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val relative_humidity_2m: List<Int>,
    val soil_moisture_0_to_1cm: List<Double>
)
