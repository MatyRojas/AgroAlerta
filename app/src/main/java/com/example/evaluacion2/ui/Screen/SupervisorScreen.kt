package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Model.Actuador
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.EventoHistorial
import kotlinx.coroutines.launch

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

    val scope = rememberCoroutineScope()

    var cuartelSeleccionado by remember {
        mutableStateOf("A-01")
    }

    var selectorAbierto by remember {
        mutableStateOf(false)
    }

    val sensoresFlow = remember(dao, cuartelSeleccionado) {
        dao.observarSensores(cuartelSeleccionado)
    }

    val actuadoresFlow = remember(dao, cuartelSeleccionado) {
        dao.observarActuadores(cuartelSeleccionado)
    }

    val sensores by sensoresFlow.collectAsState(initial = emptyList())
    val actuadores by actuadoresFlow.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Panel de supervisión",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Monitoreo general del predio agrícola",
                color = Color.Gray
            )
        }

        // Selector de cuartel
        item {
            Text(
                text = "Seleccionar cuartel",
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

        // Parámetros de sensores
        item {
            Text(
                text = "Parámetros de sensores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (sensores.isEmpty()) {
            item {
                CircularProgressIndicator()
            }
        }

        items(
            items = sensores,
            key = { sensor -> "sensor_${sensor.id}" }
        ) { sensor ->
            SensorSupervisorCard(sensor)
        }

        // Alertas de sensores, reemplaza la alerta de helada
        item {
            Text(
                text = "Alertas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (sensores.any { it.estado != "FUNCIONANDO" }) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Mantenimiento requerido",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )

                        sensores
                            .filter { it.estado != "FUNCIONANDO" }
                            .forEach { sensor ->
                                Text(
                                    "${sensor.nombre}: " +
                                            estadoSensorSupervisor(sensor.estado)
                                )
                            }
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "No hay sensores que requieran mantenimiento.",
                    color = Color.Gray
                )
            }
        }

        // Control de actuadores
        item {
            Text(
                text = "Control de actuadores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Puedes activar o desactivar los dispositivos del cuartel.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (actuadores.isEmpty()) {
            item {
                CircularProgressIndicator()
            }
        }

        items(
            items = actuadores,
            key = { actuador -> "actuador_${actuador.id}" }
        ) { actuador ->
            ActuadorSupervisorCard(
                actuador = actuador,
                cuartel = cuartelSeleccionado,
                onCambio = { nuevoEstado ->
                    scope.launch {
                        if (actuador.activo != nuevoEstado) {
                            val fecha = System.currentTimeMillis()

                            dao.insertarEventoHistorial(
                                EventoHistorial(
                                    cuartelId = cuartelSeleccionado,
                                    dispositivo = actuador.nombre,
                                    tipo = "Actuador",
                                    estadoAnterior = if (actuador.activo) "Activo" else "Desactivado",
                                    estadoNuevo = if (nuevoEstado) "Activo" else "Desactivado",
                                    fecha = fecha
                                )
                            )

                            dao.actualizarEstadoActuador(
                                id = actuador.id,
                                activo = nuevoEstado,
                                fecha = fecha
                            )
                        }
                    }
                }
            )
        }

        item {
            Text(
                text = "Los controles son demostrativos y no están conectados a dispositivos físicos.",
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
                text = sensor.nombre,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Lectura: ${sensor.valor} ${sensor.unidad}",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF287D46)
            )

            Text(
                text = "Estado: ${estadoSensorSupervisor(sensor.estado)}",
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
private fun ActuadorSupervisorCard(
    actuador: Actuador,
    cuartel: String,
    onCambio: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = actuador.nombre,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "$cuartel - ${nombreCuartelSupervisor(cuartel)}",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = if (actuador.activo) "Activo" else "Desactivado",
                    color = if (actuador.activo) {
                        Color(0xFF287D46)
                    } else {
                        Color(0xFFD32F2F)
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            Switch(
                checked = actuador.activo,
                onCheckedChange = onCambio
            )
        }
    }
}