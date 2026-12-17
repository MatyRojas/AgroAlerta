package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.evaluacion2.Data.Api.ActuadorApi
import com.example.evaluacion2.Data.Api.ClimaApi
import com.example.evaluacion2.Data.Api.RetrofitCliente
import com.example.evaluacion2.Data.Api.SensorApi
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Model.RegistroClima

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

import java.text.SimpleDateFormat
import java.util.Locale

private val VerdeInicio = Color(0xFF287D46)
private val FondoInicio = Color(0xFFF0F2DF)

private data class CuartelInicio(
    val codigo: String,
    val nombre: String
) {
    val nombreCompleto: String
        get() = "$codigo · $nombre"
}

private val cuartelesInicio = listOf(
    CuartelInicio("A-01", "Los Olivos"),
    CuartelInicio("B-04", "El Maitén"),
    CuartelInicio("C-02", "La Quebrada")
)

private data class CoordenadasCuartel(
    val latitud: Double,
    val longitud: Double
)

private val coordenadasCuarteles = mapOf(
    "A-01" to CoordenadasCuartel(-33.7300, -70.7400),
    "B-04" to CoordenadasCuartel(-33.7100, -70.7200),
    "C-02" to CoordenadasCuartel(-33.7500, -70.7600)
)

private fun textoEstadoInicio(estado: String): String {
    return when (estado) {
        "FUNCIONANDO" -> "Funcionando"
        "CON_FALLA" -> "Con falla"
        "MANTENIMIENTO" -> "En mantenimiento"
        else -> estado
    }
}

