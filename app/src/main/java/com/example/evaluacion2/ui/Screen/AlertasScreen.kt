package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.evaluacion2.Data.Api.RetrofitCliente
import com.example.evaluacion2.Data.Api.SensorApi

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val VerdeAlertas = Color(0xFF287D46)
private val FondoAlertas = Color(0xFFF7F8F5)

data class AlertaAgro(
    val titulo: String,
    val cuartel: String,
    val descripcion: String,
    val nivel: String,
    val color: Color,
    val tipo: String
)

private data class CuartelAlertas(
    val id: String,
    val nombre: String
)

private val cuartelesAlertas = listOf(
    CuartelAlertas("A-01", "Los Olivos"),
    CuartelAlertas("B-04", "El Maitén"),
    CuartelAlertas("C-02", "La Quebrada")
)

@Composable
fun AlertasScreen(
    onAlertaSeleccionada: (AlertaAgro) -> Unit = {}
) {
    val api = remember { RetrofitCliente.instancia }
    val scope = rememberCoroutineScope()

    var sensoresPorCuartel by remember {
        mutableStateOf<Map<String, List<SensorApi>>>(emptyMap())
    }

    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    suspend fun cargarAlertas() {
        cargando = true
        error = null

        try {
            val resultado = withContext(Dispatchers.IO) {
                cuartelesAlertas.associate { cuartel ->
                    cuartel.id to api.obtenerSensores(cuartel.id).sensores
                }
            }

            sensoresPorCuartel = resultado
        } catch (e: Exception) {
            error = "No se pudieron cargar las alertas: ${e.message}"
        } finally {
            cargando = false
        }
    }

    LaunchedEffect(Unit) {
        cargarAlertas()
    }

    val totalAlertas = sensoresPorCuartel.values.sumOf { sensores ->
        sensores.count {
            it.estado == "CON_FALLA" || it.estado == "MANTENIMIENTO"
        }
    }

    Scaffold(
        containerColor = FondoAlertas
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoAlertas)
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            Text(
                text = "Alertas",
                fontSize = 29.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF24372B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Estado de los sectores agrícolas",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (totalAlertas > 0) {
                        Color(0xFFFFF3E0)
                    } else {
                        Color(0xFFE8F3E9)
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        text = "Alertas activas",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )

                    Text(
                        text = if (cargando) "..." else totalAlertas.toString(),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (totalAlertas > 0) {
                            Color(0xFFE65100)
                        } else {
                            VerdeAlertas
                        }
                    )

                    Text(
                        text = if (totalAlertas > 0) {
                            "Sensores que requieren atención"
                        } else {
                            "Todos los sensores están funcionando"
                        },
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cuarteles",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF24372B)
                )

                TextButton(
                    onClick = {
                        scope.launch { cargarAlertas() }
                    },
                    enabled = !cargando
                ) {
                    Text("Actualizar")
                }
            }

            if (cargando) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else if (error != null) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = error!!,
                        color = Color(0xFFD32F2F)
                    )

                    Button(
                        onClick = {
                            scope.launch { cargarAlertas() }
                        }
                    ) {
                        Text("Volver a cargar")
                    }
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cuartelesAlertas) { cuartel ->

                        val sensores =
                            sensoresPorCuartel[cuartel.id].orEmpty()

                        val fallas = sensores.count {
                            it.estado == "CON_FALLA"
                        }

                        val mantenimientos = sensores.count {
                            it.estado == "MANTENIMIENTO"
                        }

                        val totalCuartel = fallas + mantenimientos

                        val colorEstado = when {
                            fallas > 0 -> Color(0xFFD32F2F)
                            mantenimientos > 0 -> Color(0xFFE65100)
                            else -> VerdeAlertas
                        }

                        val nivel = when {
                            fallas > 0 -> "FALLA DETECTADA"
                            mantenimientos > 0 -> "MANTENIMIENTO"
                            else -> "TODO EN ORDEN"
                        }

                        val descripcion = when {
                            fallas > 0 ->
                                "$fallas sensores con falla y $mantenimientos en mantenimiento"
                            mantenimientos > 0 ->
                                "$mantenimientos sensores en mantenimiento"
                            else ->
                                "Todos los sensores funcionan correctamente"
                        }

                        val alerta = AlertaAgro(
                            titulo = cuartel.nombre,
                            cuartel = "${cuartel.id} · ${cuartel.nombre}",
                            descripcion = descripcion,
                            nivel = nivel,
                            color = colorEstado,
                            tipo = "cuartel"
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onAlertaSeleccionada(alerta)
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 1.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cuartel.nombre,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF24372B)
                                    )

                                    Text(
                                        text = nivel,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colorEstado
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "${cuartel.id} · ${sensores.size} sensores",
                                    fontSize = 13.sp,
                                    color = VerdeAlertas
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = descripcion,
                                    fontSize = 13.sp,
                                    color = Color.DarkGray
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "Ver detalle →",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = VerdeAlertas
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
