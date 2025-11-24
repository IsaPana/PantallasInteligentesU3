package com.example.pantallainteligenteu3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pantallainteligenteu3.ui.theme.PantallaInteligenteU3Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PantallaInteligenteU3Theme {
                SmartPanelScreen()
            }
        }
    }
}

@Composable
fun SmartPanelScreen() {

    // ---------- ESTADOS ----------
    var showAlert by remember { mutableStateOf(false) }
    var alertMessage by remember { mutableStateOf("") }

    var darkMode by remember { mutableStateOf(false) }

    val context = LocalContext.current

    val bgColor = if (darkMode) Color(0xFF1C1C1E) else Color(0xFFF3EFFF)
    val cardColor = if (darkMode) Color(0xFF2C2C2E) else Color.White
    val textColor = if (darkMode) Color.White else Color.Black

    // Hora y fecha
    val time = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }.format(Date())
    val date = remember {
        SimpleDateFormat("EEEE, d 'de' MMMM", Locale("es", "ES"))
            .format(Date())
            .replaceFirstChar { it.uppercase() }
    }

    // Mensajes
    val messages = listOf(
        "Hidrátate",
        "Tu cuerpo necesita agua",
        "Da un sorbo de agua",
        "Mantente hidratado",
        "Toma un descanso y bebe agua"
    )

    var currentMessage by remember { mutableStateOf(messages.random()) }

    // Intervalos
    var expanded by remember { mutableStateOf(false) }
    var selectedInterval by remember { mutableStateOf("30 minutos") }

    val intervalOptions = mapOf(
        "15 minutos" to 15,
        "30 minutos" to 30,
        "45 minutos" to 45,
        "60 minutos" to 60
    )

    val selectedMinutes = intervalOptions[selectedInterval]!!

    //  TEMPORIZADOR SIN CRASH
    LaunchedEffect(selectedMinutes) {

        ensureActive()

        while (true) {
            delay(selectedMinutes * 60 * 1000L)

            val nuevo = messages.random()
            currentMessage = nuevo

            alertMessage = nuevo
            showAlert = true
        }
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(20.dp)
    ) {

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(time, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = textColor)
                Text(date, fontSize = 16.sp, color = textColor)
            }

            Button(
                onClick = { darkMode = !darkMode },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (darkMode) Color(0xFF3A3A3C) else Color(0xFF1F3A7B),
                    contentColor = Color.White
                )
            ) {
                Image(
                    painter = painterResource(id = if (darkMode) R.drawable.sun else R.drawable.moon),
                    contentDescription = "",
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(if (darkMode) "Modo claro" else "Modo oscuro")
            }
        }

        Spacer(Modifier.height(80.dp))

        // TARJETA
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(cardColor)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.gota),
                    contentDescription = "",
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(currentMessage, fontSize = 20.sp, color = textColor)
            }
        }

        Spacer(Modifier.height(40.dp))

        // INTERVALOS
        Text("Frecuencia del recordatorio:", color = textColor)

        Box(Modifier.fillMaxWidth()) {

            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(selectedInterval, color = textColor)
            }

            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                intervalOptions.keys.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedInterval = option
                            expanded = false
                        }
                    )
                }
            }
        }
    }

    // ---------- ALERTA ----------
    if (showAlert) {
        AlertDialog(
            onDismissRequest = { showAlert = false },
            title = { Text("Recordatorio") },
            text = { Text(alertMessage) },
            confirmButton = {
                TextButton(onClick = { showAlert = false }) { Text("OK") }
            }
        )
    }
}
