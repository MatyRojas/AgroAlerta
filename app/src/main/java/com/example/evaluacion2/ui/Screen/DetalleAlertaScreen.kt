package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Model.Sensor

private val VerdeAgro = Color(0xFF287D46)

private fun textoEstadoDetalle(estado: String): String {
    return when (estado) {
        "FUNCIONANDO" -> "Funcionando"
        "CON_FALLA" -> "Con falla"
        "MANTENIMIENTO" -> "En mantenimiento"
        else -> estado
    }
}

private fun colorEstadoDetalle(estado: String): Color {
    return when (estado) {
        "FUNCIONANDO" -> Color(0xFF287D46)
        "CON_FALLA" -> Color(0xFFD32F2F)
        "MANTENIMIENTO" -> Color(0xFFE65100)
        else -> Color.Gray
    }
}

@Composable
fun DetalleAlertaScreen(
    alerta: AlertaAgro,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    val dao = remember(context) {
        AppDatabase.getDatabase(context).usuarioDao()
    }

    // La alerta contiene el nombre del cuartel, por ejemplo:
    // "B-04 · El Maitén". Se obtiene el código para consultar sus sensores.
    val cuartelId = remember(alerta.cuartel) {
        alerta.cuartel.substringBefore("·").trim()
    }

    val sensoresFlow = remember(dao, cuartelId) {
        dao.observarSensores(cuartelId)
    }

    val sensores by sensoresFlow.collectAsState(initial = emptyList())

    val sensoresConAlerta = sensores.filter {
        it.estado != "FUNCIONANDO"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        TextButton(onClick = onVolver) {
            Text(
                text = "← Volver a alertas",
                color = VerdeAgro
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Alertas del cuartel",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = alerta.cuartel,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Spacer(
            modifier = Modifier
                .width(32.dp)
                .height(3.dp)
                .background(
                    VerdeAgro,
                    RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (sensoresConAlerta.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3E0)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Mantenimiento requerido",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    sensoresConAlerta.forEach { sensor ->
                        Text(
                            text = "${sensor.nombre}: ${textoEstadoDetalle(sensor.estado)}",
                            fontSize = 15.sp,
                            color = Color(0xFF24372B)
                        )
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF0F2DF)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Condiciones normales",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeAgro
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "No hay sensores que requieran mantenimiento.",
                        fontSize = 14.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Estado de los sensores",
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = sensores,
                key = { sensor -> sensor.id }
            ) { sensor ->
                SensorAlertaDetalleCard(sensor)
            }
        }
    }
}

@Composable
private fun SensorAlertaDetalleCard(sensor: Sensor) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF8F8F6)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = sensor.nombre,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF24372B)
            )

            Text(
                text = "Lectura: ${sensor.valor} ${sensor.unidad}",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Text(
                text = textoEstadoDetalle(sensor.estado),
                color = colorEstadoDetalle(sensor.estado),
                fontWeight = FontWeight.Bold
            )
        }
    }
}