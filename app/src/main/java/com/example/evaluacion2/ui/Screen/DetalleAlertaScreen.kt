package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VerdeAgro = Color(0xFF287D46)

@Composable
fun DetalleAlertaScreen(
    alerta: AlertaAgro,
    onVolver: () -> Unit
) {
    val esHelada = alerta.tipo == "helada"

    val tituloDetalle = when (alerta.tipo) {
        "helada" -> "Riesgo de helada"
        "humedad" -> "Estado de humedad"
        else -> "Sector en condiciones normales"
    }

    val mensaje = when (alerta.tipo) {
        "helada" ->
            "La temperatura registrada está por debajo del umbral configurado. Se recomienda revisar las medidas preventivas y el sistema antihieladas del sector."

        "humedad" ->
            "La humedad relativa registrada es de 72 %. Este indicador, por sí solo, no permite confirmar una condición crítica. Se recomienda continuar con el seguimiento del sector."

        else ->
            "No se han identificado condiciones críticas en los indicadores disponibles. El sector se mantiene estable y no requiere acciones preventivas adicionales por el momento."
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
            text = if (esHelada) "Alerta crítica" else "Eventos recientes",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = tituloDetalle,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Spacer(
            modifier = Modifier
                .width(32.dp)
                .height(3.dp)
                .background(
                    if (esHelada) Color(0xFFE39A78) else VerdeAgro,
                    RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (esHelada) {
                    Color(0xFFFFF0E5)
                } else {
                    Color(0xFFF0F2DF)
                }
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                if (esHelada) {
                    Text(
                        text = "TEMPERATURA REGISTRADA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF80543C)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "2,1 °C",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Umbral configurado: 3,0 °C",
                        fontSize = 13.sp,
                        color = Color.DarkGray
                    )
                } else {
                    Text(
                        text = if (alerta.tipo == "estable") {
                            "ESTADO DEL SECTOR"
                        } else {
                            "INDICADOR REGISTRADO"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF53604B)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (alerta.tipo == "estable") {
                            "Condiciones normales"
                        } else {
                            "Humedad relativa: 72 %"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24372B)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = alerta.cuartel,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = VerdeAgro
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (esHelada) {
                "Recomendación"
            } else {
                "Estado del indicador"
            },
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24372B)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = mensaje,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Información simulada para demostración.",
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}
