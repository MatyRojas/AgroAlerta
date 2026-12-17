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
import com.example.evaluacion2.Data.Api.ActualizarSensorRequest
import com.example.evaluacion2.Data.Api.RetrofitCliente
import com.example.evaluacion2.Data.Api.SensorApi
import kotlinx.coroutines.launch

private val cuartelesTecnico = listOf(
    "A-01",
    "B-04",
    "C-02"
)

private fun nombreCuartelTecnico(id: String): String {
    return when (id) {
        "A-01" -> "Los Olivos"
        "B-04" -> "El Maitén"
        "C-02" -> "La Quebrada"
        else -> id
    }
}

private fun colorEstadoTecnico(estado: String): Color {
    return when (estado) {
        "FUNCIONANDO" -> Color(0xFF287D46)
        "CON_FALLA" -> Color(0xFFD32F2F)
        "MANTENIMIENTO" -> Color(0xFFE65100)
        else -> Color.Gray
    }
}

private fun textoEstadoTecnico(estado: String): String {
    return when (estado) {
        "FUNCIONANDO" -> "Funcionando"
        "CON_FALLA" -> "Con falla"
        "MANTENIMIENTO" -> "En mantenimiento"
        else -> estado
    }
}

@Composable
fun TecnicoScreen() {

    val api = remember { RetrofitCliente.instancia }
    val scope = rememberCoroutineScope()

    var cuartelSeleccionado by remember {
        mutableStateOf("A-01")
    }

    var selectorAbierto by remember {
        mutableStateOf(false)
    }

    var sensores by remember {
        mutableStateOf<List<SensorApi>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var sensorActualizandoId by remember {
        mutableStateOf<Int?>(null)
    }

    LaunchedEffect(cuartelSeleccionado) {

        cargando = true
        error = null

        try {
            val respuesta = api.obtenerSensores(cuartelSeleccionado)

            sensores = respuesta.sensores

        } catch (e: Exception) {
            error = "No se pudieron cargar los sensores: ${e.message}"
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
                text = "Panel técnico",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Monitoreo y mantenimiento de sensores",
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
                                nombreCuartelTecnico(cuartelSeleccionado)
                    )
                }

                DropdownMenu(
                    expanded = selectorAbierto,
                    onDismissRequest = {
                        selectorAbierto = false
                    }
                ) {
                    cuartelesTecnico.forEach { cuartel ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "$cuartel - ${nombreCuartelTecnico(cuartel)}"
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

        item {
            Text(
                text = "Estado de sensores",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Puedes ver las lecturas y cambiar el estado operativo.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (cargando) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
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

        items(
            items = sensores,
            key = { sensor -> sensor.id }
        ) { sensor ->
            // CAMBIAR SENSORES
            SensorTecnicoCard(
                sensor = sensor,
                actualizando = sensorActualizandoId == sensor.id,
                onCambioEstado = { nuevoEstado ->

                    if (sensor.estado != nuevoEstado) {

                        scope.launch {

                            sensorActualizandoId = sensor.id
                            error = null

                            try {
                                val respuesta = api.actualizarSensor(
                                    ActualizarSensorRequest(
                                        id = sensor.id,
                                        estado = nuevoEstado
                                    )
                                )

                                if (respuesta.success) {

                                    sensores = sensores.map { actual ->
                                        if (actual.id == sensor.id) {
                                            actual.copy(
                                                estado = nuevoEstado,
                                                fechaActualizacion =
                                                    System.currentTimeMillis()
                                            )
                                        } else {
                                            actual
                                        }
                                    }

                                } else {
                                    error = respuesta.mensaje
                                }

                            } catch (e: Exception) {
                                error =
                                    "No se pudo actualizar el sensor: ${e.message}"
                            } finally {
                                sensorActualizandoId = null
                            }
                        }
                    }
                }
            )
        }

        if (!cargando && sensores.any {
                it.estado != "FUNCIONANDO"
            }
        ) {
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
                                            textoEstadoTecnico(sensor.estado)
                                )
                            }
                    }
                }
            }
        }

        item {
            Text(
                text = "Los cambios son demostrativos y no están conectados a dispositivos físicos.",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SensorTecnicoCard(
    sensor: SensorApi,
    actualizando: Boolean,
    onCambioEstado: (String) -> Unit
) {

    var menuAbierto by remember(sensor.id) {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = sensor.nombre,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Lectura: ${sensor.valor} ${sensor.unidad}",
                color = Color.Gray
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = textoEstadoTecnico(sensor.estado),
                    color = colorEstadoTecnico(sensor.estado),
                    fontWeight = FontWeight.Bold
                )

                if (actualizando) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )

                } else {

                    Box {
                        TextButton(
                            onClick = {
                                menuAbierto = true
                            }
                        ) {
                            Text("Cambiar estado")
                        }

                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = {
                                menuAbierto = false
                            }
                        ) {

                            listOf(
                                "FUNCIONANDO",
                                "CON_FALLA",
                                "MANTENIMIENTO"
                            ).forEach { estado ->

                                DropdownMenuItem(
                                    text = {
                                        Text(textoEstadoTecnico(estado))
                                    },
                                    onClick = {
                                        onCambioEstado(estado)
                                        menuAbierto = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
