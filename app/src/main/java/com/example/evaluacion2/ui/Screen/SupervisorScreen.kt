package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Data.InicializadorDispositivos
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.Actuador

private val cuartelesSupervisor = listOf(
    "A-01",
    "B-04",
    "C-02"
)

private fun nombreCuartelSupervisor(id: String): String {
    return when (id) {
        "A-01" -> "Los Olivos"
        "B-04" -> "El Maitén"
        "C-02" -> "La Quebrada"
        else -> id
    }
}

private fun estadoSensorSupervisor(estado: String): String {
    return when (estado) {
        "FUNCIONANDO" -> "Funcionando"
        "CON_FALLA" -> "Con falla"
        "MANTENIMIENTO" -> "En mantenimiento"
        else -> estado
    }
}

@Composable
fun SupervisorScreen() {

    val context = LocalContext.current

    val dao = remember(context) {
        AppDatabase.getDatabase(context).usuarioDao()
    }

    var cuartelSeleccionado by remember {
        mutableStateOf("A-01")
    }

    var selectorAbierto by remember {
        mutableStateOf(false)
    }

    // Garantizar que existan los dispositivos.
    LaunchedEffect(Unit) {
        InicializadorDispositivos.inicializar(context)
    }

    // Consultar los mismos datos que utiliza Técnico.
    val sensoresFlow = remember(dao, cuartelSeleccionado) {
        dao.observarSensores(cuartelSeleccionado)
    }

    val actuadoresFlow = remember(dao, cuartelSeleccionado) {
        dao.observarActuadores(cuartelSeleccionado)
    }

    val sensores by sensoresFlow.collectAsState(initial = emptyList())
    val actuadores by actuadoresFlow.collectAsState(initial = emptyList())

    val temperatura = sensores.find {
        it.nombre == "Temperatura"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            Text(
                "Panel de supervisión",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Monitoreo general del predio agrícola",
                color = Color.Gray
            )
        }

        // Selector de cuartel
        item {
            Text(
                "Seleccionar cuartel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Box {
                OutlinedButton(
                    onClick = {
                        selectorAbierto = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "$cuartelSeleccionado - " +
                                nombreCuartelSupervisor(cuartelSeleccionado)
                    )
                }

                DropdownMenu(
                    expanded = selectorAbierto,
                    onDismissRequest = {
                        selectorAbierto = false
                    }
                ) {
                    cuartelesSupervisor.forEach { cuartel ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "$cuartel - ${nombreCuartelSupervisor(cuartel)}"
                                )
                            },
                            onClick = {
                                cuartelSeleccionado = cuartel
                                selectorAbierto = false
                            }
                        )
                    }
                }
            }
        }

        // Sensores
        item {
            Text(
                "Lecturas de sensores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (sensores.isEmpty()) {
            item {
                CircularProgressIndicator()
            }
        }

        // Claves únicas para sensores
        items(
            sensores,
            key = { sensor -> "sensor_${sensor.id}" }
        ) { sensor ->
            SensorSupervisorCard(sensor)
        }

        // Alertas
        item {
            Text(
                "Alertas y condiciones",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (temperatura != null && temperatura.valor <= 3.0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Atención: riesgo de helada",
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "${cuartelSeleccionado} - " +
                                    "${nombreCuartelSupervisor(cuartelSeleccionado)}: " +
                                    "temperatura de ${temperatura.valor} °C."
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    "No se detectan condiciones de helada según la lectura actual.",
                    color = Color.Gray
                )
            }
        }

        // Actuadores
        item {
            Text(
                "Estado de actuadores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (actuadores.isEmpty()) {
            item {
                CircularProgressIndicator()
            }
        }

        // Claves únicas para actuadores
        items(
            actuadores,
            key = { actuador -> "actuador_${actuador.id}" }
        ) { actuador ->
            ActuadorSupervisorCard(actuador)
        }

        item {
            Text(
                "Información representativa para supervisión. " +
                        "Los datos son simulados y no corresponden a telemetría real.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SensorSupervisorCard(sensor: Sensor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                sensor.nombre,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${sensor.valor} ${sensor.unidad}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF287D46)
            )

            Text(
                "Estado: ${estadoSensorSupervisor(sensor.estado)}",
                color = when (sensor.estado) {
                    "FUNCIONANDO" -> Color(0xFF287D46)
                    "CON_FALLA" -> Color(0xFFD32F2F)
                    "MANTENIMIENTO" -> Color(0xFFE65100)
                    else -> Color.Gray
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ActuadorSupervisorCard(actuador: Actuador) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                actuador.nombre,
                fontWeight = FontWeight.Bold
            )

            Text(
                if (actuador.activo) "Activo" else "Inactivo",
                color = if (actuador.activo) {
                    Color(0xFF287D46)
                } else {
                    Color(0xFFD32F2F)
                },
                fontWeight = FontWeight.Bold
            )
        }
    }
}
