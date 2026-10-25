package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val VerdeHistorial = Color(0xFF287D46)
private val FondoHistorial = Color(0xFFF7F8F5)

private data class EventoHistorial(
    val hora: String,
    val fecha: String,
    val titulo: String,
    val cuartel: String,
    val descripcion: String,
    val estado: String,
    val color: Color
)

@Composable
fun HistorialScreen() {

    val eventos = listOf(
        EventoHistorial(
            hora = "06:12",
            fecha = "Hoy",
            titulo = "Riesgo de helada",
            cuartel = "B-04 · El Maitén",
            descripcion = "Temperatura registrada de 2,1 °C.",
            estado = "ALERTA",
            color = Color(0xFFC62828)
        ),
        EventoHistorial(
            hora = "06:15",
            fecha = "Hoy",
            titulo = "Sistema antihieladas activo",
            cuartel = "B-04 · El Maitén",
            descripcion = "Estado de activación simulado.",
            estado = "ACTIVO",
            color = VerdeHistorial
        ),
        EventoHistorial(
            hora = "08:30",
            fecha = "Hoy",
            titulo = "Lectura de humedad",
            cuartel = "A-01 · Los Olivos",
            descripcion = "Humedad relativa registrada de 72 %.",
            estado = "REGISTRADO",
            color = VerdeHistorial
        )
    )

    Scaffold(
        containerColor = FondoHistorial
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoHistorial)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {

            Text(
                text = "Historial",
                fontSize = 29.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF24372B)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Registro de eventos de los sectores",
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(22.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF0F2DF)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "EVENTOS REGISTRADOS",
                        fontSize = 11.sp,
                        color = Color(0xFF53604B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${eventos.size} eventos",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )

                    Text(
                        text = "Información simulada para demostración",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Eventos recientes",
                fontSize = 19.sp,
                color = Color(0xFF24372B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            eventos.forEach { evento ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 1.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = evento.titulo,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF24372B),
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = evento.estado,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = evento.color
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "${evento.cuartel} · ${evento.fecha}, ${evento.hora}",
                            fontSize = 12.sp,
                            color = VerdeHistorial
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = evento.descripcion,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}
