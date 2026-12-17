package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.Api.ActualizarActuadorRequest
import com.example.evaluacion2.Data.Api.ActuadorApi
import com.example.evaluacion2.Data.Api.RetrofitCliente
import com.example.evaluacion2.Data.Api.SensorApi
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

    val scope = rememberCoroutineScope()
    val api = remember { RetrofitCliente.instancia }

    var cuartelSeleccionado by remember {
        mutableStateOf("A-01")
    }

    var selectorAbierto by remember {
        mutableStateOf(false)
    }

    var sensores by remember {
        mutableStateOf<List<SensorApi>>(emptyList())
    }

    var actuadores by remember {
        mutableStateOf<List<ActuadorApi>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var actuadorActualizandoId by remember {
        mutableStateOf<Int?>(null)
    }

    LaunchedEffect(cuartelSeleccionado) {
        cargando = true
        error = null

        try {
            val respuestaSensores =
                api.obtenerSensores(cuartelSeleccionado)

            val respuestaActuadores =
                api.obtenerActuadores(cuartelSeleccionado)

            sensores = respuestaSensores.sensores
            actuadores = respuestaActuadores.actuadores

        } catch (e: Exception) {
            error = "No se pudieron cargar los datos: ${e.message}"
        } finally {
            cargando = false
        }
    }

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
        if (error != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE)
                    )
                ) {
                    Text(
                        text = error!!,
                        modifier = Modifier.padding(16.dp),
                        color = Color(0xFFD32F2F)
                    )
                }
            }
        }

        item {
            Text(
                text = "Parámetros de sensores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (cargando) {
            item {
                CircularProgressIndicator()
            }
        } else if (sensores.isEmpty()) {
            item {
                Text("No hay sensores registrados en este cuartel.")
            }
        }

        items(
            items = sensores,
            key = { sensor -> "sensor_${sensor.id}" }
        ) { sensor ->
            SensorSupervisorCard(sensor)
        }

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
        } else if (!cargando) {
            item {
                Text(
                    text = "No hay sensores que requieran mantenimiento.",
                    color = Color.Gray
                )
            }
        }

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

        if (!cargando && actuadores.isEmpty()) {
            item {
                Text("No hay actuadores registrados en este cuartel.")
            }
        }

        items(
            items = actuadores,
            key = { actuador -> "actuador_${actuador.id}" }
        ) { actuador ->
        // CAMBIAR ACTUADORES
            ActuadorSupervisorCard(
                actuador = actuador,
                cuartel = cuartelSeleccionado,
                actualizando = actuadorActualizandoId == actuador.id,
                onCambio = { nuevoEstado ->

                    scope.launch {
                        if (actuador.activo != if (nuevoEstado) 1 else 0) {

                            actuadorActualizandoId = actuador.id
                            error = null

                            try {
                                val respuesta = api.actualizarActuador(
                                    ActualizarActuadorRequest(
                                        id = actuador.id,
                                        activo = if (nuevoEstado) 1 else 0
                                    )
                                )

                                if (respuesta.success) {
                                    actuadores = actuadores.map { actual ->
                                        if (actual.id == actuador.id) {
                                            actual.copy(
                                                activo = if (nuevoEstado) 1 else 0
                                            )
                                        } else {
                                            actual
                                        }
                                    }
                                } else {
                                    error = respuesta.mensaje
                                }

                            } catch (e: Exception) {
                                error = "No se pudo actualizar el actuador: ${e.message}"
                            } finally {
                                actuadorActualizandoId = null
                            }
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
private fun SensorSupervisorCard(sensor: SensorApi) {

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
    actuador: ActuadorApi,
    cuartel: String,
    actualizando: Boolean,
    onCambio: (Boolean) -> Unit
) {
    val activo = actuador.activo == 1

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
                    text = if (activo) "Activo" else "Desactivado",
                    color = if (activo) {
                        Color(0xFF287D46)
                    } else {
                        Color(0xFFD32F2F)
                    },
                    fontWeight = FontWeight.Bold
                )
            }

            if (actualizando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Switch(
                    checked = activo,
                    onCheckedChange = onCambio
                )
            }
        }
    }
}