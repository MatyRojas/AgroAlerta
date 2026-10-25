package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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

@Composable
fun AlertasScreen(
    onAlertaSeleccionada: (AlertaAgro) -> Unit = {}
) {
    val alertas = listOf(
        AlertaAgro(
            titulo = "Riesgo de helada",
            cuartel = "B-04 · El Maitén",
            descripcion = "Temperatura registrada de 2,1 °C.",
            nivel = "ALTO",
            color = Color(0xFFC62828),
            tipo = "helada"
        ),
        AlertaAgro(
            titulo = "Humedad del sector",
            cuartel = "A-01 · Los Olivos",
            descripcion = "Humedad relativa registrada de 72 %.",
            nivel = "INFORMATIVO",
            color = VerdeAlertas,
            tipo = "humedad"
        ),
        AlertaAgro(
            titulo = "Condiciones estables",
            cuartel = "C-02 · La Quebrada",
            descripcion = "Sin condiciones críticas reportadas.",
            nivel = "NORMAL",
            color = VerdeAlertas,
            tipo = "estable"
        )
    )

    Scaffold(
        containerColor = FondoAlertas
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoAlertas)
                .verticalScroll(rememberScrollState())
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

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF0F2DF)
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "ALERTAS REGISTRADAS",
                        fontSize = 11.sp,
                        color = Color(0xFF53604B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${alertas.count { it.nivel == "ALTO" }} alerta de nivel alto",
                        fontSize = 21.sp,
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

            alertas.forEach { alerta ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = alerta.titulo,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF24372B),
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = alerta.nivel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = alerta.color
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = alerta.cuartel,
                            fontSize = 13.sp,
                            color = VerdeAlertas
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = alerta.descripcion,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}
