package com.example.evaluacion2.ui.Screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.evaluacion2.Data.AppDatabase
import com.example.evaluacion2.Model.EventoHistorial
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistorialScreen() {
    val context = LocalContext.current

    val dao = remember(context) {
        AppDatabase.getDatabase(context).usuarioDao()
    }

    val eventosFlow = remember(dao) {
        dao.observarHistorial()
    }

    val eventos by eventosFlow.collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Historial",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Registro de cambios realizados en sensores y actuadores.",
                color = Color.Gray
            )
        }

        if (eventos.isEmpty()) {
            item {
                Text(
                    text = "Todavía no hay eventos registrados.",
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        items(
            items = eventos,
            key = { evento -> evento.id }
        ) { evento ->
            EventoHistorialCard(evento)
        }
    }
}

@Composable
private fun EventoHistorialCard(evento: EventoHistorial) {
    val colorEstado = when (evento.estadoNuevo) {
        "CON_FALLA" -> Color(0xFFD32F2F)
        "MANTENIMIENTO" -> Color(0xFFE65100)
        "FUNCIONANDO", "Activo" -> Color(0xFF287D46)
        else -> Color.Gray
    }

    val fechaTexto = remember(evento.fecha) {
        SimpleDateFormat(
            "dd/MM/yyyy - HH:mm",
            Locale("es", "CL")
        ).format(Date(evento.fecha))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = evento.dispositivo,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = evento.tipo,
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Text(
                text = "${evento.cuartelId} · ${nombreCuartelHistorial(evento.cuartelId)}",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "${evento.estadoAnterior} → ${evento.estadoNuevo}",
                color = colorEstado,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = fechaTexto,
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun nombreCuartelHistorial(id: String): String {
    return when (id) {
        "A-01" -> "Los Olivos"
        "B-04" -> "El Maitén"
        "C-02" -> "La Quebrada"
        else -> id
    }
}