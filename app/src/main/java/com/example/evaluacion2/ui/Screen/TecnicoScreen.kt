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
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.EventoHistorial
import kotlinx.coroutines.launch

private val cuartelesTecnico = listOf(
    "A-01",
    "B-04",
    "C-02"
)

private fun nombreCuartel(id: String): String {
    return when (id) {
        "A-01" -> "Los Olivos"
        "B-04" -> "El Maitén"
        "C-02" -> "La Quebrada"
        else -> id
    }
}

private fun colorEstado(estado: String): Color {
    return when (estado) {
        "FUNCIONANDO" -> Color(0xFF287D46)
        "CON_FALLA" -> Color(0xFFD32F2F)
        "MANTENIMIENTO" -> Color(0xFFE65100)
        else -> Color.Gray
    }
}

private fun textoEstado(estado: String): String {
    return when (estado) {
        "FUNCIONANDO" -> "Funcionando"
        "CON_FALLA" -> "Con falla"
        "MANTENIMIENTO" -> "En mantenimiento"
        else -> estado
    }
}

@Composable
fun TecnicoScreen() {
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

    val sensores by sensoresFlow.collectAsState(initial = emptyList())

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
                    onClick = { selectorAbierto = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "$cuartelSeleccionado - ${nombreCuartel(cuartelSeleccionado)}"
                    )
                }

                DropdownMenu(
                    expanded = selectorAbierto,
                    onDismissRequest = { selectorAbierto = false }
                ) {
                    cuartelesTecnico.forEach { cuartel ->
                        DropdownMenuItem(
                            text = {
                                Text("$cuartel - ${nombreCuartel(cuartel)}")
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

        if (sensores.isEmpty()) {
            item {
                CircularProgressIndicator()
            }
        }

        items(sensores, key = { it.id }) { sensor ->
            SensorTecnicoCard(
                sensor = sensor,
                onCambioEstado = { nuevoEstado ->
                    scope.launch {
                        if (sensor.estado != nuevoEstado) {
                            val fecha = System.currentTimeMillis()

                            dao.insertarEventoHistorial(
                                EventoHistorial(
                                    cuartelId = cuartelSeleccionado,
                                    dispositivo = sensor.nombre,
                                    tipo = "Sensor",
                                    estadoAnterior = sensor.estado,
                                    estadoNuevo = nuevoEstado,
                                    fecha = fecha
                                )
                            )

                            dao.actualizarEstadoSensor(
                                id = sensor.id,
                                estado = nuevoEstado,
                                fecha = fecha
                            )
                        }
                    }
                }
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
                                    "${sensor.nombre}: ${textoEstado(sensor.estado)}"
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
    sensor: Sensor,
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
                    text = textoEstado(sensor.estado),
                    color = colorEstado(sensor.estado),
                    fontWeight = FontWeight.Bold
                )

                Box {
                    TextButton(
                        onClick = { menuAbierto = true }
                    ) {
                        Text("Cambiar estado")
                    }

                    DropdownMenu(
                        expanded = menuAbierto,
                        onDismissRequest = { menuAbierto = false }
                    ) {
                        listOf(
                            "FUNCIONANDO",
                            "CON_FALLA",
                            "MANTENIMIENTO"
                        ).forEach { estado ->
                            DropdownMenuItem(
                                text = {
                                    Text(textoEstado(estado))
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