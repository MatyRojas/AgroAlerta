package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Data.InicializadorDispositivos
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.Actuador

private val VerdeDetalle = Color(0xFF287D46)
private val FondoDetalle = Color(0xFFF0F2DF)

private fun codigoCuartel(nombre: String): String {
    return nombre.substringBefore("·").trim()
}

private fun nombreVisible(nombre: String): String {
    return nombre.substringAfter("·", nombre).trim()
}

private fun textoEstadoSensor(estado: String): String {
    return when (estado) {
        "FUNCIONANDO" -> "Funcionando"
        "CON_FALLA" -> "Con falla"
        "MANTENIMIENTO" -> "En mantenimiento"
        else -> estado
    }
}

@Composable
fun DetalleCuartelScreen(
    nombreCuartel: String,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    val dao = remember(context) {
        AppDatabase.getDatabase(context).usuarioDao()
    }

    val codigo = codigoCuartel(nombreCuartel)

    LaunchedEffect(Unit) {
        InicializadorDispositivos.inicializar(context)
    }

    val sensoresFlow = remember(dao, codigo) {
        dao.observarSensores(codigo)
    }

    val actuadoresFlow = remember(dao, codigo) {
        dao.observarActuadores(codigo)
    }

    val sensores by sensoresFlow.collectAsState(initial = emptyList())
    val actuadores by actuadoresFlow.collectAsState(initial = emptyList())

    val temperatura = sensores.find {
        it.nombre == "Temperatura"
    }

    val humedad = sensores.find {
        it.nombre == "Humedad relativa"
    }

    val sistemaAntihieladas = actuadores.find {
        it.nombre == "Sistema anti-heladas"
    }

    Scaffold(
        containerColor = Color.White
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = onVolver
            ) {
                Text(
                    "← Volver a cuarteles",
                    color = VerdeDetalle,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(18.dp))

            Text(
                "Cuartel $codigo",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                nombreVisible(nombreCuartel),
                color = Color(0xFF24372B),
                fontSize = 29.sp
            )

            Spacer(Modifier.height(10.dp))

            Spacer(
                Modifier
                    .width(30.dp)
                    .height(3.dp)
                    .background(
                        VerdeDetalle,
                        RoundedCornerShape(4.dp)
                    )
            )

            Spacer(Modifier.height(24.dp))

            // Temperatura
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = FondoDetalle
                )
            ) {
                Column(
                    Modifier.padding(24.dp)
                ) {
                    Text(
                        "TEMPERATURA",
                        color = Color(0xFF53604B),
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        temperatura?.let {
                            "${it.valor} ${it.unidad}"
                        } ?: "Sin datos",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        temperatura?.let {
                            textoEstadoSensor(it.estado)
                        } ?: "Esperando información",
                        fontSize = 13.sp,
                        color = Color(0xFF596458)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Condiciones del sector",
                fontSize = 19.sp,
                color = Color(0xFF24372B)
            )

            Spacer(Modifier.height(12.dp))

            FilaCondicion(
                titulo = "Humedad relativa del aire",
                valor = humedad?.let {
                    "${it.valor} ${it.unidad}"
                } ?: "Sin datos"
            )

            HorizontalDivider(color = Color(0xFFDCE4DA))

            FilaCondicion(
                titulo = "Sistema antihieladas",
                valor = sistemaAntihieladas?.let {
                    if (it.activo) "Activo" else "Desactivado"
                } ?: "Sin datos"
            )

            HorizontalDivider(color = Color(0xFFDCE4DA))

            Spacer(Modifier.height(24.dp))

            // Sensores
            Text(
                "Estado de sensores",
                fontSize = 19.sp,
                color = Color(0xFF24372B)
            )

            Spacer(Modifier.height(12.dp))

            if (sensores.isEmpty()) {
                Text("Cargando sensores...")
            }

            sensores.forEach { sensor ->
                SensorConsultaCard(sensor)
            }

            Spacer(Modifier.height(20.dp))

            // Actuadores
            Text(
                "Estado de actuadores",
                fontSize = 19.sp,
                color = Color(0xFF24372B)
            )

            Spacer(Modifier.height(12.dp))

            if (actuadores.isEmpty()) {
                Text("Cargando actuadores...")
            }

            actuadores.forEach { actuador ->
                ActuadorConsultaCard(actuador)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SensorConsultaCard(sensor: Sensor) {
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
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                sensor.nombre,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24372B)
            )

            Text(
                "${sensor.valor} ${sensor.unidad}",
                color = VerdeDetalle,
                fontSize = 18.sp
            )

            Text(
                "Estado: ${textoEstadoSensor(sensor.estado)}",
                color = when (sensor.estado) {
                    "FUNCIONANDO" -> VerdeDetalle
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
private fun ActuadorConsultaCard(actuador: Actuador) {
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
                actuador.nombre,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24372B),
                modifier = Modifier.weight(1f)
            )

            Text(
                if (actuador.activo) "Activo" else "Desactivado",
                color = if (actuador.activo) {
                    VerdeDetalle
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
private fun FilaCondicion(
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
            titulo,
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Text(
            valor,
            fontSize = 14.sp,
            color = VerdeDetalle
        )
    }
}
