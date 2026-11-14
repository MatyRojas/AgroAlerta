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
import com.example.evaluacion2.Data.InicializadorDispositivos
import com.example.evaluacion2.Model.Sensor
import com.example.evaluacion2.Model.Actuador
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

    var pestanaSeleccionada by remember {
        mutableIntStateOf(0)
    }

    // Inicializar dispositivos en Room una sola vez por instalación.
    LaunchedEffect(Unit) {
        InicializadorDispositivos.inicializar(context)
    }

    // Observar los dispositivos del cuartel seleccionado.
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
                text = "Panel técnico",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Monitoreo y mantenimiento de dispositivos",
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

        // Pestañas
        item {
            TabRow(selectedTabIndex = pestanaSeleccionada) {
                Tab(
                    selected = pestanaSeleccionada == 0,
                    onClick = { pestanaSeleccionada = 0 },
                    text = { Text("Sensores") }
                )

                Tab(
                    selected = pestanaSeleccionada == 1,
                    onClick = { pestanaSeleccionada = 1 },
                    text = { Text("Actuadores") }
                )
            }
        }

        // SECCIÓN SENSORES
        if (pestanaSeleccionada == 0) {

            item {
                Text(
                    text = "Estado de sensores",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Los valores son de solo lectura. Puedes modificar el estado operativo.",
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
                            dao.actualizarEstadoSensor(
                                id = sensor.id,
                                estado = nuevoEstado,
                                fecha = System.currentTimeMillis()
                            )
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
        }

        // SECCIÓN ACTUADORES
        else {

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

            items(actuadores, key = { it.id }) { actuador ->
                ActuadorTecnicoCard(
                    actuador = actuador,
                    cuartel = cuartelSeleccionado,
                    onCambio = { nuevoEstado ->
                        scope.launch {
                            dao.actualizarEstadoActuador(
                                id = actuador.id,
                                activo = nuevoEstado,
                                fecha = System.currentTimeMillis()
                            )
                        }
                    }
                )
            }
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

@Composable
private fun ActuadorTecnicoCard(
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
                    text = "${cuartel} - ${nombreCuartel(cuartel)}",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = if (actuador.activo) "Activo" else "Desactivado",
                    color = if (actuador.activo) {
                        Color(0xFF287D46)
                    } else {
                        Color(0xFFD32F2F)
                    }
                )
            }

            Switch(
                checked = actuador.activo,
                onCheckedChange = onCambio
            )
        }
    }
}