@Composable
fun InicioScreen() {

    val context = LocalContext.current

    val dao = remember(context) {
        AppDatabase.getDatabase(context).usuarioDao()
    }

    val api = remember {
        RetrofitCliente.instancia
    }

    var cuartelSeleccionado by remember {
        mutableStateOf(cuartelesInicio.first())
    }

    var menuCuartelesAbierto by remember {
        mutableStateOf(false)
    }

    var clima by remember {
        mutableStateOf<RegistroClima?>(null)
    }

    var cargandoClima by remember {
        mutableStateOf(false)
    }

    var errorClima by remember {
        mutableStateOf(false)
    }

    var sensores by remember {
        mutableStateOf<List<SensorApi>>(emptyList())
    }

    var actuadores by remember {
        mutableStateOf<List<ActuadorApi>>(emptyList())
    }

    var cargandoDispositivos by remember {
        mutableStateOf(true)
    }

    var errorDispositivos by remember {
        mutableStateOf<String?>(null)
    }

    val sistemaAntihieladas = actuadores.find {
        it.nombre == "Sistema anti-heladas"
    }

    LaunchedEffect(cuartelSeleccionado.codigo) {

        val codigo = cuartelSeleccionado.codigo

        cargandoDispositivos = true
        errorDispositivos = null

        sensores = emptyList()
        actuadores = emptyList()

        try {

            val respuestaSensores = withContext(Dispatchers.IO) {
                api.obtenerSensores(codigo)
            }

            val respuestaActuadores = withContext(Dispatchers.IO) {
                api.obtenerActuadores(codigo)
            }

            sensores = respuestaSensores.sensores
            actuadores = respuestaActuadores.actuadores

        } catch (e: Exception) {

            errorDispositivos =
                "No se pudieron cargar los dispositivos: ${e.message}"

        } finally {
            cargandoDispositivos = false
        }

        clima = withContext(Dispatchers.IO) {
            dao.obtenerRegistroClima(codigo)
        }

        val coordenadas = coordenadasCuarteles[codigo]

        if (coordenadas != null) {

            cargandoClima = true
            errorClima = false

            try {

                val respuesta = withContext(Dispatchers.IO) {

                    ClimaApi.crear().obtenerClima(
                        latitud = coordenadas.latitud,
                        longitud = coordenadas.longitud
                    )
                }

                val formatoHora = SimpleDateFormat(
                    "yyyy-MM-dd'T'HH:mm",
                    Locale.getDefault()
                )

                val ahora = System.currentTimeMillis()

                val indiceActual =
                    respuesta.hourly.time.indices.minByOrNull { indice ->

                        val fecha = formatoHora.parse(
                            respuesta.hourly.time[indice]
                        )

                        kotlin.math.abs(
                            (fecha?.time ?: Long.MAX_VALUE) - ahora
                        )
                    }

                if (indiceActual != null) {

                    val lectura = RegistroClima(
                        cuartelId = codigo,
                        temperatura =
                            respuesta.hourly.temperature_2m[indiceActual],

                        humedadAire =
                            respuesta.hourly.relative_humidity_2m[indiceActual],

                        humedadSuelo =
                            respuesta.hourly.soil_moisture_0_to_1cm[
                                indiceActual
                            ] * 100.0,

                        fechaConsulta = ahora
                    )

                    withContext(Dispatchers.IO) {
                        dao.guardarRegistroClima(lectura)
                    }

                    clima = lectura

                } else {
                    errorClima = true
                }

            } catch (e: Exception) {

                errorClima = true

            } finally {
                cargandoClima = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {

        Text(
            text = "Inicio",
            color = Color(0xFF24372B),
            fontSize = 29.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Cuartel seleccionado",
            color = Color.DarkGray,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box {

            OutlinedButton(
                onClick = {
                    menuCuartelesAbierto = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = cuartelSeleccionado.nombreCompleto,
                    modifier = Modifier.weight(1f)
                )

                Text("⌄")
            }

            DropdownMenu(
                expanded = menuCuartelesAbierto,
                onDismissRequest = {
                    menuCuartelesAbierto = false
                }
            ) {

                cuartelesInicio.forEach { cuartel ->

                    DropdownMenuItem(
                        text = {
                            Text(cuartel.nombreCompleto)
                        },
                        onClick = {
                            cuartelSeleccionado = cuartel
                            menuCuartelesAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = cuartelSeleccionado.nombre,
            color = Color(0xFF24372B),
            fontSize = 29.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Spacer(
            modifier = Modifier
                .width(30.dp)
                .height(3.dp)
                .background(
                    VerdeInicio,
                    RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = FondoInicio
            )
        ) {

            Column(
                modifier = Modifier.padding(24.dp)
            ) {

                Text(
                    text = "TEMPERATURA",
                    color = Color(0xFF53604B),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = clima?.let {
                        "${"%.1f".format(Locale.getDefault(), it.temperatura)} °C"
                    } ?: if (cargandoClima) {
                        "Consultando..."
                    } else {
                        "Sin datos"
                    },
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF24372B)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when {
                        cargandoClima ->
                            "Actualizando datos climáticos..."

                        errorClima && clima != null ->
                            "Mostrando última lectura guardada"

                        errorClima ->
                            "No se pudo obtener el clima"

                        clima != null ->
                            "Datos climáticos de Open-Meteo"

                        else ->
                            "Esperando información"
                    },
                    fontSize = 13.sp,
                    color = Color(0xFF596458)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Condiciones del sector",
            fontSize = 19.sp,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        FilaCondicionInicio(
            titulo = "Humedad relativa del aire",
            valor = clima?.let {
                "${it.humedadAire} %"
            } ?: if (cargandoClima) {
                "Consultando..."
            } else {
                "Sin datos"
            }
        )

        HorizontalDivider(color = Color(0xFFDCE4DA))

        FilaCondicionInicio(
            titulo = "Humedad del suelo",
            valor = clima?.let {
                "${"%.1f".format(Locale.getDefault(), it.humedadSuelo)} %"
            } ?: if (cargandoClima) {
                "Consultando..."
            } else {
                "Sin datos"
            }
        )

        HorizontalDivider(color = Color(0xFFDCE4DA))

        FilaCondicionInicio(
            titulo = "Sistema antihieladas",
            valor = sistemaAntihieladas?.let {
                if (it.activo == 1) "Activo" else "Desactivado"
            } ?: if (cargandoDispositivos) {
                "Consultando..."
            } else {
                "Sin datos"
            }
        )

        HorizontalDivider(color = Color(0xFFDCE4DA))

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Estado de sensores",
            fontSize = 19.sp,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (cargandoDispositivos) {

            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

        } else if (errorDispositivos != null) {

            Text(
                text = errorDispositivos!!,
                color = Color(0xFFD32F2F),
                fontSize = 13.sp
            )

        } else if (sensores.isEmpty()) {

            Text(
                text = "No hay sensores registrados en este cuartel.",
                color = Color.Gray
            )

        } else {

            sensores.forEach { sensor ->
                SensorConsultaInicio(sensor)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Estado de actuadores",
            fontSize = 19.sp,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (cargandoDispositivos) {

            Text(
                text = "Consultando actuadores...",
                color = Color.Gray
            )

        } else if (errorDispositivos == null && actuadores.isEmpty()) {

            Text(
                text = "No hay actuadores registrados en este cuartel.",
                color = Color.Gray
            )

        } else if (errorDispositivos == null) {

            actuadores.forEach { actuador ->
                ActuadorConsultaInicio(actuador)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun SensorConsultaInicio(sensor: SensorApi) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        shape = RoundedCornerShape(16.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {

            Text(
                text = sensor.nombre,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24372B)
            )

            Text(
                text = "${sensor.valor} ${sensor.unidad}",
                color = VerdeInicio,
                fontSize = 18.sp
            )

            Text(
                text = "Estado: ${textoEstadoInicio(sensor.estado)}",
                color = when (sensor.estado) {
                    "FUNCIONANDO" -> VerdeInicio
                    "CON_FALLA" -> Color(0xFFD32F2F)
                    "MANTENIMIENTO" -> Color(0xFFE65100)
                    else -> Color.Gray
                },
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun ActuadorConsultaInicio(actuador: ActuadorApi) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        shape = RoundedCornerShape(16.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = actuador.nombre,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24372B),
                modifier = Modifier.weight(1f)
            )

            Text(
                text = if (actuador.activo == 1) {
                    "Activo"
                } else {
                    "Desactivado"
                },

                color = if (actuador.activo == 1) {
                    VerdeInicio
                } else {
                    Color(0xFFD32F2F)
                },

                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}


@Composable
private fun FilaCondicionInicio(
    titulo: String,
    valor: String
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),

        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = titulo,
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Text(
            text = valor,
            fontSize = 14.sp,
            color = VerdeInicio
        )
    }
}
