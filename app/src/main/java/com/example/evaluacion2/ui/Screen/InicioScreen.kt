package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evaluacion2.Data.Api.ClimaApi
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Model.RegistroClima
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val VerdeAgro = Color(0xFF287D46)
private val FondoAgro = Color(0xFFF7F8F5)

@Composable
fun InicioScreen() {

    val context = LocalContext.current
    val dao = remember {
        AppDatabase.getDatabase(context).usuarioDao()
    }

    var temperatura by remember { mutableStateOf<Double?>(null) }
    var humedadAire by remember { mutableStateOf<Int?>(null) }
    var humedadSuelo by remember { mutableStateOf<Double?>(null) }
    var fechaConsulta by remember { mutableStateOf<Long?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var usandoCache by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {

        val registroGuardado = withContext(Dispatchers.IO) {
            dao.obtenerUltimoRegistroClima()
        }

        if (registroGuardado != null) {
            temperatura = registroGuardado.temperatura
            humedadAire = registroGuardado.humedadAire
            humedadSuelo = registroGuardado.humedadSuelo
            fechaConsulta = registroGuardado.fechaConsulta
            usandoCache = true
        }

        try {
            val clima = withContext(Dispatchers.IO) {
                ClimaApi.crear().obtenerClima()
            }

            val horaActual = clima.hourly.time.indices.firstOrNull {
                it < clima.hourly.temperature_2m.size &&
                        it < clima.hourly.relative_humidity_2m.size &&
                        it < clima.hourly.soil_moisture_0_to_1cm.size
            }

            if (horaActual != null) {
                val temperaturaNueva =
                    clima.hourly.temperature_2m[horaActual]

                val humedadAireNueva =
                    clima.hourly.relative_humidity_2m[horaActual]

                val humedadSueloNueva =
                    clima.hourly.soil_moisture_0_to_1cm[horaActual]

                val fechaNueva = System.currentTimeMillis()

                withContext(Dispatchers.IO) {
                    dao.guardarRegistroClima(
                        RegistroClima(
                            temperatura = temperaturaNueva,
                            humedadAire = humedadAireNueva,
                            humedadSuelo = humedadSueloNueva,
                            fechaConsulta = fechaNueva
                        )
                    )
                }

                temperatura = temperaturaNueva
                humedadAire = humedadAireNueva
                humedadSuelo = humedadSueloNueva
                fechaConsulta = fechaNueva
                usandoCache = false
                error = null
            } else {
                error = if (registroGuardado != null) {
                    "No se recibieron datos nuevos. Mostrando la última lectura guardada."
                } else {
                    "La API no entregó datos disponibles."
                }
            }

        } catch (e: Exception) {
            error = if (registroGuardado != null) {
                "Sin conexión. Mostrando la última lectura guardada."
            } else {
                "No se pudieron cargar los datos y aún no hay lecturas guardadas."
            }
        } finally {
            cargando = false
        }
    }

    val fechaFormateada = fechaConsulta?.let {
        SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date(it))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoAgro)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {

        Text(
            text = "01",
            color = VerdeAgro,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Resumen general del predio",
            color = VerdeAgro,
            fontSize = 14.sp
        )

        Text(
            text = "Inicio",
            fontSize = 32.sp,
            color = Color(0xFF202820)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (
                    error != null && temperatura == null
                ) {
                    Color(0xFFFFF0E5)
                } else {
                    Color(0xFFEAF1E7)
                }
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp)
            ) {
                Text(
                    text = "ESTADO GENERAL",
                    fontSize = 11.sp,
                    color = VerdeAgro
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {
                        cargando && temperatura == null ->
                            "Consultando datos..."
                        error != null && temperatura != null ->
                            "Última lectura disponible"
                        error != null ->
                            "Datos no disponibles"
                        else ->
                            "Datos meteorológicos recibidos"
                    },
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF24372B)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = when {
                        cargando && temperatura == null ->
                            "Conectando con el servicio meteorológico."
                        fechaFormateada != null && usandoCache ->
                            "Lectura guardada: $fechaFormateada"
                        fechaFormateada != null ->
                            "Última consulta correcta: $fechaFormateada"
                        else ->
                            "Aún no hay lecturas meteorológicas guardadas."
                    },
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Condiciones ambientales",
            fontSize = 19.sp,
            color = Color(0xFF202820)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {

                Text(
                    text = "Humedad del suelo",
                    color = Color.DarkGray
                )

                Text(
                    text = humedadSuelo?.let {
                        "%.3f m³/m³".format(Locale.US, it)
                    } ?: if (cargando) "Cargando..." else "No disponible",
                    fontSize = 23.sp,
                    color = VerdeAgro
                )

                HorizontalDivider(color = FondoAgro)

                Text(
                    text = "Temperatura",
                    color = Color.DarkGray
                )

                Text(
                    text = temperatura?.let {
                        "%.1f °C".format(Locale.US, it)
                    } ?: if (cargando) "Cargando..." else "No disponible",
                    fontSize = 23.sp,
                    color = VerdeAgro
                )

                HorizontalDivider(color = FondoAgro)

                Text(
                    text = "Humedad relativa del aire",
                    color = Color.DarkGray
                )

                Text(
                    text = humedadAire?.let {
                        "$it %"
                    } ?: if (cargando) "Cargando..." else "No disponible",
                    fontSize = 23.sp,
                    color = VerdeAgro
                )
            }
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = error!!,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }
    }
}
