package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    val cuarteles = listOf(
        AlertaAgro(
            titulo = "Los Olivos",
            cuartel = "A-01 · Los Olivos",
            descripcion = "Consultar sensores y alertas de este cuartel.",
            nivel = "VER DETALLE",
            color = VerdeAlertas,
            tipo = "cuartel"
        ),
        AlertaAgro(
            titulo = "El Maitén",
            cuartel = "B-04 · El Maitén",
            descripcion = "Consultar sensores y alertas de este cuartel.",
            nivel = "VER DETALLE",
            color = VerdeAlertas,
            tipo = "cuartel"
        ),
        AlertaAgro(
            titulo = "La Quebrada",
            cuartel = "C-02 · La Quebrada",
            descripcion = "Consultar sensores y alertas de este cuartel.",
            nivel = "VER DETALLE",
            color = VerdeAlertas,
            tipo = "cuartel"
        )
    )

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

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Cuarteles",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF24372B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            cuarteles.forEach { cuartel ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            onAlertaSeleccionada(cuartel)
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
                                text = cuartel.titulo,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF24372B)
                            )

                            Text(
                                text = cuartel.nivel,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = cuartel.color
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = cuartel.cuartel,
                            fontSize = 13.sp,
                            color = VerdeAlertas
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = cuartel.descripcion,
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )
                    }
                }
            }
        }
    }
}