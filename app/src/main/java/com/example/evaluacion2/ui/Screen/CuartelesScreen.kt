
package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

private val VerdeCuartel = Color(0xFF287D46)
private val TextoCuartel = Color(0xFF202820)
private val LineaCuartel = Color(0xFFE0E7E0)

@Composable
fun CuartelesScreen(
    onCuartelSeleccionado: (String) -> Unit = {}
) {
    val cuarteles = listOf(
        "A-01 · Los Olivos",
        "B-04 · El Maitén",
        "C-02 · La Quebrada"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Color(0xFFEAF3EB),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = "02",
                color = VerdeCuartel,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Sectores del predio",
            color = Color.Gray,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Cuarteles",
            color = TextoCuartel,
            fontSize = 30.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .width(30.dp)
                .height(3.dp)
                .background(
                    VerdeCuartel.copy(alpha = 0.55f),
                    RoundedCornerShape(4.dp)
                )
        )

        Spacer(modifier = Modifier.height(32.dp))

        HorizontalDivider(color = LineaCuartel)

        cuarteles.forEach { cuartel ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onCuartelSeleccionado(cuartel)
                    }
                    .padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .background(
                            Color(0xFFEAF3EB),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                VerdeCuartel.copy(alpha = 0.7f),
                                CircleShape
                            )
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = cuartel,
                    color = TextoCuartel,
                    fontSize = 14.sp
                )
            }

            HorizontalDivider(color = LineaCuartel)
        }
    }
}
